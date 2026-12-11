import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

/**
 * Day 042 — Design Skiplist (LeetCode 1206, Hard).
 *
 * Implement a skiplist: an ordered multiset supporting add, search and
 * erase (removing a single occurrence) without any balanced-tree library.
 *
 * Approach: layered linked lists. Level 0 holds every element in sorted
 * order; each higher level is a sparser "express lane" containing a random
 * subset of the level below. A node's height is chosen geometrically
 * (promote with probability 1/2 per extra level), so the expected number
 * of steps at every level is O(1) and search/add/erase are expected
 * O(log n) — the same guarantee a balanced BST gives deterministically,
 * obtained here from randomness instead of rotations. Every mutation
 * first records the predecessor at each level (the update[] array), then
 * splices the new node in / unlinks the victim at exactly those levels.
 */
public class Skiplist {

    private static final int MAX_LEVEL = 32;

    private static final class Node {
        final int value;
        final Node[] next; // next[i] = successor at level i; length = height

        Node(int value, int height) {
            this.value = value;
            this.next = new Node[height];
        }
    }

    private final Node head = new Node(Integer.MIN_VALUE, MAX_LEVEL);
    private final Random random;
    private int levels = 1; // highest level currently in use
    private int size = 0;

    public Skiplist() {
        this(new Random());
    }

    /** Seeded constructor so the checks below are deterministic. */
    Skiplist(Random random) {
        this.random = random;
    }

    public int size() {
        return size;
    }

    /** Geometric height: 1 + number of successful coin flips, capped. */
    private int randomHeight() {
        int height = 1;
        while (height < MAX_LEVEL && random.nextBoolean()) {
            height++;
        }
        return height;
    }

    /**
     * Walk from the top level down, always advancing while the next value
     * is strictly less than target. Returns, per level, the last node with
     * value &lt; target — the splice points for add/erase, and the node
     * whose level-0 successor decides search.
     */
    private Node[] predecessors(int target) {
        Node[] update = new Node[MAX_LEVEL];
        Node cur = head;
        for (int level = levels - 1; level >= 0; level--) {
            while (cur.next[level] != null && cur.next[level].value < target) {
                cur = cur.next[level];
            }
            update[level] = cur;
        }
        return update;
    }

    public boolean search(int target) {
        Node[] update = predecessors(target);
        Node candidate = update[0].next[0];
        return candidate != null && candidate.value == target;
    }

    public void add(int num) {
        Node[] update = predecessors(num);
        int height = randomHeight();
        if (height > levels) {
            // Levels above the current top splice directly after the head.
            for (int level = levels; level < height; level++) {
                update[level] = head;
            }
            levels = height;
        }
        Node node = new Node(num, height);
        for (int level = 0; level < height; level++) {
            node.next[level] = update[level].next[level];
            update[level].next[level] = node;
        }
        size++;
    }

    /** Remove one occurrence; false if num is absent. */
    public boolean erase(int num) {
        Node[] update = predecessors(num);
        Node victim = update[0].next[0];
        if (victim == null || victim.value != num) {
            return false;
        }
        for (int level = 0; level < victim.next.length; level++) {
            update[level].next[level] = victim.next[level];
        }
        size--;
        // Shrink the active height so later walks skip empty express lanes.
        while (levels > 1 && head.next[levels - 1] == null) {
            levels--;
        }
        return true;
    }

    /** Level-0 contents in order — used by the checks to audit structure. */
    private List<Integer> toList() {
        List<Integer> out = new ArrayList<>(size);
        for (Node cur = head.next[0]; cur != null; cur = cur.next[0]) {
            out.add(cur.value);
        }
        return out;
    }

    /**
     * Structural audit: every level is sorted non-decreasing, and every
     * node on level L also appears on level L-1 (express lanes only ever
     * shortcut real elements, never invent them).
     */
    private void validateStructure() {
        for (int level = 0; level < levels; level++) {
            List<Node> nodes = new ArrayList<>();
            for (Node cur = head.next[level]; cur != null; cur = cur.next[level]) {
                if (!nodes.isEmpty() && nodes.get(nodes.size() - 1).value > cur.value) {
                    throw new AssertionError("level " + level + " not sorted");
                }
                if (cur.next.length <= level) {
                    throw new AssertionError("node on level " + level + " shorter than level");
                }
                nodes.add(cur);
            }
            if (level > 0) {
                // Two-pointer subsequence check against the level below.
                Node below = head.next[level - 1];
                for (Node node : nodes) {
                    while (below != null && below != node) {
                        below = below.next[level - 1];
                    }
                    if (below == null) {
                        throw new AssertionError(
                                "level " + level + " node missing from level " + (level - 1));
                    }
                }
            }
        }
        if (toList().size() != size) {
            throw new AssertionError("size field " + size + " != level-0 length " + toList().size());
        }
    }

