# Day 046 — Maximum Number of Robots Within Budget

**Problem.** Each robot `i` has a `chargeTimes[i]` and a `runningCosts[i]`. A contiguous group of `k` robots costs `max(chargeTimes) + k * sum(runningCosts)` over the group. Return the largest `k` that fits within `budget`, or `0` if no single robot does. (LeetCode 2398, Hard.)

**Approach.** Sliding window with two pointers. The cost function looks non-monotone at first glance — the `max` term can jump when an expensive robot enters — but every input is positive, so for a fixed right end, shrinking from the left can only lower the cost: `k` drops, the running-cost sum drops, and the maximum never rises. That makes the affordable windows ending at `right` a suffix of `[0..right]`, which is exactly the shape a two-pointer scan exploits: advance `right`, then advance `left` just until the window fits again, and record its width. The only expensive ingredient left is the window maximum, maintained with a monotonic deque of indices whose charge times strictly decrease — the front is always the current max, each index enters and leaves once, and equal charge times evict the older index so the survivor outlives the window edge. A running `long` sum of running costs completes the O(1) cost evaluation; `k * sumRunning` overflows `int` at the constraint limits, so the arithmetic stays in `long` throughout.

**Complexity.** O(n) time, O(n) space for the deque. The brute-force oracle (every contiguous group, cost built incrementally) is O(n²) and exists only to cross-check.

**Takeaways.**
- Before reaching for binary search or a segment tree, check monotonicity in each pointer separately: positivity of every term is what licenses the two-pointer scan here, even with a `max` in the cost.
- The monotonic deque is the standard answer to "window maximum under both-end movement" — a heap would work but pays O(log n) and needs lazy deletion of stale indices.
- Evicting equal values (`<=` when pushing) keeps the *newest* copy of the maximum in the deque, so the front never expires earlier than it must.
- Constraint arithmetic is part of the problem: `k` up to 5·10⁴ and `sumRunning` up to 5·10⁹ make the product a `long`, and the check suite includes a max-size case that would silently wrap in `int`.
