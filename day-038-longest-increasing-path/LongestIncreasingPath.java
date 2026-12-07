import java.util.Arrays;

/**
 * Day 038 — Longest Increasing Path in a Matrix (LeetCode 329, Hard).
 *
 * Given an m x n integer matrix, find the length of the longest strictly
 * increasing path. From a cell you may move up, down, left or right, and
 * each step must go to a cell with a strictly larger value.
 *
 * Approach: depth-first search with memoisation. For every cell, the longest
 * path starting there is 1 + the best of its strictly-larger neighbours; the
 * memo table stores that value once computed, so each cell's outgoing edges
 * are explored exactly once. The answer is the maximum over all cells.
 * Because edges only go from smaller to larger values, the implicit graph
 * is a DAG — no visited set or cycle handling is needed; memoisation alone
 * turns the exponential naive recursion into a linear scan.
 *
 * A brute-force oracle (plain DFS without memo) cross-checks the memoised
 * result on the small test matrices.
 */
public class LongestIncreasingPath {

    private static final int[][] DIRS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

    public static int longestIncreasingPath(int[][] matrix) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            return 0;
        }
        int m = matrix.length;
        int n = matrix[0].length;
        int[][] memo = new int[m][n];
        int best = 0;
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                best = Math.max(best, dfs(matrix, r, c, memo));
            }
        }
        return best;
    }

    private static int dfs(int[][] matrix, int r, int c, int[][] memo) {
        if (memo[r][c] != 0) {
            return memo[r][c];
        }
        int best = 1;
        for (int[] d : DIRS) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr < 0 || nr >= matrix.length || nc < 0 || nc >= matrix[0].length) {
                continue;
            }
            if (matrix[nr][nc] > matrix[r][c]) {
                best = Math.max(best, 1 + dfs(matrix, nr, nc, memo));
            }
        }
        memo[r][c] = best;
        return best;
    }

    /** Brute-force oracle: the same DFS with no memo, for cross-checking. */
    private static int bruteForce(int[][] matrix) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            return 0;
        }
        int best = 0;
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[0].length; c++) {
                best = Math.max(best, bruteDfs(matrix, r, c));
            }
        }
        return best;
    }

    private static int bruteDfs(int[][] matrix, int r, int c) {
        int best = 1;
        for (int[] d : DIRS) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr < 0 || nr >= matrix.length || nc < 0 || nc >= matrix[0].length) {
                continue;
            }
            if (matrix[nr][nc] > matrix[r][c]) {
                best = Math.max(best, 1 + bruteDfs(matrix, nr, nc));
            }
        }
        return best;
    }

    private static void check(int[][] matrix, int expected) {
        int actual = longestIncreasingPath(matrix);
        int oracle = bruteForce(matrix);
        if (actual != expected) {
            throw new AssertionError("longestIncreasingPath(" + Arrays.deepToString(matrix)
                    + ") = " + actual + ", expected " + expected);
        }
        if (actual != oracle) {
            throw new AssertionError("memoised " + actual + " != brute-force oracle " + oracle
                    + " for " + Arrays.deepToString(matrix));
        }
        System.out.println("PASS longestIncreasingPath(" + Arrays.deepToString(matrix)
                + ") = " + actual + " (oracle agrees)");
    }

    public static void main(String[] args) {
        // LeetCode examples.
        check(new int[][] { { 9, 9, 4 }, { 6, 6, 8 }, { 2, 1, 1 } }, 4);
        check(new int[][] { { 3, 4, 5 }, { 3, 2, 6 }, { 2, 2, 1 } }, 4);
        check(new int[][] { { 1 } }, 1);
        // Monotone staircase: the whole matrix is one path.
        check(new int[][] { { 1, 2, 3 }, { 6, 5, 4 }, { 7, 8, 9 } }, 9);
        // All equal: no step is strictly increasing.
        check(new int[][] { { 7, 7 }, { 7, 7 } }, 1);
        // Strictly decreasing rows: longest run is 0->1->2->5 or 0->3->4->5.
        check(new int[][] { { 5, 4, 3 }, { 2, 1, 0 } }, 4);
        // Single row: 2->4->5 is the longest (1->3 dead-ends: 3's neighbours are smaller).
        check(new int[][] { { 1, 3, 2, 4, 5 } }, 3);
        check(new int[][] { { 5 }, { 4 }, { 3 }, { 2 }, { 1 } }, 5);
        // Empty matrix.
        check(new int[][] {}, 0);
        // A winding path that must turn: 1..8 snakes through the grid.
        check(new int[][] { { 1, 2, 3, 4 }, { 8, 7, 6, 5 }, { 9, 10, 11, 12 } }, 12);
        System.out.println("All checks passed.");
    }
}
