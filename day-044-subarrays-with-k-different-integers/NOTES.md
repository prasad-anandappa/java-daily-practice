# Day 044 — Subarrays with K Different Integers

**Problem.** Given an integer array and `k`, count the subarrays containing exactly `k` distinct values (LeetCode 992, Hard).

**Approach.** A sliding window cannot count "exactly k" directly: for a fixed right edge, the valid left edges form a range whose endpoints are both moving targets, and shrinking past a duplicate doesn't change the distinct count. The fix is to count a monotone predicate twice — `exactly(k) = atMost(k) − atMost(k−1)`. For `atMost(k)`, keep the longest window ending at each right edge with at most `k` distinct values, tracked by a `HashMap` of value → frequency plus a distinct counter that only moves when a frequency crosses zero. Every start in `[left, right]` then gives a valid subarray ending at `right`, contributing `right − left + 1` at each step.

**Complexity.** O(n) time (two linear passes; each index enters and leaves each window once), O(min(n, distinct)) space for the frequency map. The brute-force oracle is O(n²).

**Takeaways.**
- "Exactly k" counting problems often decompose into `atMost(k) − atMost(k−1)` — the same trick powers nice-subarray and binary-subarray variants.
- A frequency map plus a distinct counter is the HashMap pattern for windowed distinctness: increment distinct only on 0→1, decrement only on 1→0.
- Counting subarrays ending at `right` (`right − left + 1` at a time) turns a window scan into a count without enumerating anything.
- Return `long`: with n = 20,000 the answer is ~2×10⁸ and grows quadratically, so `int` is a trap at scale.
