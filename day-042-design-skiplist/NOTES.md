# Day 042 — Design Skiplist

**Problem.** (LeetCode 1206, Hard) Implement a skiplist — an ordered multiset with `add`, `search`, and `erase` (removing one occurrence) — from scratch, with no balanced-tree library.

**Approach.** Layered linked lists. Level 0 holds every element in sorted order; each higher level is an express lane containing a random subset of the level below. A new node's height is geometric — keep promoting with probability 1/2 — so about half the nodes reach level 1, a quarter level 2, and so on. Search starts at the top lane, advances while the next value is too small, then drops a level and repeats; the expected steps per level are O(1) over O(log n) levels. Every mutation first records the predecessor at each level (the `update[]` array from that same walk), then splices the node in or unlinks the victim at exactly those levels. Erasing the tallest node shrinks the active height so later walks skip empty lanes. A seeded `Random` constructor keeps the checks deterministic.

**Complexity.** Expected O(log n) time for add/search/erase, O(n) space (expected 2 pointers per node at p = 1/2). Worst case is O(n) with probability exponentially small in n — the guarantee is probabilistic, unlike a red-black tree's deterministic one, but the implementation needs no rotations or rebalancing cases.

**Takeaways.**
- Randomness can replace balancing machinery: geometric heights give the same expected shape as a balanced BST, which is why Redis sorted sets and LevelDB memtables use skiplists.
- The `update[]` predecessor array is the whole trick — one top-down walk finds every splice point, so insert and delete never re-search per level.
- Duplicates need care: predecessors stop at the *first* node `>= target`, so erase unlinks exactly one occurrence and search only inspects that first candidate.
- The checks audit structure, not just answers: each level sorted, each express-lane node present on the level below, plus 20,000 random operations cross-checked against a `TreeMap` multiset oracle.
