import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/**
 * Day 032 — Falling Squares (LeetCode 699, Hard).
 *
 * Squares fall one at a time onto the x-axis. Square i is given by
 * [left, left + side) and lands on top of whatever is already under it:
 * its base is the maximum height of any earlier square overlapping that
 * interval, and its top becomes base + side. After each drop, report the
 * tallest stack so far.
 *
 * Approach: coordinate compression + lazy segment tree. All distinct
 * endpoints (left and left + side) split the axis into elementary intervals
 * [xs[i], xs[i+1]) — a square covers a contiguous run of them, and heights
 * are constant across each one. The segment tree stores the max height per
 * interval and supports range max-assign (raise a whole interval to at
 * least a new height) with lazy propagation, so each drop is one range-max
 * query plus one range update.
 *
 * O(n log n) time, O(n) space for n squares.
 */
public class FallingSquares {

    /** Lazy segment tree over m elementary intervals: range chmax + range max. */
    private static final class SegmentTree {
        private final int n;
        private final int[] tree; // max height in the node's range
        private final int[] lazy; // pending chmax to push down

        SegmentTree(int n) {
            this.n = n;
            this.tree = new int[4 * n];
            this.lazy = new int[4 * n];
        }

        private void push(int node) {
            if (lazy[node] != 0) {
                for (int child : new int[] { node * 2, node * 2 + 1 }) {
                    tree[child] = Math.max(tree[child], lazy[node]);
                    lazy[child] = Math.max(lazy[child], lazy[node]);
                }
                lazy[node] = 0;
            }
        }

        int query(int node, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) {
                return 0;
            }
            if (ql <= l && r <= qr) {
                return tree[node];
            }
            push(node);
            int mid = (l + r) / 2;
            return Math.max(query(node * 2, l, mid, ql, qr),
                    query(node * 2 + 1, mid + 1, r, ql, qr));
        }

        void update(int node, int l, int r, int ul, int ur, int value) {
            if (ur < l || r < ul) {
                return;
            }
            if (ul <= l && r <= ur) {
                tree[node] = Math.max(tree[node], value);
                lazy[node] = Math.max(lazy[node], value);
                return;
            }
            push(node);
            int mid = (l + r) / 2;
            update(node * 2, l, mid, ul, ur, value);
            update(node * 2 + 1, mid + 1, r, ul, ur, value);
            tree[node] = Math.max(tree[node * 2], tree[node * 2 + 1]);
        }

        int query(int l, int r) {
            return l > r ? 0 : query(1, 0, n - 1, l, r);
        }

        void update(int l, int r, int value) {
            if (l <= r) {
                update(1, 0, n - 1, l, r, value);
            }
        }
    }

    public static List<Integer> fallingSquares(int[][] positions) {
        // Coordinate compression: every square edge becomes a cut point.
        TreeSet<Integer> points = new TreeSet<>();
        for (int[] p : positions) {
            points.add(p[0]);
            points.add(p[0] + p[1]);
        }
        int[] xs = points.stream().mapToInt(Integer::intValue).toArray();
        // Elementary intervals [xs[i], xs[i+1]); at least one exists per square.
        SegmentTree st = new SegmentTree(Math.max(1, xs.length - 1));

        List<Integer> answer = new ArrayList<>();
        int tallest = 0;
        for (int[] p : positions) {
            int left = Arrays.binarySearch(xs, p[0]);
            int right = Arrays.binarySearch(xs, p[0] + p[1]) - 1;
            int base = st.query(left, right);
            int top = base + p[1];
            st.update(left, right, top);
            tallest = Math.max(tallest, top);
            answer.add(tallest);
        }
        return answer;
    }

    /** Independent O(n^2) oracle: a square's base is the tallest overlapping predecessor. */
    private static List<Integer> oracle(int[][] positions) {
        List<Integer> answer = new ArrayList<>();
        int[] tops = new int[positions.length];
        int tallest = 0;
        for (int i = 0; i < positions.length; i++) {
            int l = positions[i][0];
            int r = l + positions[i][1];
            int base = 0;
            for (int j = 0; j < i; j++) {
                int pl = positions[j][0];
                int pr = pl + positions[j][1];
                if (l < pr && pl < r) { // half-open intervals overlap
                    base = Math.max(base, tops[j]);
                }
            }
            tops[i] = base + positions[i][1];
            tallest = Math.max(tallest, tops[i]);
            answer.add(tallest);
        }
        return answer;
    }

    private static void check(int[][] positions, List<Integer> expected) {
        List<Integer> actual = fallingSquares(positions);
        if (!actual.equals(expected)) {
            throw new AssertionError("fallingSquares(" + Arrays.deepToString(positions)
                    + ") = " + actual + ", expected " + expected);
        }
        System.out.println("PASS fallingSquares(" + Arrays.deepToString(positions)
                + ") = " + actual);
    }

    public static void main(String[] args) {
        check(new int[][] { { 1, 2 }, { 2, 3 }, { 6, 1 } },
                List.of(2, 5, 5));
        check(new int[][] { { 100, 100 }, { 200, 100 } },
                List.of(100, 100));
        check(new int[][] { { 1, 5 }, { 2, 2 }, { 3, 2 } },
                List.of(5, 7, 9));
        check(new int[][] { { 0, 1 } }, List.of(1));
        check(new int[][] { { 1, 1 }, { 1, 1 }, { 1, 1 } },
                List.of(1, 2, 3));
        // Touching edges do not overlap: [0,2) and [2,3) share no interior.
        check(new int[][] { { 0, 2 }, { 2, 3 } }, List.of(2, 3));
        // A later square can bridge two earlier stacks and rise above both.
        check(new int[][] { { 0, 2 }, { 5, 2 }, { 1, 5 } },
                List.of(2, 2, 7));

        // Randomised cross-check against the O(n^2) oracle.
        Random rng = new Random(42);
        for (int trial = 0; trial < 200; trial++) {
            int n = 1 + rng.nextInt(30);
            int[][] positions = new int[n][2];
            for (int i = 0; i < n; i++) {
                positions[i][0] = rng.nextInt(50);
                positions[i][1] = 1 + rng.nextInt(10);
            }
            List<Integer> expected = oracle(positions);
            List<Integer> actual = fallingSquares(positions);
            if (!actual.equals(expected)) {
                throw new AssertionError("oracle mismatch on "
                        + Arrays.deepToString(positions) + ": got " + actual
                        + ", expected " + expected);
            }
        }
        System.out.println("PASS 200 randomised oracle cross-checks");
        System.out.println("All checks passed.");
    }
}
