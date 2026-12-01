/*
 * ============================================================================
 *  MEDIUM 01 : VALIDATE BINARY SEARCH TREE                    LeetCode #98
 *  https://leetcode.com/problems/validate-binary-search-tree/
 *  Stage 5 · Pattern 42 · Inorder Traversal
 *  Run:  java M01_ValidateBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is it a valid BST: every node's LEFT SUBTREE is strictly smaller and its RIGHT
 *    SUBTREE strictly larger (not just the direct children)?
 *      [2,1,3] -> true        [5,1,4,null,null,3,6] -> false (4 < 5 in the right subtree)
 *
 *  HOW TO THINK ABOUT IT
 *    The classic trap: checking only node.left.val < node.val < node.right.val.
 *            5
 *           / \          4 > 3? fine locally, but 3 sits in 5's RIGHT subtree -> invalid
 *          1   4
 *             / \
 *            3   6
 *
 *    Fix 1 (bounds): pass the allowed open interval (low, high) down:
 *        left child gets (low, node.val), right child gets (node.val, high).
 *    Fix 2 (inorder): a BST's inorder is STRICTLY increasing. Compare with prev.
 *    Use long / null bounds: values can be Integer.MIN_VALUE / MAX_VALUE.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    Mention the trap first. Then:
 *    1. Brute: for every node compute the max of the left subtree and min of the right
 *       subtree -> O(n^2) on skewed trees.
 *    2. Bounds recursion O(n).
 *    3. Inorder with prev (iterative, can stop at the first violation).
 *
 *  APPROACH 1 · SUBTREE MIN/MAX AT EVERY NODE           Time O(n^2)  Space O(h)
 *  APPROACH 2 · (low, high) BOUNDS                      Time O(n)    Space O(h)
 *  APPROACH 3 · INORDER, STRICTLY INCREASING (best)     Time O(n)    Space O(h), early exit
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "At each node, the largest value on the left must be smaller and the smallest on the
 *             right must be larger; computing those per node is quadratic."
 *    Bounds: "Each node must lie in an interval inherited from its ancestors; going left tightens
 *             the upper bound, going right the lower bound."
 *    Inorder:"In-order must be strictly increasing, so I compare each value with the previous one."
 *
 *  EDGE CASES   duplicates -> invalid; Integer.MIN_VALUE / MAX_VALUE as node values; empty tree.
 * ============================================================================
 */

import java.util.*;

public class M01_ValidateBST {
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

    static boolean brute(TreeNode t) {
        if (t == null) return true;
        if (t.left != null && max(t.left) >= t.val) return false;
        if (t.right != null && min(t.right) <= t.val) return false;
        return brute(t.left) && brute(t.right);
    }
    static int max(TreeNode t) { int m = t.val; if (t.left != null) m = Math.max(m, max(t.left)); if (t.right != null) m = Math.max(m, max(t.right)); return m; }
    static int min(TreeNode t) { int m = t.val; if (t.left != null) m = Math.min(m, min(t.left)); if (t.right != null) m = Math.min(m, min(t.right)); return m; }

    static boolean bounds(TreeNode root) { return within(root, Long.MIN_VALUE, Long.MAX_VALUE); }
    private static boolean within(TreeNode t, long low, long high) {
        if (t == null) return true;
        if (t.val <= low || t.val >= high) return false;
        return within(t.left, low, t.val) && within(t.right, t.val, high);
    }

    static boolean isValidBST(TreeNode root) {
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        long prev = Long.MIN_VALUE;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (cur.val <= prev) return false;                  // not strictly increasing
            prev = cur.val;
            cur = cur.right;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, isValidBST(tree(2, 1, 3)));
        check("example 2", false, isValidBST(tree(5, 1, 4, null, null, 3, 6)));
        check("deep violation", false, isValidBST(tree(5, 4, 6, null, null, 3, 7)));
        check("duplicate", false, isValidBST(tree(2, 2, 2)));
        check("MIN_VALUE", true, isValidBST(tree(Integer.MIN_VALUE)));
        check("MIN/MAX", true, isValidBST(tree(Integer.MIN_VALUE, null, Integer.MAX_VALUE)));
        Random r = new Random(59);
        for (int t = 0; t < 400; t++) {
            TreeNode x = r.nextBoolean() ? randBST(r, 1 + r.nextInt(15), 0, 30) : randTree(r, 1 + r.nextInt(8), 0, 10);
            if (r.nextInt(3) == 0 && x.left != null) x.left.val += r.nextInt(5) - 2;   // perturb
            boolean want = brute(x);
            same("bounds", want, bounds(x));
            same("inorder", want, isValidBST(x));
        }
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
