/*
 * ============================================================================
 *  EASY 04 : SYMMETRIC TREE                                   LeetCode #101
 *  https://leetcode.com/problems/symmetric-tree/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java E04_SymmetricTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is the tree a mirror of itself around its centre?
 *         1
 *       /   \           [1,2,2,3,4,4,3] -> true
 *      2     2          [1,2,2,null,3,null,3] -> false
 *     / \   / \
 *    3   4 4   3
 *
 *  HOW TO THINK ABOUT IT
 *    Compare the left subtree with the MIRROR of the right subtree, in lockstep:
 *      mirror(a, b): both null -> true; one null or a.val != b.val -> false;
 *                    else mirror(a.left, b.right) && mirror(a.right, b.left)
 *    (Same Tree, but crossing over: outer with outer, inner with inner.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Invert a copy of the tree and check Same Tree with the original.
 *    2. Mirror recursion on (left, right).
 *    3. Iterative: queue of pairs.
 *
 *  APPROACH 1 · INVERT A COPY + SAME TREE                 Time O(n)  Space O(n)
 *  APPROACH 2 · MIRROR RECURSION (best)                   Time O(n)  Space O(h)
 *  APPROACH 3 · QUEUE OF PAIRS                            Time O(n)  Space O(width)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:   "A symmetric tree equals its own mirror image."
 *    Mirror: "Two subtrees mirror each other if their roots match, the outer pair mirrors and
 *             the inner pair mirrors."
 *    Queue:  "Push (left, right); pop pairs, compare, push (a.left, b.right) and (a.right, b.left)."
 *
 *  EDGE CASES   empty or single node -> true.
 * ============================================================================
 */

import java.util.*;

public class E04_SymmetricTree {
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

    static TreeNode mirrorCopy(TreeNode n) { return n == null ? null : new TreeNode(n.val, mirrorCopy(n.right), mirrorCopy(n.left)); }
    static boolean same(TreeNode a, TreeNode b) { if (a == null || b == null) return a == b; return a.val == b.val && same(a.left, b.left) && same(a.right, b.right); }
    static boolean isSymmetricCopy(TreeNode root) { return same(root, mirrorCopy(root)); }

    static boolean isSymmetric(TreeNode root) { return root == null || mirror(root.left, root.right); }
    private static boolean mirror(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        return a.val == b.val && mirror(a.left, b.right) && mirror(a.right, b.left);
    }

    static boolean isSymmetricQueue(TreeNode root) {
        if (root == null) return true;
        Deque<TreeNode[]> q = new ArrayDeque<>();
        q.add(new TreeNode[]{root.left, root.right});
        while (!q.isEmpty()) {
            TreeNode[] p = q.poll();
            TreeNode a = p[0], b = p[1];
            if (a == null && b == null) continue;
            if (a == null || b == null || a.val != b.val) return false;
            q.add(new TreeNode[]{a.left, b.right});
            q.add(new TreeNode[]{a.right, b.left});
        }
        return true;
    }

    // build a random symmetric tree half the time
    static TreeNode symmetric(Random r, int n) { TreeNode half = randTree(r, n, 0, 2); return new TreeNode(1, half, mirrorCopy(half)); }

    public static void main(String[] args) {
        check("example 1", true, isSymmetric(tree(1, 2, 2, 3, 4, 4, 3)));
        check("example 2", false, isSymmetric(tree(1, 2, 2, null, 3, null, 3)));
        Random r = new Random(43);
        for (int t = 0; t < 400; t++) {
            TreeNode root = r.nextBoolean() ? symmetric(r, r.nextInt(6)) : randTree(r, r.nextInt(8), 0, 1);
            if (r.nextInt(4) == 0 && root != null && root.left != null) root.left.val ^= 1;   // break it sometimes
            boolean want = isSymmetricCopy(root);
            same("mirror", want, isSymmetric(root));
            same("queue", want, isSymmetricQueue(root));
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
