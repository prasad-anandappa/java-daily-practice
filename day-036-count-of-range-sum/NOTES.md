# Day 036 — Count of Range Sum

**Problem.** Given an integer array `nums` and bounds `lower <= upper`, count the contiguous subarrays whose sum lies in `[lower, upper]`. LeetCode 327 (Hard).

**Approach.** Prefix sums turn a subarray sum into a difference: with `P[0] = 0` and `P[i] = nums[0] + ... + nums[i-1]`, subarray `nums[i..j-1]` sums to `P[j] - P[i]`. The task becomes counting pairs `(i, j)`, `i < j`, with `lower <= P[j] - P[i] <= upper`. A merge-sort divide and conquer does it: recurse on each half of `P`, then count cross pairs while both halves are sorted — for a fixed `j`, the valid `i` satisfy `P[j] - upper <= P[i] <= P[j] - lower`, an interval in the sorted left half, so two monotone pointers find its ends in O(1) amortised per `j`. A standard merge step then restores sorted order.

**Complexity.** O(n log n) time, O(n) space for the prefix array and merge buffer. The brute-force oracle is O(n²).

**Takeaways.**
- "Subarray sum in a range" is a pair-counting problem on prefix sums — the same reduction behind subarray-sum-equals-K, but the range version needs order, not just a hashmap.
- Sorting the halves is what makes the cross-count linear per level: a sorted array turns an interval query into two pointer walks.
- Prefix sums must be `long`: `n * 2^31` overflows `int`, and a wrapped prefix sum would silently miscount — the near-`Integer.MAX_VALUE` checks pin this down.
- The two pointers only move forward because `P[j]` grows as `j` advances through the sorted right half — monotonicity is the whole trick, and it breaks if the halves aren't sorted before counting.
