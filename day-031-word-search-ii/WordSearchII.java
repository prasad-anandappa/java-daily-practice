import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Day 031 — Word Search II.
 *
 * Given an m x n board of lowercase letters and a list of words, return
 * every word that can be formed by a path of adjacent (up/down/left/right)
 * cells, each cell used at most once per word (LeetCode 212, Hard).
 *
 * Approach: insert all words into a trie, then run one DFS from every board
 * cell, walking down the trie as the path grows. A cell is visited in place
 * (temporarily overwritten with '#') and restored on backtrack, so no
 * separate visited array is needed. Two optimisations make the hard version
 * fast: (1) a word is recorded and then erased from its trie node, so the
 * same word can never be reported twice even if many paths spell it;
 * (2) after a DFS returns, any trie node left with no children is pruned
 * from its parent — once every word below a prefix is found, no future
 * search ever descends that branch again. O(W * L + m * n * 4^L) worst
 * case, where W is the word count and L the longest word; in practice the
 * trie prunes almost all dead branches at the first letter.
 */
public class WordSearchII {

    private static final class TrieNode {
        TrieNode[] next = new TrieNode[26];
        String word; // non-null only at a node that ends a word
    }

    public static List<String> findWords(char[][] board, String[] words) {
        TrieNode root = new TrieNode();
        for (String word : words) {
            TrieNode node = root;
            for (char c : word.toCharArray()) {
                int i = c - 'a';
                if (node.next[i] == null) {
                    node.next[i] = new TrieNode();
                }
                node = node.next[i];
            }
            node.word = word;
        }

        List<String> found = new ArrayList<>();
        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board[r].length; c++) {
                dfs(board, r, c, root, found);
            }
        }
        return found;
    }

    private static void dfs(char[][] board, int r, int c, TrieNode node, List<String> found) {
        if (r < 0 || r >= board.length || c < 0 || c >= board[r].length) {
            return;
        }
        char ch = board[r][c];
        if (ch == '#') {
            return;
        }
        TrieNode child = node.next[ch - 'a'];
        if (child == null) {
            return;
        }
        if (child.word != null) {
            found.add(child.word);
            child.word = null; // report each word once, however many paths spell it
        }

        board[r][c] = '#';
        dfs(board, r + 1, c, child, found);
        dfs(board, r - 1, c, child, found);
        dfs(board, r, c + 1, child, found);
        dfs(board, r, c - 1, child, found);
        board[r][c] = ch;

        if (isLeaf(child)) {
            node.next[ch - 'a'] = null; // prune: nothing below this prefix is left to find
        }
    }

    private static boolean isLeaf(TrieNode node) {
        for (TrieNode child : node.next) {
            if (child != null) {
                return false;
            }
        }
        return true;
    }

    // ---- brute-force oracle: one plain DFS per word, no trie, no pruning ----

    private static boolean wordExists(char[][] board, String word) {
        for (int r = 0; r < board.length; r++) {
            for (int c = 0; c < board[r].length; c++) {
                if (existsFrom(board, word, 0, r, c)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean existsFrom(char[][] board, String word, int i, int r, int c) {
        if (i == word.length()) {
            return true;
        }
        if (r < 0 || r >= board.length || c < 0 || c >= board[r].length
                || board[r][c] != word.charAt(i)) {
            return false;
        }
        char saved = board[r][c];
        board[r][c] = '#';
        boolean ok = existsFrom(board, word, i + 1, r + 1, c)
                || existsFrom(board, word, i + 1, r - 1, c)
                || existsFrom(board, word, i + 1, r, c + 1)
                || existsFrom(board, word, i + 1, r, c - 1);
        board[r][c] = saved;
        return ok;
    }

    private static List<String> oracle(char[][] board, String[] words) {
        Set<String> found = new HashSet<>();
        for (String word : words) {
            if (wordExists(board, word)) {
                found.add(word);
            }
        }
        return new ArrayList<>(found);
    }

    // ---- checks ----

    private static char[][] board(String[] rows) {
        char[][] b = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            b[i] = rows[i].toCharArray();
        }
        return b;
    }

    private static void check(String[] rows, String[] words, String[] expected) {
        List<String> actual = findWords(board(rows), words);
        Set<String> actualSet = new HashSet<>(actual);
        Set<String> expectedSet = new HashSet<>(Arrays.asList(expected));
        if (!actualSet.equals(expectedSet) || actual.size() != expectedSet.size()) {
            throw new AssertionError("findWords(" + Arrays.toString(rows) + ", "
                    + Arrays.toString(words) + ") = " + actual
                    + ", expected " + expectedSet);
        }
        System.out.println("PASS findWords(" + Arrays.toString(rows) + ") = " + actual);
    }

    private static void checkOracle(String[] rows, String[] words) {
        List<String> actual = findWords(board(rows), words);
        Set<String> expected = new HashSet<>(oracle(board(rows), words));
        if (!new HashSet<>(actual).equals(expected) || actual.size() != expected.size()) {
            throw new AssertionError("oracle mismatch on " + Arrays.toString(rows)
                    + " / " + Arrays.toString(words) + ": trie=" + actual
                    + ", oracle=" + expected);
        }
    }

    public static void main(String[] args) {
        check(new String[] { "oaan", "etae", "ihkr", "iflv" },
                new String[] { "oath", "pea", "eat", "rain" },
                new String[] { "eat", "oath" });
        check(new String[] { "ab", "cd" },
                new String[] { "abcb" },
                new String[] {});
        check(new String[] { "a" },
                new String[] { "a", "aa", "b" },
                new String[] { "a" });
        check(new String[] { "aa", "aa" },
                new String[] { "aaaa", "aaaaa", "aaa" },
                new String[] { "aaaa", "aaa" });
        // Same word spelled by several paths, and a duplicated word in the list.
        check(new String[] { "ab", "ba" },
                new String[] { "ab", "ab", "ba", "aba" },
                new String[] { "ab", "ba", "aba" });
        // Prefix sharing: "app", "appl" and "apply" all live under one branch.
        check(new String[] { "appl", "xxxy" },
                new String[] { "app", "appl", "apply", "apple" },
                new String[] { "app", "appl", "apply" });

        // Randomised oracle cross-check: 300 small boards, 3-letter alphabet.
        Random rng = new Random(31);
        for (int t = 0; t < 300; t++) {
            int rows = 1 + rng.nextInt(4);
            int cols = 1 + rng.nextInt(4);
            String[] b = new String[rows];
            for (int r = 0; r < rows; r++) {
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < cols; c++) {
                    sb.append((char) ('a' + rng.nextInt(3)));
                }
                b[r] = sb.toString();
            }
            int wCount = 1 + rng.nextInt(6);
            String[] words = new String[wCount];
            for (int i = 0; i < wCount; i++) {
                int len = 1 + rng.nextInt(5);
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < len; j++) {
                    sb.append((char) ('a' + rng.nextInt(3)));
                }
                words[i] = sb.toString();
            }
            checkOracle(b, words);
        }
        System.out.println("PASS 300 randomised oracle trials");
        System.out.println("All checks passed.");
    }
}
