# Day 045 — Minimum Window Subsequence

**Problem.** Given strings `s` and `t`, return the shortest substring of `s` that contains `t` as a subsequence (characters in order, not necessarily contiguous). Ties go to the earliest-starting window; if `t` is not a subsequence of `s`, return `""`. (LeetCode 727, Hard.)

**Approach.** A greedy two-pointer scan that matches `t` left to right finds *a* window, but not the shortest — it commits to the first occurrence of `t[0]`, which may be far earlier than needed, and shrinking afterwards only helps within that one match. Instead, track for every prefix of `t` the *latest* possible start of a window matching that prefix: `start[j]` is the latest index in `s` where a match of `t[0..j]` can begin using only the part of `s` scanned so far. Scanning `s` left to right, when `s[i] == t[j]`, `start[j]` inherits `start[j-1]` (or `i` itself for `j == 0`). Updating `start[]` right to left guarantees each character of `s` is used at most once per step — the same trick as 0/1 knapsack. After each position `i`, if `start[m-1]` is set, `s[start[m-1]..i]` is the shortest window ending at `i`; the answer is the best of those, updating only on a strictly shorter window so ties keep the earliest start.

**Complexity.** O(|s| · |t|) time, O(|t|) space. The brute-force oracle (every substring × subsequence test) is O(|s|² · |t|) and exists only to cross-check.

**Takeaways.**
- "Latest possible start per prefix" turns a greedy-match problem into a DP with a one-dimensional state — the mirror image of the usual "earliest finishing position" subsequence DP.
- Right-to-left in-place updates are the standard guard against reusing the current element; forgetting the direction silently allows one character of `s` to match two characters of `t`.
- Tie-breaking falls out of update strictness: `<` keeps the first (earliest) optimum, `<=` would keep the last — decide which the problem wants before writing the comparison.
- A tiny-alphabet randomised oracle (3,000 cases over `abc`) catches tie and reuse bugs far more reliably than hand-picked examples.
