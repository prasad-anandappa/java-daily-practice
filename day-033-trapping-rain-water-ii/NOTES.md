# Day 033 — Trapping Rain Water II (LeetCode 407, Hard)

**Problem.** Given an `m x n` height map, compute how much rain water it can trap after raining. Water escapes over the border, so a cell can only hold water up to the lowest "wall" on any path from it to the border.

**Approach.** Push every border cell into a min-heap keyed by height, then expand inward like Dijkstra. The heap always yields the lowest boundary cell seen so far, which is exactly the water level for its unvisited neighbours: a neighbour traps `max(0, level - its height)` and then joins the boundary at `max(level, its height)`. Each cell enters the heap once, and the first time a cell is popped its level is final — the same greedy invariant that makes Dijkstra work, with "max height along the path" as the path cost.

**Complexity.** O(mn log mn) time, O(mn) space. The brute-force per-cell minimax path search (run as an independent oracle in `main`) is O((mn)² log mn) and only practical on small maps.

**Takeaways.**
- The 1D version (day 003) is two pointers from both ends; in 2D the "ends" are the whole border, and a min-heap is what keeps the lowest wall in front.
- A cell's trapped water is decided by the *lowest maximum* on any escape path, not by its nearest neighbour — a tall neighbour can hide a low escape route elsewhere.
- `max(level, neighbour height)` when re-inserting is the key step: the boundary's effective height only ever rises as the flood fills inward.
