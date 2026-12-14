# Day 043 — Substring with Concatenation of All Words

**Problem.** (LeetCode 30, Hard) Given a string `s` and a list of equal-length words, return every starting index where a substring of `s` is a concatenation of each word exactly as many times as it appears in the list, in any order, with nothing in between. Duplicate words in the list must each be used.

**Approach.** Equal word length `L` is the whole key: any valid window consists of `L`-sized tokens aligned to one of `L` residue classes modulo `L`. For each offset in `[0, L)`, slide a window over `s` in steps of `L`, treating each block as a token. A `need` map holds each word's required multiplicity; a `window` map holds the current window's. Three cases per token: an unknown token can never belong to a concatenation, so the window resets and restarts after it; a known token that exceeds its required count shrinks the window from the left until that word fits again (evicting, not resetting — earlier tokens may still pair with later ones); and when the window holds exactly `words.length` tokens, its left edge is an answer, after which it slides by one token so overlapping answers are still found. Answers from different offsets interleave, so the result is sorted at the end.

**Complexity.** O(n) token operations overall — each residue class scans its share of the string once, and every token enters and leaves a window at most once — with O(k) extra space for the two multiplicity maps (k = number of words), plus the substring allocations. The naive recount-every-window check is O(n · k); it survives here only as the test oracle.

**Takeaways.**
- Equal-length tokens turn a substring search into `L` independent sliding windows over a token stream — the residue-class split is what makes the linear bound possible.
- Multiplicity, not membership: duplicates in `words` mean the window must track counts and shrink on *over-full*, the same discipline as minimum-window substring but at token granularity.
- Reset vs shrink is the crux: a foreign token poisons everything before it, but a surplus copy of a real word only forces eviction up to its previous occurrence.
- The checks include the canonical examples, dense-overlap duplicates (`"aaaaaaaa"` with `["aa","aa"]`), and 3,000 seeded random cases over a two-letter alphabet cross-checked against a brute-force oracle, where matches and collisions are frequent.
