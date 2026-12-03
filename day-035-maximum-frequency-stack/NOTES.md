# Day 035 — Maximum Frequency Stack

**Problem.** Design a stack with `push(x)` and `pop()`, where `pop()` removes and returns the most frequent element. Ties go to the element closest to the top (most recently pushed among the tied ones). LeetCode 895 (Hard).

**Approach.** Group elements by frequency instead of by value. A `HashMap` tracks each value's current frequency; a second map holds one stack per frequency, where `groups[f]` contains the values pushed while their frequency became `f`, in push order. `push` increments the value's frequency and appends it to that frequency's stack; `pop` takes the top of the `maxFreq` stack and decrements the value's frequency, dropping `maxFreq` when its group empties. The tie-break falls out of the structure: within a frequency group, insertion order *is* recency order, so the group's top is exactly "most frequent, then most recent".

**Complexity.** O(1) amortised time per `push`/`pop`, O(n) space for the frequency map and the groups (each pushed element sits in exactly one group at a time).

**Takeaways.**
- When the query is "most frequent, then most recent", index by frequency and let stack order carry recency — no comparator or heap needed.
- `maxFreq` only ever moves by ±1 per operation, so tracking it with a plain int is exact; no heap maintenance to keep it honest.
- The naive oracle (rescan the whole history per pop) is O(n) per pop and trivially correct — a cheap cross-check that catches any tie-break or `maxFreq`-fallback bug across thousands of randomised operations.
