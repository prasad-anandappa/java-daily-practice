import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Day 035 — Maximum Frequency Stack (LeetCode 895, Hard).
 *
 * Design a stack-like data structure that supports push(x) and pop(),
 * where pop() removes and returns the most frequent element. If several
 * elements share the highest frequency, the one closest to the top of the
 * stack (most recently pushed among them) is popped.
 *
 * Approach: group elements by frequency instead of by value.
 *   - freq: value -> its current frequency.
 *   - groups: frequency -> a stack of the values pushed while they had
 *     exactly that frequency. The top of groups[f] is the most recently
 *     pushed element whose frequency became f.
 *   - maxFreq: the highest frequency currently present.
 * push(x): f = freq[x] + 1; push x onto groups[f]; maxFreq = max(maxFreq, f).
 * pop(): x = groups[maxFreq].pop(); freq[x]--; if groups[maxFreq] is now
 * empty, maxFreq--; return x.
 * Every operation is O(1) amortised. The invariant that makes ties work:
 * within a frequency group, insertion order IS recency order, so the
 * group's top is exactly "most frequent, then most recent".
 */
public class MaximumFrequencyStack {

    private final Map<Integer, Integer> freq = new HashMap<>();
    private final Map<Integer, Deque<Integer>> groups = new HashMap<>();
    private int maxFreq = 0;

    public void push(int val) {
        int f = freq.getOrDefault(val, 0) + 1;
        freq.put(val, f);
        groups.computeIfAbsent(f, k -> new ArrayDeque<>()).push(val);
        if (f > maxFreq) {
            maxFreq = f;
        }
    }

    public int pop() {
        Deque<Integer> stack = groups.get(maxFreq);
        int val = stack.pop();
        freq.put(val, freq.get(val) - 1);
        if (stack.isEmpty()) {
            maxFreq--;
        }
        return val;
    }

    public boolean isEmpty() {
        return maxFreq == 0;
    }

    // ---- naive oracle: rescan the whole history on every pop ----
    // pop = element with highest frequency; ties broken by most recent push.
    private static final class Oracle {
        private final List<Integer> history = new ArrayList<>();

        void push(int val) {
            history.add(val);
        }

        int pop() {
            Map<Integer, Integer> counts = new HashMap<>();
            for (int v : history) {
                counts.merge(v, 1, Integer::sum);
            }
            int bestFreq = -1;
            int bestVal = 0;
            int bestIndex = -1;
            for (int i = history.size() - 1; i >= 0; i--) {
                int v = history.get(i);
                int f = counts.get(v);
                if (f > bestFreq) {
                    bestFreq = f;
                    bestVal = v;
                    bestIndex = i;
                }
            }
            history.remove(bestIndex);
            return bestVal;
        }

        boolean isEmpty() {
            return history.isEmpty();
        }
    }

    private static void checkSequence(int[] pushes, int[] expectedPops) {
        MaximumFrequencyStack stack = new MaximumFrequencyStack();
        for (int v : pushes) {
            stack.push(v);
        }
        for (int expected : expectedPops) {
            int actual = stack.pop();
            if (actual != expected) {
                throw new AssertionError("pop() = " + actual + ", expected " + expected
                        + " after pushes " + java.util.Arrays.toString(pushes));
            }
            System.out.println("PASS pop() = " + actual);
        }
        if (expectedPops.length == pushes.length && !stack.isEmpty()) {
            throw new AssertionError("stack should be empty after draining");
        }
    }

    private static void checkRandomisedCrossCheck(int seed, int ops, int valueRange) {
        MaximumFrequencyStack stack = new MaximumFrequencyStack();
        Oracle oracle = new Oracle();
        Random rng = new Random(seed);
        int pushes = 0;
        int pops = 0;
        for (int i = 0; i < ops; i++) {
            if (stack.isEmpty() || rng.nextBoolean()) {
                int v = rng.nextInt(valueRange);
                stack.push(v);
                oracle.push(v);
                pushes++;
            } else {
                int actual = stack.pop();
                int expected = oracle.pop();
                if (actual != expected) {
                    throw new AssertionError("randomised pop mismatch: got " + actual
                            + ", oracle " + expected + " (seed " + seed + ", step " + i + ")");
                }
                pops++;
            }
        }
        System.out.println("PASS randomised cross-check seed=" + seed
                + " (" + pushes + " pushes, " + pops + " pops, oracle agrees)");
    }

    public static void main(String[] args) {
        // LeetCode example: pushes 5,7,5,7,4,5 -> pops 5,7,5,4.
        checkSequence(new int[] { 5, 7, 5, 7, 4, 5 }, new int[] { 5, 7, 5, 4 });
        // Single element, repeated: frequency alone decides.
        checkSequence(new int[] { 1, 1, 1, 1 }, new int[] { 1, 1, 1, 1 });
        // All distinct: pure LIFO, every frequency is 1.
        checkSequence(new int[] { 1, 2, 3, 4 }, new int[] { 4, 3, 2, 1 });
        // Tie broken by recency, then maxFreq drops and an older element surfaces.
        checkSequence(new int[] { 1, 2, 1, 2, 3 }, new int[] { 2, 1, 3, 2, 1 });
        // Interleaved push/pop: maxFreq must fall back correctly.
        MaximumFrequencyStack s = new MaximumFrequencyStack();
        s.push(9);
        s.push(9);
        if (s.pop() != 9 || s.pop() != 9 || !s.isEmpty()) {
            throw new AssertionError("interleaved push/pop failed");
        }
        System.out.println("PASS interleaved push/pop with maxFreq fallback");
        // Randomised cross-check against the naive oracle.
        checkRandomisedCrossCheck(42, 2000, 7);
        checkRandomisedCrossCheck(7, 2000, 3);
        checkRandomisedCrossCheck(2026, 3000, 25);
        System.out.println("All checks passed.");
    }
}
