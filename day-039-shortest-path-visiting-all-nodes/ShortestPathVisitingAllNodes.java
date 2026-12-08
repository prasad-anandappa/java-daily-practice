import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * Day 039 — Shortest Path Visiting All Nodes (LeetCode 847, Hard).
 *
 * Given an undirected connected graph with n nodes (edges as an adjacency
 * list), find the length of the shortest path that visits every node at
 * least once. The path may start and end at any node, and may revisit
 * nodes and reuse edges.
 *
 * Approach: multi-source BFS over the state (node, visitedMask). A state
 * records where the walk currently is and which nodes it has already
 * visited, so the BFS level is exactly the walk length and the first time
 * any state with mask == all-visited is dequeued, its distance is the
 * answer. Seed the queue with every node as a start (mask = 1 << node).
 * There are n * 2^n states; each expands over its neighbours, so the
 * work is O(n^2 * 2^n) time and O(n * 2^n) space — fine for n <= 12,
 * and that exponential state space is precisely why this is a Hard.
 */
public class ShortestPathVisitingAllNodes {

    public static int shortestPathLength(int[][] graph) {
        int n = graph.length;
        if (n == 1) {
            return 0;
        }
        int fullMask = (1 << n) - 1;
        boolean[][] seen = new boolean[n][1 << n];
        Queue<int[]> queue = new ArrayDeque<>();
        for (int start = 0; start < n; start++) {
            int mask = 1 << start;
            seen[start][mask] = true;
            queue.offer(new int[] { start, mask, 0 });
        }
        while (!queue.isEmpty()) {
            int[] state = queue.poll();
            int node = state[0];
            int mask = state[1];
            int dist = state[2];
            for (int next : graph[node]) {
                int nextMask = mask | (1 << next);
                if (nextMask == fullMask) {
                    return dist + 1;
                }
                if (!seen[next][nextMask]) {
                    seen[next][nextMask] = true;
                    queue.offer(new int[] { next, nextMask, dist + 1 });
                }
            }
        }
        throw new IllegalStateException("Connected graph must admit a walk visiting all nodes");
    }

    // --- Brute-force oracle (small graphs only): Floyd-Warshall all-pairs
    // distances, then the cheapest permutation of visit order. ---

    private static int oracle(int[][] graph) {
        int n = graph.length;
        final int inf = 1_000_000;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], inf);
            dist[i][i] = 0;
            for (int j : graph[i]) {
                dist[i][j] = 1;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                }
            }
        }
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        int best = Integer.MAX_VALUE;
        do {
            int cost = 0;
            for (int i = 1; i < n; i++) {
                cost += dist[order[i - 1]][order[i]];
            }
            best = Math.min(best, cost);
        } while (nextPermutation(order));
        return best;
    }

    private static boolean nextPermutation(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) {
            i--;
        }
        if (i < 0) {
            return false;
        }
        int j = a.length - 1;
        while (a[j] <= a[i]) {
            j--;
        }
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
        for (int l = i + 1, r = a.length - 1; l < r; l++, r--) {
            tmp = a[l];
            a[l] = a[r];
            a[r] = tmp;
        }
        return true;
    }

    private static void check(int[][] graph, int expected) {
        int actual = shortestPathLength(graph);
        if (actual != expected) {
            throw new AssertionError("shortestPathLength(" + Arrays.deepToString(graph)
                    + ") = " + actual + ", expected " + expected);
        }
        System.out.println("PASS shortestPathLength(" + Arrays.deepToString(graph)
                + ") = " + actual);
    }

    private static void checkAgainstOracle(int[][] graph) {
        int expected = oracle(graph);
        check(graph, expected);
    }

    public static void main(String[] args) {
        // LeetCode examples.
        check(new int[][] { { 1, 2, 3 }, { 0 }, { 0 }, { 0 } }, 4);
        check(new int[][] { { 1 }, { 0, 2, 4 }, { 1, 3, 4 }, { 2 }, { 1, 2 } }, 4);
        // Degenerate cases.
        check(new int[][] { {} }, 0);
        check(new int[][] { { 1 }, { 0 } }, 1);
        check(new int[][] { { 1 }, { 0, 2 }, { 1 } }, 2);
        // A line of 5 needs the full walk: 4 edges, start at an end.
        check(new int[][] { { 1 }, { 0, 2 }, { 1, 3 }, { 2, 4 }, { 3 } }, 4);
        // A star needs a return through the hub for each leaf: 2 * (n - 1).
        check(new int[][] { { 1, 2, 3, 4 }, { 0 }, { 0 }, { 0 }, { 0 } }, 6);
        // A cycle of 6: walk around, never backtrack.
        check(new int[][] { { 1, 5 }, { 0, 2 }, { 1, 3 }, { 2, 4 }, { 3, 5 }, { 4, 0 } }, 5);
        // Oracle cross-checks on small graphs (n <= 5).
        checkAgainstOracle(new int[][] { { 1, 2 }, { 0, 2, 3 }, { 0, 1, 3 }, { 1, 2 } });
        checkAgainstOracle(new int[][] { { 1, 3 }, { 0, 2 }, { 1, 3 }, { 0, 2 } });
        checkAgainstOracle(new int[][] { { 1, 2, 3, 4 }, { 0, 2 }, { 0, 1, 3 }, { 0, 2, 4 }, { 0, 3 } });
        checkAgainstOracle(new int[][] { { 1 }, { 0, 2, 3 }, { 1, 4 }, { 1, 4 }, { 2, 3 } });
        // Larger stress: a 12-node binary-tree-ish graph must finish fast.
        List<int[]> edges = new ArrayList<>();
        for (int i = 1; i < 12; i++) {
            edges.add(new int[] { i, (i - 1) / 2 });
        }
        int[][] tree = new int[12][];
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            adj.add(new ArrayList<>());
        }
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        for (int i = 0; i < 12; i++) {
            tree[i] = adj.get(i).stream().mapToInt(Integer::intValue).toArray();
        }
        long t0 = System.nanoTime();
        int treeAnswer = shortestPathLength(tree);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        if (treeAnswer != 16) {
            throw new AssertionError("12-node tree answer = " + treeAnswer + ", expected 16");
        }
        System.out.println("PASS 12-node tree = " + treeAnswer + " in " + ms + " ms");
        System.out.println("All checks passed.");
    }
}
