import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

/**
 * Day 047 — Sum of Total Strength of Wizards (LeetCode 2281, Hard).
 *
 * A contiguous group of wizards has total strength
 * min(strength) * sum(strength) over the group. Return the sum of the
 * total strengths of every contiguous group, modulo 1_000_000_007.
 *
 * Approach: contribution counting. Fix each index i as the designated
 * minimum of the groups it "owns" and add
 * strength[i] * (sum of the sums of those groups). A monotonic stack
 * finds, for every i, the previous index with value <= strength[i] and
 * the next index with value < strength[i]; that asymmetric tie-break
 * hands every group to exactly one of its (possibly several) minima, so
 * nothing is double-counted or missed. The owned groups are exactly the
 * subarrays [l..r] with l in (left, i] and r in [i, right), and the sum
 * of their sums collapses through prefix sums P and prefix-of-prefix
 * sums PP: each group sum is P[r+1] - P[l], so the total is
 * leftCount * sum(P[i+1..right]) - rightCount * sum(P[left+1..i]),
 * both read off PP in O(1). Everything is kept modulo MOD, because the
 * raw prefix-of-prefix values overflow a long at the constraint limits.
 * O(n) time, O(n) space.
 */
public class SumOfTotalStrengthOfWizards {

    private static final long MOD = 1_000_000_007L;

    public static int totalStrength(int[] strength) {
        int n = strength.length;

        // prevLe[i]: nearest index left of i with value <= strength[i], or -1.
        // Pop strictly greater values; the survivor (if any) is <= current.
        int[] prevLe = new int[n];
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!stack.isEmpty() && strength[stack.peek()] > strength[i]) {
                stack.pop();
            }
            prevLe[i] = stack.isEmpty() ? -1 : stack.peek();
            stack.push(i);
        }

        // nextLt[i]: nearest index right of i with value < strength[i], or n.
        // Pop greater-or-equal values; the survivor (if any) is < current.
        int[] nextLt = new int[n];
        stack.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!stack.isEmpty() && strength[stack.peek()] >= strength[i]) {
                stack.pop();
            }
            nextLt[i] = stack.isEmpty() ? n : stack.peek();
            stack.push(i);
        }

        // P[k] = strength[0] + ... + strength[k-1]          (mod MOD)
        // PP[k] = P[0] + ... + P[k-1]                        (mod MOD)
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = (prefix[i] + strength[i]) % MOD;
        }
        long[] prefixOfPrefix = new long[n + 2];
        for (int i = 0; i <= n; i++) {
            prefixOfPrefix[i + 1] = (prefixOfPrefix[i] + prefix[i]) % MOD;
        }

        long answer = 0;
        for (int i = 0; i < n; i++) {
            int left = prevLe[i];
            int right = nextLt[i];
            long leftCount = i - left;    // choices for l in (left, i]
            long rightCount = right - i;  // choices for r in [i, right)

            // Sum of P[r+1] for r in [i, right)  = sum of P[i+1..right]
            long sumRight = (prefixOfPrefix[right + 1] - prefixOfPrefix[i + 1] + MOD) % MOD;
            // Sum of P[l] for l in (left, i]     = sum of P[left+1..i]
            long sumLeft = (prefixOfPrefix[i + 1] - prefixOfPrefix[left + 1] + MOD) % MOD;

            long sumOfGroupSums = (leftCount * sumRight % MOD
                    - rightCount * sumLeft % MOD + MOD) % MOD;
            answer = (answer + (strength[i] % MOD) * sumOfGroupSums) % MOD;
        }
        return (int) answer;
    }

    /** Brute-force oracle: every group, running min and sum. O(n^2). */
    private static int totalStrengthBruteForce(int[] strength) {
        long answer = 0;
        for (int l = 0; l < strength.length; l++) {
            long min = Long.MAX_VALUE;
            long sum = 0;
            for (int r = l; r < strength.length; r++) {
                min = Math.min(min, strength[r]);
                sum += strength[r];
                answer = (answer + (min % MOD) * (sum % MOD)) % MOD;
            }
        }
        return (int) answer;
    }

    private static void check(int[] strength, int expected) {
        int actual = totalStrength(strength);
        int oracle = totalStrengthBruteForce(strength);
        if (actual != expected || actual != oracle) {
            throw new AssertionError("totalStrength(" + Arrays.toString(strength)
                    + ") = " + actual + ", expected " + expected
                    + ", oracle " + oracle);
        }
        System.out.println("PASS totalStrength(" + Arrays.toString(strength)
                + ") = " + actual);
    }

    public static void main(String[] args) {
        // LeetCode examples.
        check(new int[] { 1, 3, 1, 2 }, 44);
        check(new int[] { 5, 4, 6 }, 213);

        // Single wizard: min * sum = strength^2.
        check(new int[] { 7 }, 49);

        // All equal: every group has min 2, group sums are 2, 4, 6 by
        // length with multiplicities 3, 2, 1
        // -> 2 * (3*2 + 2*4 + 1*6) = 2 * 20 = 40.
        // Exercises the asymmetric tie-break (no double-counted minima).
        check(new int[] { 2, 2, 2 }, 40);

        // Strictly decreasing / increasing: the minimum is always an end.
        check(new int[] { 5, 4, 3, 2, 1 }, totalStrengthBruteForce(new int[] { 5, 4, 3, 2, 1 }));
        check(new int[] { 1, 2, 3, 4, 5 }, totalStrengthBruteForce(new int[] { 1, 2, 3, 4, 5 }));

        // Randomised cross-check against the oracle, with heavy duplicate
        // values so equal minima collide constantly.
        Random random = new Random(47);
        for (int trial = 0; trial < 3000; trial++) {
            int n = 1 + random.nextInt(12);
            int[] strength = new int[n];
            for (int i = 0; i < n; i++) {
                strength[i] = 1 + random.nextInt(4);
            }
            int actual = totalStrength(strength);
            int oracle = totalStrengthBruteForce(strength);
            if (actual != oracle) {
                throw new AssertionError("totalStrength(" + Arrays.toString(strength)
                        + ") = " + actual + ", oracle " + oracle);
            }
        }
        System.out.println("PASS 3000 randomised oracle cross-checks (duplicates-heavy)");

        // Wider values, still oracle-checked.
        for (int trial = 0; trial < 500; trial++) {
            int n = 1 + random.nextInt(30);
            int[] strength = new int[n];
            for (int i = 0; i < n; i++) {
                strength[i] = 1 + random.nextInt(1_000_000_000);
            }
            int actual = totalStrength(strength);
            int oracle = totalStrengthBruteForce(strength);
            if (actual != oracle) {
                throw new AssertionError("totalStrength(" + Arrays.toString(strength)
                        + ") = " + actual + ", oracle " + oracle);
            }
        }
        System.out.println("PASS 500 randomised oracle cross-checks (full-range values)");

        // Max-size sanity: 100,000 ones. Every group has min 1, so the
        // answer is sum over lengths of (n - len + 1) * len, computed
        // independently here; also proves the O(n) path handles the
        // constraint ceiling (raw prefix-of-prefix would overflow long).
        int n = 100_000;
        int[] ones = new int[n];
        Arrays.fill(ones, 1);
        long expected = 0;
        for (long len = 1; len <= n; len++) {
            expected = (expected + (n - len + 1) % MOD * (len % MOD)) % MOD;
        }
        int actual = totalStrength(ones);
        if (actual != (int) expected) {
            throw new AssertionError("totalStrength(100000 ones) = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS totalStrength(100000 ones) = " + actual);

        System.out.println("All checks passed.");
    }
}
