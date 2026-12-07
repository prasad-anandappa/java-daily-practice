# Day 038 — Longest Increasing Path in a Matrix (LeetCode 329, Hard)

**Problem.** Given an m × n integer matrix, find the length of the longest strictly increasing path. From a cell you may move up, down, left or right, and each step must go to a cell with a strictly larger value.

**Approach.** DFS with memoisation. For every cell, the longest path starting there is 1 + the best of its strictly-larger neighbours; the memo table stores that value once computed, so each cell's outgoing edges are explored exactly once. The answer is the maximum over all cells. The oracle cross-check in `main` runs the same DFS with no memo on the small test matrices and must agree.

**Complexity.** O(mn) time — each cell is computed once, each of its 4 edges examined once — and O(mn) space for the memo table, plus O(mn) recursion depth in the worst case (a monotone staircase).

**Takeaways.**
- Edges only go from smaller to larger values, so the implicit graph is a DAG — no visited set or cycle handling is needed; memoisation alone collapses the exponential naive recursion.
- "Longest path starting *here*" is the right subproblem: it composes cleanly (`1 + max(neighbours)`), while "longest path ending here" needs the reverse view.
- The memo table doubles as the visited marker: a non-zero entry means "already solved", which is why the base case needs no separate flag.
- A brute-force oracle on small inputs catches memo bugs (e.g. a stale entry) that hand-picked expected values might miss.
