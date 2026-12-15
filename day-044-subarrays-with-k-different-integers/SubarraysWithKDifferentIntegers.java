import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Day 044 — Subarrays with K Different Integers (LeetCode 992, Hard).
 *
 * Given an integer array nums and an integer k, return the number of
 * subarrays that contain exactly k distinct values.
 *
 * Approach: "exactly k" is awkward for a sliding window directly — when a
 * window has exactly k distinct values, shrinking it from the left may keep
 * it at k, drop it to k - 1, and there is no single left edge to count from.
 * The standard escape is to count a monotone predicate twice:
 *
 *     exactly(k) = atMost(k) - atMost(k - 1)
 *
 * atMost(k) IS window-friendly: maintain the longest window ending at each
 * right edge with at most k distinct values (HashMap of value -> frequency,
 * plus a distinct counter that changes only when a frequency crosses 0).
 * Every subarray ending at right and starting anywhere in [left, right]
 * qualifies, contributing (right - left + 1) subarrays. Each index enters
 * and leaves the window once per pass, so the total is O(n) time.
 */
public class SubarraysWithKDifferentIntegers {

    public static long subarraysWithKDistinct(int[] nums, int k) {
        if (nums == null) {
            throw new IllegalArgumentException("nums must not be null");
        }
        if (k < 0) {
            throw new IllegalArgumentException("k must be non-negative");
        }
        if (k == 0 || nums.length == 0) {
            return 0;
        }
        return atMostKDistinct(nums, k) - atMostKDistinct(nums, k - 1);
    }

    /** Number of subarrays containing at most k distinct values. */
    private static long atMostKDistinct(int[] nums, int k) {
        if (k == 0) {
            return 0;
        }
        Map<Integer, Integer> freq = new HashMap<>();
        int distinct = 0;
        int left = 0;
        long total = 0;
        for (int right = 0; right < nums.length; right++) {
            if (freq.merge(nums[right], 1, Integer::sum) == 1) {
                distinct++;
            }
            while (distinct > k) {
                // Evict nums[left]; distinct drops only when its last copy goes.
                if (freq.merge(nums[left], -1, Integer::sum) == 0) {
                    distinct--;
                }
                left++;
            }
            // All starts in [left, right] give a valid subarray ending at right.
            total += right - left + 1;
        }
        return total;
    }

    /** Brute-force oracle: expand from every start, tracking the distinct set. */
    private static long bruteForce(int[] nums, int k) {
        long total = 0;
        for (int start = 0; start < nums.length; start++) {
            Set<Integer> seen = new HashSet<>();
            for (int end = start; end < nums.length; end++) {
                seen.add(nums[end]);
                if (seen.size() == k) {
                    total++;
                } else if (seen.size() > k) {
                    break;
                }
            }
        }
        return total;
    }

    private static void check(int[] nums, int k, long expected) {
        long actual = subarraysWithKDistinct(nums, k);
        if (actual != expected) {
            throw new AssertionError("subarraysWithKDistinct(" + Arrays.toString(nums)
                    + ", " + k + ") = " + actual + ", expected " + expected);
        }
        System.out.println("PASS subarraysWithKDistinct(" + Arrays.toString(nums)
                + ", " + k + ") = " + actual);
    }

    public static void main(String[] args) {
        check(new int[] { 1, 2, 1, 2, 3 }, 2, 7);
        check(new int[] { 1, 2, 1, 3, 4 }, 3, 3);
        check(new int[] { 1, 1, 1, 1 }, 1, 10);          // every subarray
        check(new int[] { 1, 1, 1, 1 }, 2, 0);           // k beyond distinct count
        check(new int[] { 1, 2, 3, 4 }, 4, 1);           // only the whole array
        check(new int[] { 1, 2, 3, 4 }, 1, 4);           // singletons only
        check(new int[] { 1, 2, 3, 4 }, 2, 3);           // adjacent pairs only
        check(new int[] { 5 }, 1, 1);
        check(new int[] { 5 }, 0, 0);
        check(new int[] {}, 1, 0);
        check(new int[] { -1, -1, 2, -1, 2 }, 2, 9);
        check(new int[] { 1, 2, 1, 2, 1, 2 }, 2, 15);    // all but 6 singletons

        // Randomised cross-check against the brute-force oracle, small
        // value range so distinct-count boundaries are hit constantly.
        Random rng = new Random(44);
        for (int trial = 0; trial < 500; trial++) {
            int n = rng.nextInt(25);
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) {
                nums[i] = rng.nextInt(5) - 1;
            }
            int k = rng.nextInt(6);
            long expected = bruteForce(nums, k);
            long actual = subarraysWithKDistinct(nums, k);
            if (actual != expected) {
                throw new AssertionError("random trial " + trial + ": nums="
                        + Arrays.toString(nums) + ", k=" + k + " -> " + actual
                        + ", oracle " + expected);
            }
        }
        System.out.println("PASS 500 randomised trials vs brute-force oracle");

        // Large input: alternating two values, k=2 — every subarray of
        // length >= 2 qualifies: n(n+1)/2 - n.
        int n = 20_000;
        int[] alternating = new int[n];
        for (int i = 0; i < n; i++) {
            alternating[i] = i % 2;
        }
        long expectedLarge = (long) n * (n + 1) / 2 - n;
        long actualLarge = subarraysWithKDistinct(alternating, 2);
        if (actualLarge != expectedLarge) {
            throw new AssertionError("large alternating case: " + actualLarge
                    + ", expected " + expectedLarge);
        }
        System.out.println("PASS large alternating n=" + n + ", k=2 -> " + actualLarge);

        System.out.println("All checks passed.");
    }
}
