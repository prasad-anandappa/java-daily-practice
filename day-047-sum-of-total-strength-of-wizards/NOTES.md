# Day 047 — Sum of Total Strength of Wizards

**Problem.** A contiguous group of wizards has total strength `min(strength) * sum(strength)` over the group. Return the sum of the total strengths of every contiguous group, modulo 1,000,000,007. (LeetCode 2281, Hard.)

**Approach.** Contribution counting: instead of enumerating groups, fix each index `i` as the designated minimum of the groups it owns and add `strength[i] * (sum of those groups' sums)`. A monotonic stack finds each index's ownership boundaries in O(n) total — the previous index with value `<= strength[i]` and the next index with value `< strength[i]`. The asymmetry is the whole trick for duplicates: with `<=` on one side and `<` on the other, a group whose minimum occurs several times is handed to exactly one occurrence, so nothing is double-counted or dropped. The owned groups are `[l..r]` with `l` in `(left, i]` and `r` in `[i, right)`. Writing each group sum as `P[r+1] - P[l]` over prefix sums `P`, the sum over all owned groups factorises into `leftCount * sum(P[i+1..right]) - rightCount * sum(P[left+1..i])`, and both of those range sums over `P` come from a prefix-of-prefix array `PP` in O(1). All arithmetic stays modulo MOD — at the constraint limits (`n` up to 10⁵, values up to 10⁹) the raw prefix-of-prefix reaches ~10¹⁹ and would overflow a `long`, so `P` and `PP` are reduced mod MOD as they are built and subtractions are normalised back into `[0, MOD)`.

**Complexity.** O(n) time, O(n) space. The brute-force oracle (every group, running min and sum) is O(n²) and exists only to cross-check, including 3,000 duplicates-heavy random cases that stress the tie-break.

**Takeaways.**
- "Sum over all subarrays of f(min) · g(sum)" almost always decomposes by designated minimum: monotonic stack for the ownership interval, prefix sums for the aggregate — the two halves never interact.
- Equal values are where contribution counting breaks. Pick one side strict and the other non-strict (`<=` left, `<` right here) and verify with an all-equal array, where the closed form is easy to compute by hand.
- Prefix-of-prefix sums turn "sum of all subarray sums over a rectangle of (l, r) choices" into two array lookups; the factorisation `leftCount * ΣP[right side] − rightCount * ΣP[left side]` is worth memorising.
- Modulo is not just output formatting: intermediate quantities (here `PP`) can overflow `long` long before the final answer does, so reduce at construction time, not at the end.
