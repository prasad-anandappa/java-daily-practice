# Day 040 — Serialize and Deserialize Binary Tree

**Problem.** Design a codec for a binary tree: `serialize(root)` produces a single string, and `deserialize(data)` rebuilds the exact same tree — same values, same shape — including empty trees, skewed trees and negative values (LeetCode 297, Hard).

**Approach.** Preorder traversal with an explicit null marker (`#`) at every missing child. Plain preorder alone is ambiguous — `[1,2,3]` could be a left chain or a right chain — but recording every absent child pins the shape down, so deserialisation is a single linear scan: read the next token, `#` means a null child, otherwise build the node and recurse for left then right. The token stream is consumed through a shared queue, so each token is visited exactly once, and a truncated stream or a trailing token fails loudly instead of silently building a wrong tree. A level-order serialisation (the format LeetCode's own harness prints) is implemented as a second encoder and cross-checked against the preorder one on every test tree — two independent encodings agreeing is strong evidence both are right.

**Complexity.** O(n) time and O(n) space for both directions, n the node count. Serialisation output is O(n) tokens; recursion depth is O(h), the tree height (O(n) for a skewed tree, O(log n) for a balanced one).

**Takeaways.**
- The null marker is doing the real work: it turns a traversal into a complete encoding of the tree, not just a list of its values.
- Deserialisation needs no index arithmetic — a shared queue consumed left-to-right mirrors the preorder walk exactly, and any leftover tokens are proof of a malformed input.
- Two encodings of the same tree (preorder + level order) cross-check each other for free; when they agree on skewed, duplicate-value and negative-value trees, the codec is trustworthy.
- Failing loudly on bad input matters as much as the happy path: a codec that silently builds the wrong tree is worse than one that throws.
