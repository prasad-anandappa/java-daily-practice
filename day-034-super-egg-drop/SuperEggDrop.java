import java.util.Arrays;

/**
 * Day 034 — Super Egg Drop (LeetCode 887, Hard).
 *
 * You have k identical eggs and a building with n floors. An egg dropped
 * from floor x breaks iff the critical floor F is below x; the task is to
 * find F with the fewest drops in the worst case. The classic recurrence
 * tries every first drop floor x and pays 1 + max(breaks below, survives
 * above) — but the search over x is the expensive part.
 *
 * Approach: flip the question. Instead of "how many moves for n floors?",
 * ask "how many floors can m moves cover with k eggs?" Let dp[m][k] be
 * that maximum. Dropping once from the optimal floor splits the building:
 * if the egg breaks you can still resolve dp[m-1][k-1] floors below; if
 * it survives you can resolve dp[m-1][k] floors above; plus the floor
 * itself. So dp[m][k] = dp[m-1][k-1] + dp[m-1][k] + 1, and the answer is
 * the smallest m with dp[m][k] >= n. One row of k+1 longs, updated from
 * high egg counts down so each step reads the previous move's values,
 * gives the answer in O(k * answer) time and O(k) space — no search over
 * drop floors at all.
 *
 * O(k * m) time where m is the answer, O(k) space — versus the memoised
 * drop-floor recurrence (used below as an independent oracle on small
 * inputs), which costs O(k * n^2) with a linear scan over first-drop floors.
 */
public class SuperEggDrop {

    public static int superEggDrop(int k, int n) {
        if (n == 0) {
            return 0;
        }
        if (k == 1) {
            return n;
        }
        // dp[e] = max floors coverable with the moves used so far and e eggs.
        long[] dp = new long[k + 1];
        int moves = 0;
        while (dp[k] < n) {
            moves++;
            for (int eggs = k; eggs >= 1; eggs--) {
                dp[eggs] = dp[eggs] + dp[eggs - 1] + 1;
            }
        }
        return moves;
    }

    /**
     * Oracle: the textbook recurrence, memoised.
     * f(k, n) = 1 + min over first drop floor x of max(f(k-1, x-1), f(k, n-x)).
     */
    private static int superEggDropOracle(int k, int n) {
        int[][] memo = new int[k + 1][n + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return eggDrop(k, n, memo);
    }

    private static int eggDrop(int k, int n, int[][] memo) {
        if (n == 0) {
            return 0;
        }
        if (k == 1) {
            return n;
        }
        if (n == 1) {
            return 1;
        }
        if (memo[k][n] != -1) {
            return memo[k][n];
        }
        int best = Integer.MAX_VALUE;
        for (int x = 1; x <= n; x++) {
            int worst = 1 + Math.max(eggDrop(k - 1, x - 1, memo), eggDrop(k, n - x, memo));
            best = Math.min(best, worst);
        }
        memo[k][n] = best;
        return best;
    }

    private static void check(int k, int n, int expected) {
        int actual = superEggDrop(k, n);
        if (actual != expected) {
            throw new AssertionError("superEggDrop(" + k + ", " + n + ") = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS superEggDrop(" + k + ", " + n + ") = " + actual);
    }

    private static void checkOracle(int k, int n) {
        int fast = superEggDrop(k, n);
        int oracle = superEggDropOracle(k, n);
        if (fast != oracle) {
            throw new AssertionError("oracle mismatch for k=" + k + ", n=" + n
                    + ": fast = " + fast + ", oracle = " + oracle);
        }
        System.out.println("PASS oracle agrees (" + fast + ") for k=" + k + ", n=" + n);
    }

    public static void main(String[] args) {
        // LeetCode examples and boundary cases.
        check(1, 2, 2);
        check(2, 6, 3);
        check(3, 14, 4);
        check(2, 100, 14);
        check(3, 100, 9);
        check(1, 100, 100);
        check(2, 1, 1);
        check(2, 0, 0);
        check(1, 1, 1);
        check(3, 1, 1);
        check(4, 100, 8);
        check(2, 36, 8);
        check(2, 10, 4);
        check(5, 1000, 11);
        check(100, 10000, 14);

        // Oracle cross-check over a grid of small inputs.
        for (int k = 1; k <= 3; k++) {
            for (int n = 0; n <= 30; n++) {
                checkOracle(k, n);
            }
        }
        checkOracle(4, 50);
        checkOracle(5, 50);
        checkOracle(2, 100);
        System.out.println("All checks passed.");
    }
}
