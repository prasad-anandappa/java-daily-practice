import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

/**
 * Day 046 — Maximum Number of Robots Within Budget (LeetCode 2398, Hard).
 *
 * Given chargeTimes[i] and runningCosts[i] for each robot, a contiguous
 * group of k robots costs max(chargeTimes) + k * sum(runningCosts) over
 * the group. Return the largest k whose group fits within budget
 * (0 if even a single robot is too expensive).
 *
 * Approach: sliding window. Every term is positive, so for a fixed right
 * end, shrinking from the left can only lower the cost (k drops, the sum
 * drops, the max never rises) — the affordable windows ending at right
 * form a suffix, and a two-pointer scan finds the widest one. A monotonic
 * deque (indices with strictly decreasing chargeTimes) keeps the window
 * maximum at its front in amortised O(1); a running sum avoids rescanning.
 * O(n) time, O(n) space for the deque.
 */
public class MaximumRobotsWithinBudget {

    public static int maximumRobots(int[] chargeTimes, int[] runningCosts, long budget) {
        if (chargeTimes.length != runningCosts.length) {
            throw new IllegalArgumentException("chargeTimes and runningCosts must align");
        }
        Deque<Integer> decreasing = new ArrayDeque<>();
        long sumRunning = 0;
        int best = 0;
        int left = 0;
        for (int right = 0; right < chargeTimes.length; right++) {
            sumRunning += runningCosts[right];
            while (!decreasing.isEmpty()
                    && chargeTimes[decreasing.peekLast()] <= chargeTimes[right]) {
                decreasing.pollLast();
            }
            decreasing.offerLast(right);
            while (left <= right && cost(chargeTimes, decreasing, sumRunning, left, right) > budget) {
                if (decreasing.peekFirst() == left) {
                    decreasing.pollFirst();
                }
                sumRunning -= runningCosts[left];
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    private static long cost(int[] chargeTimes, Deque<Integer> decreasing,
                             long sumRunning, int left, int right) {
        long k = right - left + 1L;
        return chargeTimes[decreasing.peekFirst()] + k * sumRunning;
    }

    /** O(n^2) oracle: try every contiguous group directly. */
    private static int bruteForce(int[] chargeTimes, int[] runningCosts, long budget) {
        int best = 0;
        for (int i = 0; i < chargeTimes.length; i++) {
            int maxCharge = 0;
            long sumRunning = 0;
            for (int j = i; j < chargeTimes.length; j++) {
                maxCharge = Math.max(maxCharge, chargeTimes[j]);
                sumRunning += runningCosts[j];
                long k = j - i + 1L;
                if (maxCharge + k * sumRunning <= budget) {
                    best = Math.max(best, j - i + 1);
                }
            }
        }
        return best;
    }

    private static String show(int[] values) {
        return values.length <= 8 ? Arrays.toString(values)
                : "[" + values[0] + ", ... x" + values.length + "]";
    }

    private static void check(int[] chargeTimes, int[] runningCosts, long budget, int expected) {
        int actual = maximumRobots(chargeTimes, runningCosts, budget);
        if (actual != expected) {
            throw new AssertionError("maximumRobots(" + show(chargeTimes) + ", "
                    + show(runningCosts) + ", " + budget + ") = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS maximumRobots(" + show(chargeTimes) + ", "
                + show(runningCosts) + ", " + budget + ") = " + actual);
    }

    public static void main(String[] args) {
        check(new int[] { 3, 6, 1, 3, 4 }, new int[] { 2, 1, 3, 4, 5 }, 25, 3);
        check(new int[] { 11, 12, 19 }, new int[] { 10, 8, 7 }, 19, 0);
        check(new int[] { 5 }, new int[] { 5 }, 10, 1);          // exactly on budget
        check(new int[] { 5 }, new int[] { 6 }, 10, 0);          // single robot too dear
        check(new int[] { 1, 1, 1, 1 }, new int[] { 1, 1, 1, 1 }, 100, 4); // all fit
        check(new int[] { 100, 1, 1, 1 }, new int[] { 1, 1, 1, 1 }, 10, 3); // max leaves window
        check(new int[] { 1, 1, 1, 100 }, new int[] { 1, 1, 1, 1 }, 10, 3); // max enters window
        check(new int[] {}, new int[] {}, 10, 0);
        // Large values: k * sumRunning overflows int, must stay in long.
        int[] bigCharge = new int[50_000];
        int[] bigRunning = new int[50_000];
        Arrays.fill(bigCharge, 100_000);
        Arrays.fill(bigRunning, 100_000);
        check(bigCharge, bigRunning, 1_000_000_000_000_000L, 50_000);

        Random random = new Random(46);
        for (int trial = 0; trial < 3_000; trial++) {
            int n = random.nextInt(13);
            int[] chargeTimes = new int[n];
            int[] runningCosts = new int[n];
            for (int i = 0; i < n; i++) {
                chargeTimes[i] = 1 + random.nextInt(20);
                runningCosts[i] = 1 + random.nextInt(20);
            }
            long budget = random.nextInt(200);
            int expected = bruteForce(chargeTimes, runningCosts, budget);
            int actual = maximumRobots(chargeTimes, runningCosts, budget);
            if (actual != expected) {
                throw new AssertionError("random trial " + trial + ": maximumRobots("
                        + Arrays.toString(chargeTimes) + ", " + Arrays.toString(runningCosts)
                        + ", " + budget + ") = " + actual + ", oracle says " + expected);
            }
        }
        System.out.println("PASS 3000 randomised cases against brute-force oracle");
        System.out.println("All checks passed.");
    }
}
