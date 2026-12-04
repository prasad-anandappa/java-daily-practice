import java.util.Random;

/**
 * Day 036 — Count of Range Sum (LeetCode 327, Hard).
 *
 * Given an integer array nums and bounds lower <= upper, count the
 * (contiguous) subarrays whose sum lies in [lower, upper].
 *
 * Approach: prefix sums + merge-sort divide and conquer.
 *   Let P[0] = 0 and P[i] = nums[0] + ... + nums[i-1]. A subarray
 *   nums[i..j-1] has sum P[j] - P[i], so the problem becomes counting
 *   pairs (i, j) with i < j and lower <= P[j] - P[i] <= upper.
 *   Split P in half, recurse on each half, then count the CROSS pairs
 *   (i in the left half, j in the right half) while both halves are
 *   sorted: for a fixed j, the valid i satisfy
 *       P[j] - upper <= P[i] <= P[j] - lower,
 *   an interval in the sorted left half, so two monotone pointers find
 *   its ends in O(1) amortised per j. Finally merge the halves back
 *   into sorted order (standard merge step).
 *   Prefix sums are long: n * 2^31 overflows int, and the counting
 *   comparisons would silently wrap and miscount without it.
 *
 * Complexity: O(n log n) time, O(n) space for the prefix array and the
 * merge buffer. The brute-force oracle below is O(n^2).
 */
public class CountOfRangeSum {

    public static int countRangeSum(int[] nums, int lower, int upper) {
        int n = nums.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + nums[i];
        }
        long[] tmp = new long[n + 1];
        return (int) countAndSort(prefix, tmp, 0, n + 1, lower, upper);
    }

    /** Counts valid cross pairs in prefix[lo..hi) and sorts that range. */
    private static long countAndSort(long[] p, long[] tmp, int lo, int hi,
            int lower, int upper) {
        if (hi - lo <= 1) {
            return 0;
        }
        int mid = (lo + hi) >>> 1;
        long count = countAndSort(p, tmp, lo, mid, lower, upper)
                + countAndSort(p, tmp, mid, hi, lower, upper);
        // Count cross pairs: i in [lo, mid), j in [mid, hi).
        // For each j, valid i are those with P[j]-upper <= P[i] <= P[j]-lower.
        int left = lo; // first i with P[i] >= P[j] - upper
        int right = lo; // first i with P[i] > P[j] - lower
        for (int j = mid; j < hi; j++) {
            long lowBound = p[j] - upper;
            long highBound = p[j] - lower;
            while (left < mid && p[left] < lowBound) {
                left++;
            }
            while (right < mid && p[right] <= highBound) {
                right++;
            }
            count += right - left;
        }
        // Merge the two sorted halves back into p[lo..hi).
        int i = lo;
        int j = mid;
        int k = lo;
        while (i < mid && j < hi) {
            tmp[k++] = (p[i] <= p[j]) ? p[i++] : p[j++];
        }
        while (i < mid) {
            tmp[k++] = p[i++];
        }
        while (j < hi) {
            tmp[k++] = p[j++];
        }
        System.arraycopy(tmp, lo, p, lo, hi - lo);
        return count;
    }

    // ---- naive oracle: enumerate every subarray directly ----
    private static int bruteForce(int[] nums, int lower, int upper) {
        int count = 0;
        for (int i = 0; i < nums.length; i++) {
            long sum = 0;
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];
                if (sum >= lower && sum <= upper) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void check(int[] nums, int lower, int upper, int expected) {
        int actual = countRangeSum(nums, lower, upper);
        if (actual != expected) {
            throw new AssertionError("countRangeSum(" + java.util.Arrays.toString(nums)
                    + ", " + lower + ", " + upper + ") = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS " + java.util.Arrays.toString(nums)
                + " in [" + lower + ", " + upper + "] = " + expected);
    }

    private static void checkRandomisedCrossCheck(long seed, int trials) {
        Random rnd = new Random(seed);
        for (int t = 0; t < trials; t++) {
            int n = rnd.nextInt(25);
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) {
                // Mix small values with near-int extremes: the long
                // prefix sums are what keep the extremes correct.
                int pick = rnd.nextInt(4);
                if (pick == 0) {
                    nums[i] = rnd.nextInt(21) - 10;
                } else if (pick == 1) {
                    nums[i] = Integer.MAX_VALUE - rnd.nextInt(1000);
                } else if (pick == 2) {
                    nums[i] = Integer.MIN_VALUE + rnd.nextInt(1000);
                } else {
                    nums[i] = rnd.nextInt(2001) - 1000;
                }
            }
            int lower = rnd.nextInt(41) - 20;
            int upper = lower + rnd.nextInt(41);
            int expected = bruteForce(nums, lower, upper);
            int actual = countRangeSum(nums, lower, upper);
            if (actual != expected) {
                throw new AssertionError("randomised mismatch seed=" + seed
                        + " trial=" + t + " nums=" + java.util.Arrays.toString(nums)
                        + " [" + lower + ", " + upper + "]: got " + actual
                        + ", oracle " + expected);
            }
        }
        System.out.println("PASS randomised cross-check seed=" + seed
                + " (" + trials + " trials, oracle agrees)");
    }

    public static void main(String[] args) {
        // LeetCode example: [-2, 5, -1] in [-2, 2] -> 3
        // ([-2], [5,-1], [-2,5,-1]).
        check(new int[] { -2, 5, -1 }, -2, 2, 3);
        // Empty array: no subarrays at all.
        check(new int[] {}, -5, 5, 0);
        // Single element inside / outside the range.
        check(new int[] { 7 }, 0, 10, 1);
        check(new int[] { 7 }, 8, 10, 0);
        // All zeros: every subarray sums to 0; range must contain 0.
        check(new int[] { 0, 0, 0 }, 0, 0, 6);
        check(new int[] { 0, 0, 0 }, 1, 2, 0);
        // Negative-only array, range entirely negative.
        check(new int[] { -1, -2, -3 }, -6, -1, 6);
        // Overflow trap: the two single-element subarrays each sum to
        // Integer.MAX_VALUE (in range), but the combined subarray sums to
        // 2*MAX, past int range — an int prefix sum would wrap negative
        // and miscount the pair; the long prefix keeps it exact.
        check(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE },
                0, Integer.MAX_VALUE, 2);
        // ...but a range wide enough to hold the true sum counts it.
        check(new int[] { Integer.MAX_VALUE, Integer.MAX_VALUE },
                Integer.MAX_VALUE, Integer.MAX_VALUE, 2);
        // Randomised cross-check against the brute-force oracle.
        checkRandomisedCrossCheck(42, 300);
        checkRandomisedCrossCheck(7, 300);
        checkRandomisedCrossCheck(2026, 300);
        System.out.println("All checks passed.");
    }
}
