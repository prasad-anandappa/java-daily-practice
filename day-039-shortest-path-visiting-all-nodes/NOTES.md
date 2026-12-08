# Day 039 — Shortest Path Visiting All Nodes (LeetCode 847, Hard)

**Problem.** Given an undirected connected graph with n nodes (n ≤ 12), find the length of the shortest path that visits every node at least once. The walk may start and end anywhere, and may revisit nodes and reuse edges.

**Approach.** Multi-source BFS over the state `(node, visitedMask)`. The state records both where the walk is and which nodes it has already covered, so the BFS level *is* the walk length: the first time any state with `mask == (1 << n) - 1` is reached, its distance is the answer. Seed the queue with every node as a possible start (`mask = 1 << node`) and mark each `(node, mask)` pair visited once, so no state is expanded twice.

**Complexity.** O(n² · 2ⁿ) time — n · 2ⁿ states, each expanding over its neighbours — and O(n · 2ⁿ) space for the visited table. The exponential state space is exactly why this is a Hard; the constraint n ≤ 12 keeps it tractable (12 · 4096 states).

**Takeaways.**
- When the future depends on *history* (which nodes are already visited), not just position, the history must become part of the state — here as a bitmask, turning a shortest-path problem into BFS over an expanded state graph.
- BFS over states gives the optimum for free: the first full-mask state dequeued is minimal, with no priority queue needed (all edges cost 1).
- A tree-walk identity cross-checks the stress case: visiting all nodes of a tree costs `2·(n−1) − diameter` — every edge is traversed twice except those on the final path, traversed once. The 12-node tree (diameter 6) therefore needs exactly 16, which the BFS confirms.
- A permutation + Floyd–Warshall oracle on small graphs catches state-encoding bugs (e.g. a wrong mask update) that hand-picked expected values might miss.
