import java.util.Arrays;
import java.util.Random;

/**
 * Day 045 — Minimum Window Subsequence (LeetCode 727, Hard).
 *
 * Given strings s and t, return the shortest substring of s that contains t
 * as a subsequence. If several windows share the minimum length, return the
 * one that starts earliest. If t is not a subsequence of s, return "".
 *
 * Approach: a two-pointer scan that greedily matches t left-to-right finds
 * *a* window, but not the shortest one — the first match of t[0] may be far
 * earlier than needed. The fix is to track, for every prefix of t, the
 * latest possible start of a window matching that prefix and ending at or
 * before the current position in s:
 *
 *     start[j] = latest index in s where a match of t[0..j] can begin,
 *                using only s[0..i] and ending exactly at the latest
 *                possible position <= i.
 *
 * Scanning s left to right and updating start[] right to left (so each
 * character of s is used at most once per step, like 0/1 knapsack) keeps
 * this invariant: when s[i] == t[j], start[j] inherits start[j - 1] (or i
 * itself for j == 0, the latest possible start of a one-char match).
 * Whenever start[m - 1] is set after processing s[i], the window
 * s[start[m-1]..i] is the shortest window ending at i, so the global
 * optimum is the best of those. Updating only on a strictly shorter window
 * keeps the earliest-starting window among ties (equal length with an
 * earlier start also ends earlier, so it is seen first).
 *
 * O(|s| * |t|) time, O(|t|) space.
 */
public class MinimumWindowSubsequence {

    public static String minWindow(String s, String t) {
        if (s == null || t == null) {
            throw new IllegalArgumentException("s and t must not be null");
        }
        int n = s.length();
        int m = t.length();
        if (m == 0) {
            return "";
        }
        if (m > n) {
            return "";
        }

        int[] start = new int[m];
        Arrays.fill(start, -1);
        int bestStart = -1;
        int bestLen = Integer.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            // Right to left: start[j - 1] must still describe matches that
            // end strictly before i, so s[i] is never reused within a step.
            for (int j = m - 1; j >= 0; j--) {
                if (t.charAt(j) != c) {
                    continue;
                }
                start[j] = (j == 0) ? i : start[j - 1];
            }
            if (start[m - 1] != -1) {
                int len = i - start[m - 1] + 1;
                if (len < bestLen) {
                    bestLen = len;
                    bestStart = start[m - 1];
                    if (bestLen == m) {
                        break; // Cannot beat an exact contiguous match.
                    }
                }
            }
        }
        return bestStart == -1 ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    /** Brute-force oracle: every substring, subsequence test, same tie rule. */
    private static String bruteForce(String s, String t) {
        String best = null;
        for (int a = 0; a < s.length(); a++) {
            for (int b = a + t.length(); b <= s.length(); b++) {
                String window = s.substring(a, b);
                if (isSubsequence(t, window)
                        && (best == null || window.length() < best.length())) {
                    best = window;
                }
            }
        }
        return best == null ? "" : best;
    }

    private static boolean isSubsequence(String t, String window) {
        int j = 0;
        for (int i = 0; i < window.length() && j < t.length(); i++) {
            if (window.charAt(i) == t.charAt(j)) {
                j++;
            }
        }
        return j == t.length();
    }

    private static void check(String s, String t, String expected) {
        String actual = minWindow(s, t);
        if (!actual.equals(expected)) {
            throw new AssertionError("minWindow(\"" + s + "\", \"" + t + "\") = \""
                    + actual + "\", expected \"" + expected + "\"");
        }
        System.out.println("PASS minWindow(\"" + s + "\", \"" + t + "\") = \"" + actual + "\"");
    }

    public static void main(String[] args) {
        check("abcdebdde", "bde", "bcde");       // LeetCode example
        check("jmeqksfrsdcmsiwvaovztaqenprpvnbstl", "u", ""); // no match
        check("abc", "abc", "abc");              // exact match
        check("abc", "ac", "abc");               // spread across whole string
        check("aaaaa", "aa", "aa");              // earliest of many ties
        check("ababa", "aba", "aba");            // contiguous beats spread
        check("fgrqsqsnodwmxzkzxwqegkndaa", "fnok",
                bruteForce("fgrqsqsnodwmxzkzxwqegkndaa", "fnok")); // long case vs oracle
        check("", "a", "");                      // empty s
        check("abc", "", "");                    // empty t
        check("abc", "abcd", "");                // t longer than s
        check("cnhczmccqouqadqtmjjzl", "mm", "mccqouqadqtm"); // only two m's

        // Randomised cross-check against the brute-force oracle on a tiny
        // alphabet, where collisions and tie windows are frequent.
        Random rng = new Random(45);
        for (int trial = 0; trial < 3000; trial++) {
            String s = randomString(rng, rng.nextInt(14), "abc");
            String t = randomString(rng, 1 + rng.nextInt(4), "abc");
            String fast = minWindow(s, t);
            String slow = bruteForce(s, t);
            if (!fast.equals(slow)) {
                throw new AssertionError("mismatch s=\"" + s + "\" t=\"" + t
                        + "\": fast=\"" + fast + "\" oracle=\"" + slow + "\"");
            }
        }
        System.out.println("PASS 3000 randomised cases vs brute-force oracle");
        System.out.println("All checks passed.");
    }

    private static String randomString(Random rng, int len, String alphabet) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(alphabet.charAt(rng.nextInt(alphabet.length())));
        }
        return sb.toString();
    }
}
