import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Day 033 — Trapping Rain Water II (LeetCode 407, Hard).
 *
 * Given an m x n height map, compute how much rain water it can trap after
 * raining. Water escapes over the border, so a cell can only hold water up
 * to the lowest "wall" on any path from it to the border.
 *
 * Approach: push every border cell into a min-heap keyed by height, then
 * expand inward like Dijkstra. The heap always yields the lowest boundary
 * cell seen so far, which is exactly the water level for its unvisited
 * neighbours: a neighbour traps max(0, level - its height) and then joins
 * the boundary at max(level, its height). Each cell enters the heap once.
 *
 * O(mn log mn) time, O(mn) space — versus the brute-force per-cell minimax
 * path search (used below as an independent oracle on small maps).
 */
public class TrappingRainWaterII {

    private static final int[][] DIRS = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

    public static int trapRainWater(int[][] heightMap) {
        int m = heightMap.length;
        if (m == 0) {
            return 0;
        }
        int n = heightMap[0].length;
        if (m < 3 || n < 3) {
            return 0;
        }
        boolean[][] visited = new boolean[m][n];
        PriorityQueue<int[]> heap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                if (r == 0 || r == m - 1 || c == 0 || c == n - 1) {
                    heap.offer(new int[] { heightMap[r][c], r, c });
                    visited[r][c] = true;
                }
            }
        }
        int water = 0;
        while (!heap.isEmpty()) {
            int[] cell = heap.poll();
            int level = cell[0];
            for (int[] d : DIRS) {
                int nr = cell[1] + d[0];
                int nc = cell[2] + d[1];
                if (nr < 0 || nr >= m || nc < 0 || nc >= n || visited[nr][nc]) {
                    continue;
                }
                visited[nr][nc] = true;
                water += Math.max(0, level - heightMap[nr][nc]);
                heap.offer(new int[] { Math.max(level, heightMap[nr][nc]), nr, nc });
            }
        }
        return water;
    }

    /** Oracle: for each cell, the cheapest (minimax) path to the border. */
    private static int trapRainWaterOracle(int[][] heightMap) {
        int m = heightMap.length;
        int n = heightMap[0].length;
        int total = 0;
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                total += Math.max(0, lowestEscapeHeight(heightMap, r, c) - heightMap[r][c]);
            }
        }
        return total;
    }

    private static int lowestEscapeHeight(int[][] heightMap, int sr, int sc) {
        int m = heightMap.length;
        int n = heightMap[0].length;
        int[][] best = new int[m][n];
        for (int[] row : best) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        PriorityQueue<int[]> heap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        best[sr][sc] = heightMap[sr][sc];
        heap.offer(new int[] { heightMap[sr][sc], sr, sc });
        while (!heap.isEmpty()) {
            int[] cell = heap.poll();
            int h = cell[0];
            int r = cell[1];
            int c = cell[2];
            if (h != best[r][c]) {
                continue;
            }
            if (r == 0 || r == m - 1 || c == 0 || c == n - 1) {
                return h;
            }
            for (int[] d : DIRS) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (nr < 0 || nr >= m || nc < 0 || nc >= n) {
                    continue;
                }
                int nh = Math.max(h, heightMap[nr][nc]);
                if (nh < best[nr][nc]) {
                    best[nr][nc] = nh;
                    heap.offer(new int[] { nh, nr, nc });
                }
            }
        }
        return best[sr][sc];
    }

    private static void check(int[][] map, int expected) {
        int actual = trapRainWater(map);
        if (actual != expected) {
            throw new AssertionError("trapRainWater = " + actual + ", expected " + expected
                    + " for " + Arrays.deepToString(map));
        }
        System.out.println("PASS trapRainWater = " + actual + " for " + Arrays.deepToString(map));
    }

    private static void checkOracle(int[][] map) {
        int fast = trapRainWater(map);
        int oracle = trapRainWaterOracle(map);
        if (fast != oracle) {
            throw new AssertionError("oracle mismatch: fast = " + fast + ", oracle = " + oracle
                    + " for " + Arrays.deepToString(map));
        }
        System.out.println("PASS oracle agrees (" + fast + ") for " + Arrays.deepToString(map));
    }

    public static void main(String[] args) {
        check(new int[][] {
                { 1, 4, 3, 1, 3, 2 },
                { 3, 2, 1, 3, 2, 4 },
                { 2, 3, 3, 2, 3, 1 } }, 4);
        check(new int[][] {
                { 3, 3, 3, 3, 3 },
                { 3, 2, 2, 2, 3 },
                { 3, 2, 1, 2, 3 },
                { 3, 2, 2, 2, 3 },
                { 3, 3, 3, 3, 3 } }, 10);
        check(new int[][] {
                { 5, 5, 5 },
                { 5, 1, 5 },
                { 5, 5, 5 } }, 4);
        check(new int[][] {
                { 1, 1, 1 },
                { 1, 1, 1 },
                { 1, 1, 1 } }, 0);
        check(new int[][] { { 1, 2, 3, 4 } }, 0);
        check(new int[][] { { 1 }, { 2 }, { 3 } }, 0);
        check(new int[][] {
                { 12, 13, 1, 12 },
                { 13, 4, 13, 12 },
                { 13, 8, 10, 12 },
                { 12, 13, 12, 12 },
                { 13, 13, 13, 13 } }, 14);
        checkOracle(new int[][] {
                { 1, 4, 3, 1, 3, 2 },
                { 3, 2, 1, 3, 2, 4 },
                { 2, 3, 3, 2, 3, 1 } });
        checkOracle(new int[][] {
                { 3, 3, 3, 3, 3 },
                { 3, 2, 2, 2, 3 },
                { 3, 2, 1, 2, 3 },
                { 3, 2, 2, 2, 3 },
                { 3, 3, 3, 3, 3 } });
        checkOracle(new int[][] {
                { 12, 13, 1, 12 },
                { 13, 4, 13, 12 },
                { 13, 8, 10, 12 },
                { 12, 13, 12, 12 },
                { 13, 13, 13, 13 } });
        checkOracle(new int[][] {
                { 9, 9, 9, 9, 9 },
                { 9, 1, 8, 2, 9 },
                { 9, 7, 3, 6, 9 },
                { 9, 4, 5, 1, 9 },
                { 9, 9, 9, 9, 9 } });
        checkOracle(new int[][] {
                { 2, 1, 2 },
                { 1, 1, 1 },
                { 2, 1, 2 } });
        System.out.println("All checks passed.");
    }
}
