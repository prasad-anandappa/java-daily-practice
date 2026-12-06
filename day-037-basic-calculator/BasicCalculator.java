import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Day 037 — Basic Calculator (LeetCode 224, Hard).
 *
 * Evaluate a string expression containing non-negative integers, '+', '-',
 * parentheses and spaces. Multi-digit numbers, unary minus (e.g. "-(3+2)")
 * and arbitrarily nested parentheses are all supported.
 *
 * Approach: single left-to-right scan with an explicit stack. Keep the
 * running result of the current (innermost open) scope and the sign that
 * applies to the number being read. On '(' push the current result and sign
 * and start a fresh scope; on ')' pop the enclosing sign and result and fold
 * the finished scope back in as sign * scopeResult + outerResult. The sign
 * handling makes a leading '-' and a '-' directly before '(' fall out
 * naturally — no special-casing of unary minus is needed.
 *
 * O(n) time, O(d) space where d is the maximum parenthesis nesting depth.
 */
public class BasicCalculator {

    public static int calculate(String s) {
        Deque<Integer> stack = new ArrayDeque<>();
        int result = 0; // result of the current scope
        int sign = 1;   // sign applying to the number being read
        int number = 0; // number being accumulated, digit by digit

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) {
                number = number * 10 + (c - '0');
            } else if (c == '+' || c == '-') {
                result += sign * number;
                number = 0;
                sign = (c == '+') ? 1 : -1;
            } else if (c == '(') {
                // Save the enclosing scope; start a fresh one.
                stack.push(result);
                stack.push(sign);
                result = 0;
                sign = 1;
            } else if (c == ')') {
                result += sign * number;
                number = 0;
                // Fold the finished scope back into its parent.
                result *= stack.pop(); // sign that preceded '('
                result += stack.pop(); // result accumulated before '('
            }
            // Spaces are ignored.
        }
        return result + sign * number;
    }

    private static void check(String expr, int expected) {
        int actual = calculate(expr);
        if (actual != expected) {
            throw new AssertionError("calculate(\"" + expr + "\") = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS calculate(\"" + expr + "\") = " + actual);
    }

    public static void main(String[] args) {
        // LeetCode examples.
        check("1 + 1", 2);
        check(" 2-1 + 2 ", 3);
        check("(1+(4+5+2)-3)+(6+8)", 23);

        // Unary minus and minus directly before a parenthesis.
        check("-(3+2)", -5);
        check("1-(5)", -4);
        check("2-(5-6)", 3);

        // Nested parentheses, multi-digit numbers, single values.
        check("((1))", 1);
        check("10 - (2 + 3) - (4 - 5)", 6);
        check("2147483647", 2147483647);
        check("0", 0);
        check("1+2-3+4-5+6", 5);
        check("((10+20)-(5+5))+((3-1))", 22);
        check("  (  7  )  ", 7);
        check("100-(50-(25-(10-5)))", 70);
        System.out.println("All checks passed.");
    }
}
