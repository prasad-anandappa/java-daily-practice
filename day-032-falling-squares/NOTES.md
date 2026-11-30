# Day 032 — Falling Squares

**Problem.** (LeetCode 699, Hard.) Squares fall one at a time onto the x-axis. Square `i` spans `[left, left + side)` and lands on the tallest earlier square overlapping that interval; its top becomes that base height plus its side. After each drop, report the tallest stack so far.

**Approach.** Coordinate compression + lazy segment tree. Every square edge (`left`, `left + side`) is a cut point, so the axis splits into elementary intervals `[xs[i], xs[i+1])` — a square covers a contiguous run of them and heights are constant across each one. The segment tree stores the max height per interval and supports range chmax (raise a whole interval to at least a new height) with lazy propagation. Each drop is one range-max query for the base, one range update to the new top, and a running global max.

**Complexity.** O(n log n) time, O(n) space for n squares — the compression is O(n log n) and each drop is two O(log n) tree operations. The naive "compare against every earlier square" is O(n²).

**Takeaways.**
- Coordinate compression turns a continuous range problem into a small discrete one: only endpoints matter, because nothing changes between two adjacent edges.
- The operation here is *chmax*, not assignment — a square never lowers a stack, so lazy tags merge with `max`, and the identity element is 0 (the ground).
- Half-open intervals `[l, r)` are load-bearing: squares that merely touch at an edge (`[0, 2)` and `[2, 3)`) do **not** overlap, and the compressed-interval mapping (`right = index(r) - 1`) encodes exactly that.
- A 200-trial randomised cross-check against an independent O(n²) oracle caught nothing — which is the point: the oracle is the test, the segment tree is the performance.
