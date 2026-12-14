import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Day 043 — Substring with Concatenation of All Words (LeetCode 30, Hard).
 *
 * Given a string s and a list of equal-length words, return every starting
 * index where a substring of s is a concatenation of each word exactly as
 * many times as it appears in the list, in any order, with nothing between.
 *
 * Approach: because every word has the same length L, any valid window is
 * aligned to one of L residue classes modulo L. For each offset in
 * [0, L), slide a window over s in steps of L, treating each L-block as a
 * token. A HashMap holds the required multiplicity of each word; a second
 * map holds the window's current multiplicities. An unknown token resets
 * the window outright; a token that pushes its word over the required
 * count shrinks the window from the left until that word fits again. When
 * the window holds exactly words.length tokens, its left edge is an answer.
 * Each character is examined once per its residue class, so the scan is
 * O(n) tokens total instead of re-checking every window from scratch.
 */
public class SubstringWithConcatenation {

    public static List<Integer> findSubstring(String s, String[] words) {
        List<Integer> result = new ArrayList<>();
        if (s == null || words == null || words.length == 0 || s.isEmpty()) {
            return result;
        }
        int wordLen = words[0].length();
        if (wordLen == 0) {
            throw new IllegalArgumentException("words must be non-empty");
        }
        Map<String, Integer> need = new HashMap<>();
        for (String word : words) {
            if (word.length() != wordLen) {
                throw new IllegalArgumentException("all words must have equal length");
            }
            need.merge(word, 1, Integer::sum);
        }
        int totalLen = wordLen * words.length;
        if (s.length() < totalLen) {
            return result;
        }

        for (int offset = 0; offset < wordLen; offset++) {
            Map<String, Integer> window = new HashMap<>();
            int left = offset;   // start index of the current window
            int count = 0;       // tokens currently in the window
            for (int right = offset; right + wordLen <= s.length(); right += wordLen) {
                String token = s.substring(right, right + wordLen);
                Integer required = need.get(token);
                if (required == null) {
                    // A foreign token can never be part of a concatenation:
                    // discard the whole window and restart after it.
                    window.clear();
                    count = 0;
                    left = right + wordLen;
                    continue;
                }
                window.merge(token, 1, Integer::sum);
                count++;
                // Over-full on this word: evict from the left until it fits.
                // The evicted tokens are all known words, so the loop must
                // reach the surplus copy of `token` and terminate.
                while (window.get(token) > required) {
                    String evicted = s.substring(left, left + wordLen);
                    window.merge(evicted, -1, Integer::sum);
                    count--;
                    left += wordLen;
                }
                if (count == words.length) {
                    result.add(left);
                    // Slide by one token so overlapping answers are found.
                    String evicted = s.substring(left, left + wordLen);
                    window.merge(evicted, -1, Integer::sum);
                    count--;
                    left += wordLen;
                }
            }
        }
        result.sort(null);
        return result;
    }

    /** Brute-force oracle: recount every candidate window from scratch. */
    private static List<Integer> bruteForce(String s, String[] words) {
        List<Integer> result = new ArrayList<>();
        int wordLen = words[0].length();
        int totalLen = wordLen * words.length;
        Map<String, Integer> need = new HashMap<>();
        for (String word : words) {
            need.merge(word, 1, Integer::sum);
        }
        for (int start = 0; start + totalLen <= s.length(); start++) {
            Map<String, Integer> seen = new HashMap<>();
            boolean ok = true;
            for (int i = 0; i < words.length; i++) {
                String token = s.substring(start + i * wordLen, start + (i + 1) * wordLen);
                if (!need.containsKey(token)
                        || seen.merge(token, 1, Integer::sum) > need.get(token)) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                result.add(start);
            }
        }
        return result;
    }

    private static void check(String s, String[] words, List<Integer> expected) {
        List<Integer> actual = findSubstring(s, words);
        if (!actual.equals(expected)) {
            throw new AssertionError("findSubstring(\"" + s + "\", "
                    + java.util.Arrays.toString(words) + ") = " + actual
                    + ", expected " + expected);
        }
        System.out.println("PASS findSubstring(\"" + s + "\", "
                + java.util.Arrays.toString(words) + ") = " + actual);
    }

    public static void main(String[] args) {
        check("barfoothefoobarman", new String[] { "foo", "bar" }, List.of(0, 9));
        check("wordgoodgoodgoodbestword",
                new String[] { "word", "good", "best", "word" }, List.of());
        check("barfoofoobarthefoobarman",
                new String[] { "bar", "foo", "the" }, List.of(6, 9, 12));
        check("lingmindraboofooowingdingbarrwingmonkeypoundcake",
                new String[] { "fooo", "barr", "wing", "ding", "wing" }, List.of(13));
        // Duplicate words: multiplicity matters, overlaps all count.
        check("aaaaaaaa", new String[] { "aa", "aa" }, List.of(0, 1, 2, 3, 4));
        check("ababab", new String[] { "ab", "ab" }, List.of(0, 2));
        // Over-full shrink: the first "aa" must be evicted, not the window reset.
        check("aaaabb", new String[] { "aa", "bb" }, List.of(2));
        // Foreign token resets; answer only after it.
        check("xyzfoobar", new String[] { "foo", "bar" }, List.of(3));
        check("a", new String[] { "a" }, List.of(0));
        check("ab", new String[] { "ba" }, List.of());
        check("", new String[] { "a" }, List.of());

        // Randomised cross-check against the brute-force oracle. A tiny
        // alphabet and short words make matches (and duplicate words) dense.
        Random random = new Random(42);
        String[] pool = { "aa", "ab", "ba", "bb" };
        for (int trial = 0; trial < 3000; trial++) {
            int wordCount = 1 + random.nextInt(4);
            String[] words = new String[wordCount];
            for (int i = 0; i < wordCount; i++) {
                words[i] = pool[random.nextInt(pool.length)];
            }
            StringBuilder sb = new StringBuilder();
            int len = random.nextInt(25);
            for (int i = 0; i < len; i++) {
                sb.append((char) ('a' + random.nextInt(2)));
            }
            String s = sb.toString();
            List<Integer> actual = findSubstring(s, words);
            List<Integer> expected = bruteForce(s, words);
            if (!actual.equals(expected)) {
                throw new AssertionError("oracle mismatch: s=\"" + s + "\" words="
                        + java.util.Arrays.toString(words)
                        + " actual=" + actual + " expected=" + expected);
            }
        }
        System.out.println("PASS 3000 randomised cases vs brute-force oracle");
        System.out.println("All checks passed.");
    }
}