    private static void expect(boolean actual, boolean expected, String what) {
        if (actual != expected) {
            throw new AssertionError(what + " = " + actual + ", expected " + expected);
        }
        System.out.println("PASS " + what + " = " + actual);
    }

    public static void main(String[] args) {
        // Canonical LeetCode example.
        Skiplist skiplist = new Skiplist(new Random(42));
        skiplist.add(1);
        skiplist.add(2);
        skiplist.add(3);
        expect(skiplist.search(0), false, "search(0) after {1,2,3}");
        skiplist.add(4);
        expect(skiplist.search(1), true, "search(1) after add(4)");
        expect(skiplist.erase(0), false, "erase(0) absent");
        expect(skiplist.erase(1), true, "erase(1)");
        expect(skiplist.search(1), false, "search(1) after erase(1)");
        skiplist.validateStructure();
        System.out.println("PASS structure valid, contents " + skiplist.toList());

        // Duplicates: erase removes exactly one occurrence.
        Skiplist dup = new Skiplist(new Random(7));
        dup.add(5);
        dup.add(5);
        dup.add(5);
        expect(dup.erase(5), true, "erase(5) first of three");
        expect(dup.search(5), true, "search(5) with two left");
        expect(dup.erase(5), true, "erase(5) second");
        expect(dup.erase(5), true, "erase(5) third");
        expect(dup.erase(5), false, "erase(5) exhausted");
        expect(dup.search(5), false, "search(5) empty");
        dup.validateStructure();
        System.out.println("PASS duplicates drain one at a time, size " + dup.size());

        // Descending inserts + boundary values (head sentinel must not leak).
        Skiplist edges = new Skiplist(new Random(99));
        for (int v = 100; v >= -100; v -= 10) {
            edges.add(v);
        }
        expect(edges.search(-100), true, "search(-100) minimum");
        expect(edges.search(100), true, "search(100) maximum");
        expect(edges.search(55), false, "search(55) gap");
        expect(edges.erase(-100), true, "erase(-100) minimum");
        expect(edges.search(-100), false, "search(-100) after erase");
        edges.validateStructure();
        System.out.println("PASS descending inserts + boundaries, contents " + edges.toList());

        // Randomised oracle cross-check against a TreeMap multiset:
        // every search/erase verdict and the final sorted contents must match.
        Skiplist subject = new Skiplist(new Random(20261211L));
        TreeMap<Integer, Integer> oracle = new TreeMap<>();
        Random ops = new Random(123456789L);
        int oracleSize = 0;
        for (int i = 0; i < 20_000; i++) {
            int value = ops.nextInt(500);
            int op = ops.nextInt(3);
            if (op == 0) {
                subject.add(value);
                oracle.merge(value, 1, Integer::sum);
                oracleSize++;
            } else if (op == 1) {
                boolean expected = oracle.getOrDefault(value, 0) > 0;
                if (subject.search(value) != expected) {
                    throw new AssertionError("search(" + value + ") disagrees with oracle at op " + i);
                }
            } else {
                boolean expected = oracle.getOrDefault(value, 0) > 0;
                if (subject.erase(value) != expected) {
                    throw new AssertionError("erase(" + value + ") disagrees with oracle at op " + i);
                }
                if (expected) {
                    oracle.merge(value, -1, Integer::sum);
                    oracleSize--;
                }
            }
            if (subject.size() != oracleSize) {
                throw new AssertionError("size disagrees with oracle at op " + i);
            }
            if (i % 2_000 == 0) {
                subject.validateStructure();
            }
        }
        subject.validateStructure();
        List<Integer> expectedContents = new ArrayList<>();
        oracle.forEach((value, count) -> {
            for (int c = 0; c < count; c++) {
                expectedContents.add(value);
            }
        });
        if (!subject.toList().equals(expectedContents)) {
            throw new AssertionError("final contents disagree with oracle");
        }
        System.out.println("PASS 20,000 random ops match TreeMap oracle, final size " + subject.size()
                + ", active levels " + subject.levels);

        System.out.println("All checks passed.");
    }
}
