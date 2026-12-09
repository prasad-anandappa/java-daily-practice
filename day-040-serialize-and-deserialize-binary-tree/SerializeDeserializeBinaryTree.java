import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Day 040 — Serialize and Deserialize Binary Tree (LeetCode 297, Hard).
 *
 * Serialise a binary tree to a single string and deserialise it back, so the
 * round trip reproduces the exact tree (structure and values), including
 * empty trees, skewed trees and negative values.
 *
 * Approach: preorder traversal with an explicit null marker ("#"). A preorder
 * walk plus a marker at every missing child is unambiguous — unlike plain
 * preorder, it records the shape, so deserialisation is a single linear scan:
 * read the next token; "#" means a null child, otherwise build the node and
 * recurse for its left and right subtrees. The token stream is consumed
 * through a shared index, so each token is visited exactly once. The
 * deserialiser also rejects a truncated stream (a malformed input must fail
 * loudly rather than silently build a wrong tree).
 *
 * A level-order serialisation is shown as the alternative: it is the format
 * LeetCode's own test harness prints, so the two encodings are cross-checked
 * against each other on every test tree.
 *
 * Complexity: O(n) time and O(n) space for both directions, n the node count.
 * Serialisation output length is O(n) tokens; recursion depth is O(h), the
 * tree height (O(n) for a skewed tree).
 */
public class SerializeDeserializeBinaryTree {

    public static final class TreeNode {
        final int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }

        TreeNode(int val, TreeNode left, TreeNode right) {
            this.val = val;
            this.left = left;
            this.right = right;
        }
    }

    private static final String NULL = "#";
    private static final String SEP = ",";

    /** Preorder serialisation with "#" marking every missing child. */
    public static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        preorder(root, sb);
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1); // drop the trailing separator
        }
        return sb.toString();
    }

    private static void preorder(TreeNode node, StringBuilder sb) {
        if (node == null) {
            sb.append(NULL).append(SEP);
            return;
        }
        sb.append(node.val).append(SEP);
        preorder(node.left, sb);
        preorder(node.right, sb);
    }

    /** Inverse of {@link #serialize}: one linear scan over the token stream. */
    public static TreeNode deserialize(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        Queue<String> tokens = new LinkedList<>(Arrays.asList(data.split(SEP)));
        TreeNode root = build(tokens);
        if (!tokens.isEmpty()) {
            throw new IllegalArgumentException("Trailing tokens after tree: " + tokens);
        }
        return root;
    }

    private static TreeNode build(Queue<String> tokens) {
        String token = tokens.poll();
        if (token == null) {
            throw new IllegalArgumentException("Truncated serialisation: ran out of tokens");
        }
        if (token.equals(NULL)) {
            return null;
        }
        int val;
        try {
            val = Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad token in serialisation: '" + token + "'", e);
        }
        TreeNode node = new TreeNode(val);
        node.left = build(tokens);
        node.right = build(tokens);
        return node;
    }

    /** Level-order serialisation (the format LeetCode's harness prints). */
    public static String serializeLevelOrder(TreeNode root) {
        if (root == null) {
            return "";
        }
        List<String> tokens = new ArrayList<>();
        Queue<TreeNode> q = new LinkedList<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode node = q.poll();
            if (node == null) {
                tokens.add(NULL);
                continue;
            }
            tokens.add(Integer.toString(node.val));
            q.add(node.left);
            q.add(node.right);
        }
        // Trailing nulls carry no shape information; drop them.
        while (!tokens.isEmpty() && tokens.get(tokens.size() - 1).equals(NULL)) {
            tokens.remove(tokens.size() - 1);
        }
        return String.join(SEP, tokens);
    }

    /** Structural + value equality of two trees (null-safe). */
    public static boolean sameTree(TreeNode a, TreeNode b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.val == b.val && sameTree(a.left, b.left) && sameTree(a.right, b.right);
    }

    /** Preorder walk with nulls, for readable failure messages. */
    private static String shape(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        preorder(root, sb);
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private static void checkRoundTrip(TreeNode root, String expectedPreorder, String expectedLevelOrder) {
        String data = serialize(root);
        if (!data.equals(expectedPreorder)) {
            throw new AssertionError("serialize = '" + data + "', expected '" + expectedPreorder + "'");
        }
        String level = serializeLevelOrder(root);
        if (!level.equals(expectedLevelOrder)) {
            throw new AssertionError("serializeLevelOrder = '" + level
                    + "', expected '" + expectedLevelOrder + "'");
        }
        TreeNode back = deserialize(data);
        if (!sameTree(root, back)) {
            throw new AssertionError("round trip changed the tree: '" + shape(root)
                    + "' -> '" + shape(back) + "'");
        }
        // Serialising the rebuilt tree must reproduce the identical string.
        if (!serialize(back).equals(data)) {
            throw new AssertionError("re-serialisation differs: '" + serialize(back)
                    + "' vs '" + data + "'");
        }
        System.out.println("PASS roundTrip('" + data + "') levelOrder='" + level + "'");
    }

    private static void checkMalformed(String data) {
        try {
            deserialize(data);
        } catch (IllegalArgumentException e) {
            System.out.println("PASS malformed '" + data + "' rejected: " + e.getMessage());
            return;
        }
        throw new AssertionError("deserialize('" + data + "') should have failed");
    }

    public static void main(String[] args) {
        // Empty tree.
        checkRoundTrip(null, "#", "");

        // Single node, negative value.
        checkRoundTrip(new TreeNode(-7), "-7,#,#", "-7");

        // LeetCode's example: [1,2,3,null,null,4,5].
        TreeNode example = new TreeNode(1,
                new TreeNode(2),
                new TreeNode(3, new TreeNode(4), new TreeNode(5)));
        checkRoundTrip(example, "1,2,#,#,3,4,#,#,5,#,#", "1,2,3,#,#,4,5");

        // Left-skewed chain: shape is carried by the null markers alone.
        TreeNode skewed = new TreeNode(10,
                new TreeNode(9, new TreeNode(8, new TreeNode(7), null), null), null);
        checkRoundTrip(skewed, "10,9,8,7,#,#,#,#,#", "10,9,#,8,#,7");

        // Right-skewed chain with duplicate and zero values.
        TreeNode right = new TreeNode(0,
                null, new TreeNode(0, null, new TreeNode(0)));
        checkRoundTrip(right, "0,#,0,#,0,#,#", "0,#,0,#,0");

        // Full tree with mixed signs and a repeated value.
        TreeNode full = new TreeNode(-3,
                new TreeNode(5, new TreeNode(-1), new TreeNode(5)),
                new TreeNode(2, null, new TreeNode(9)));
        checkRoundTrip(full, "-3,5,-1,#,#,5,#,#,2,#,9,#,#", "-3,5,2,-1,5,#,9");

        // Malformed inputs must fail loudly, never build a wrong tree.
        checkMalformed("1,2");          // truncated: missing children
        checkMalformed("1,2,#,#,#,7"); // trailing tokens after a complete tree
        checkMalformed("1,x,#,#");     // non-numeric token

        System.out.println("All checks passed.");
    }
}
