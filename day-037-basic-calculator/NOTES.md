# Day 037 — Basic Calculator

**Problem.** Evaluate a string expression of non-negative integers, `+`, `-`, parentheses and spaces (LeetCode 224, Hard). Multi-digit numbers, unary minus (`-(3+2)`) and arbitrarily nested parentheses must all work.

**Approach.** One left-to-right scan with an explicit stack, tracking the running result of the current scope and the sign applying to the number being read. On `(` push the enclosing result and sign and start a fresh scope; on `)` fold the finished scope back as `sign * scopeResult + outerResult`. Because the sign is carried separately, a leading `-` and a `-` directly before `(` need no special-casing — the same code path handles both. Spaces are simply skipped; digits accumulate into the current number.

**Complexity.** O(n) time, O(d) space where d is the maximum parenthesis nesting depth (the stack holds two integers per open scope).

**Takeaways.**
- Parentheses are a scope problem: push on open, fold on close — the same shape as evaluating nested function calls.
- Keeping `result`, `sign` and `number` as separate accumulators avoids a tokeniser entirely; the scan is the parser.
- Unary minus disappears as a special case once the sign is state rather than an operator on a value.
- The classic trap is forgetting to flush the pending number at `)` and at the end of the string — both spots need `result += sign * number`.
