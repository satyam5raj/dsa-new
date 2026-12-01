/*
 * ============================================================================
 *  EASY 01 : DIAMETER OF BINARY TREE                          LeetCode #543
 *  https://leetcode.com/problems/diameter-of-binary-tree/
 *  Stage 5 · Pattern 46 · Diameter and Balanced Trees
 *  Run:  java E01_DiameterOfBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length (in EDGES) of the longest path between any two nodes. It need not pass
 *    through the root.
 *      [1,2,3,4,5] -> 3   (4-2-1-3 or 5-2-1-3)
 *
 *  HOW TO THINK ABOUT IT
 *    The longest path bends at some node; there it's height(left) + height(right) edges
 *    (height counted in nodes = edges of the arm plus the link to this node).
 *
 *            1            height(2) = 2, height(3) = 1 -> through 1: 2 + 1 = 3
 *           / \
 *          2   3
 *         / \
 *        4   5
 *
 *    The root is not always the bend:
 *              1
 *             /           through 1: 4 + 0 = 4
 *            2            through 2: 3 + 3 = 6  <- longest path is entirely in 2's subtree
 *          /   \
 *        ...   ...
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. For every node, call height() on both children -> O(n^2) worst.
 *    2. One postorder returning height and updating the global max of L + R.
 *
 *  APPROACH 1 · height() AT EVERY NODE                   Time O(n^2) worst  Space O(h)
 *  APPROACH 2 · POSTORDER HEIGHT + GLOBAL (best)         Time O(n)          Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each node compute the two subtree heights; the diameter is the best sum."
 *    Post:  "The height recursion already computes L and R at every node, so I update
 *            best = max(best, L + R) inside it and return 1 + max(L, R)."
 *
 *  EDGE CASES   single node -> 0; skewed chain -> n - 1.
 * ============================================================================
 */

import java.util.*;

public class E01_DiameterOfBinaryTree {
    // ---------- binary tree helpers (LeetCode level-order format) ----------
    static class TreeNode {
        int val; TreeNode left, right;
        TreeNode(int v) { val = v; }
        TreeNode(int v, TreeNode l, TreeNode r) { val = v; left = l; right = r; }
    }
    static TreeNode tree(Integer... v) {                         // [1,2,3,null,5] -> tree
        if (v.length == 0 || v[0] == null) return null;
        TreeNode root = new TreeNode(v[0]);
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        for (int i = 1; i < v.length && !q.isEmpty(); ) {
            TreeNode cur = q.poll();
            if (i < v.length && v[i] != null) q.add(cur.left = new TreeNode(v[i])); i++;
            if (i < v.length && v[i] != null) q.add(cur.right = new TreeNode(v[i])); i++;
        }
        return root;
    }
    static List<Integer> level(TreeNode root) {                  // tree -> [1,2,3,null,5]
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        List<TreeNode> order = new ArrayList<>();
        if (root != null) { q.add(root); }
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            order.add(n);
            if (n != NIL) { q.add(n.left == null ? NIL : n.left); q.add(n.right == null ? NIL : n.right); }
        }
        for (TreeNode n : order) out.add(n == NIL ? null : n.val);
        while (!out.isEmpty() && out.get(out.size() - 1) == null) out.remove(out.size() - 1);
        return out;
    }
    static final TreeNode NIL = new TreeNode(0);              // placeholder for a missing child
    static TreeNode randTree(Random r, int n, int lo, int hi) {  // random shape, random values
        if (n == 0) return null;
        TreeNode t = new TreeNode(lo + r.nextInt(hi - lo + 1));
        int left = r.nextInt(n);
        t.left = randTree(r, left, lo, hi);
        t.right = randTree(r, n - 1 - left, lo, hi);
        return t;
    }
    static TreeNode randBST(Random r, int n, int lo, int hi) {   // n distinct values in [lo, hi]
        List<Integer> vals = new ArrayList<>();
        for (int x = lo; x <= hi; x++) vals.add(x);
        Collections.shuffle(vals, r);
        TreeNode root = null;
        for (int i = 0; i < Math.min(n, vals.size()); i++) root = bstInsert(root, vals.get(i));
        return root;
    }
    static TreeNode bstInsert(TreeNode t, int v) {
        if (t == null) return new TreeNode(v);
        if (v < t.val) t.left = bstInsert(t.left, v); else t.right = bstInsert(t.right, v);
        return t;
    }
    static TreeNode copyTree(TreeNode t) { if (t == null) return null; TreeNode c = new TreeNode(t.val); c.left = copyTree(t.left); c.right = copyTree(t.right); return c; }
    static int size(TreeNode t) { return t == null ? 0 : 1 + size(t.left) + size(t.right); }

    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }
    static int brute(TreeNode t) {
        if (t == null) return 0;
        return Math.max(height(t.left) + height(t.right), Math.max(brute(t.left), brute(t.right)));
    }

    static int best;
    static int diameterOfBinaryTree(TreeNode root) { best = 0; arm(root); return best; }
    private static int arm(TreeNode t) {
        if (t == null) return 0;
        int L = arm(t.left), R = arm(t.right);
        best = Math.max(best, L + R);                            // path bending here (edges)
        return 1 + Math.max(L, R);                               // height in nodes
    }

    public static void main(String[] args) {
        check("example 1", 3, diameterOfBinaryTree(tree(1, 2, 3, 4, 5)));
        check("example 2", 1, diameterOfBinaryTree(tree(1, 2)));
        check("not through root", 4, diameterOfBinaryTree(tree(1, 2, null, 3, 4, 5, null, null, 6)));
        Random r = new Random(86);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(30), 0, 9); same("random", brute(x), diameterOfBinaryTree(x)); }
        summary();
    }

    // ─────────────────────────── tiny test helper ───────────────────────────
    static int passed = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        System.out.printf("   %s  %-44s -> %s%s%n", e.equals(a) ? "PASS" : "FAIL", label, a,
                e.equals(a) ? "" : "   (expected " + e + ")");
    }

    /** Silent check used by random tests: prints only when something is wrong. */
    static void same(String label, Object expected, Object actual) {
        String e = fmt(expected), a = fmt(actual);
        total++; if (e.equals(a)) passed++;
        else System.out.printf("   FAIL  %s -> %s   (expected %s)%n", label, a, e);
    }

    static String fmt(Object o) {
        if (o instanceof int[] x) return Arrays.toString(x);
        if (o instanceof long[] x) return Arrays.toString(x);
        if (o instanceof double[] x) return Arrays.toString(x);
        if (o instanceof boolean[] x) return Arrays.toString(x);
        if (o instanceof char[] x) return new String(x);
        if (o instanceof Object[] x) return Arrays.deepToString(x);
        if (o instanceof Double d) return String.format("%.5f", d);
        if (o instanceof Collection<?> c) { StringJoiner j = new StringJoiner(", ", "[", "]"); for (Object x : c) j.add(fmt(x)); return j.toString(); }
        return String.valueOf(o);
    }

    static int[] randArray(Random r, int n, int lo, int hi) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = lo + r.nextInt(hi - lo + 1);
        return a;
    }

    static String randString(Random r, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(alphabet.charAt(r.nextInt(alphabet.length())));
        return sb.toString();
    }

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
