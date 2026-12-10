# Day 041 — Dining Philosophers

**Problem.** (LeetCode 1226) Five philosophers share five forks. Each philosopher needs both adjacent forks to eat; a fork can be held by only one philosopher at a time. Implement `wantsToEat` so all five eat without deadlock or starvation.

**Approach.** A "waiter" semaphore with 4 permits caps the seated philosophers at four. With at most four seated and five forks, the circular-wait condition can never form: some seated philosopher always finds a free fork, so progress is guaranteed structurally rather than by timeout or luck. Each fork is a `ReentrantLock` for mutual exclusion. Philosopher `i` takes fork `i` as left and fork `(i+1) % 5` as right; the permit is released in a `finally` so an interruption can never strand the table.

**Complexity.** O(1) synchronisation work per meal; at most 4 of 5 philosophers eat concurrently, so throughput is near-optimal for a deadlock-free table. Memory is O(1) — five locks and one semaphore.

**Takeaways.**
- Deadlock needs all four Coffman conditions; breaking *circular wait* with a waiter (N−1 permits for N philosophers) is the classic structural fix — no timeouts, no retries, no luck.
- The harness enforces the invariants at runtime instead of trusting the code: fork ownership is tracked with atomic compare-and-set, eating requires holding both forks, and a join timeout turns a deadlock into a loud failure.
- Ownership bookkeeping must be released *while the lock is still held* — clearing it after unlock lets the next holder see a fork that looks double-held. Ordering of bookkeeping vs. unlock is itself a concurrency bug class.
- Stress runs matter: 200 meals per philosopher exercises far more interleavings than a single round, and the deadlock check only has teeth when threads genuinely contend.
