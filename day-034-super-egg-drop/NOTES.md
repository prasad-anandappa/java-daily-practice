# Day 034 — Super Egg Drop

**Problem.** With `k` identical eggs and a building of `n` floors, find the critical floor `F` (the highest floor an egg survives) using the fewest drops in the worst case. A dropped egg breaks iff it falls from above `F`.

**Approach.** Flip the question: instead of "how many moves for `n` floors?", ask "how many floors can `m` moves cover with `k` eggs?" Call that maximum `dp[m][k]`. One drop from the optimal floor splits the building: if the egg breaks, the `m - 1` remaining moves with `k - 1` eggs resolve `dp[m-1][k-1]` floors below; if it survives, they resolve `dp[m-1][k]` floors above; plus the floor itself. So `dp[m][k] = dp[m-1][k-1] + dp[m-1][k] + 1`, and the answer is the smallest `m` with `dp[m][k] >= n`. A single row of `k + 1` longs, updated from high egg counts down so each step still reads the previous move's values, finds that `m` with no search over drop floors at all. The memoised drop-floor recurrence is kept as an oracle and cross-checked over a grid of small inputs.

**Complexity.** O(k · m) time where `m` is the answer, O(k) space. The textbook recurrence with a linear scan over first-drop floors costs O(k · n²) memoised; the moves-flip turns the search into a counting loop. `long` (not `int`) holds the coverage counts so large `n` cannot overflow the running totals.

**Takeaways.**
- Inverting a DP's question ("floors per move" instead of "moves per floor") can delete an entire search dimension — the same trick behind the classic egg-drop optimisation.
- Updating the row from high to low egg counts is what keeps each step reading the *previous* move's values; ascending order would silently reuse the current move's values and inflate the coverage.
- The oracle grid (k = 1..3, n = 0..30 plus larger spot checks) is what makes the flipped recurrence trustworthy — the closed form is too easy to get subtly wrong by hand.
