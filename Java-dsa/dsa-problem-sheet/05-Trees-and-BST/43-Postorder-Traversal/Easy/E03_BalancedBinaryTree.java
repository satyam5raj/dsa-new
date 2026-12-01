/*
 * ============================================================================
 *  EASY 03 : BALANCED BINARY TREE                             LeetCode #110
 *  https://leetcode.com/problems/balanced-binary-tree/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java E03_BalancedBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Height-balanced: at EVERY node the left and right subtree heights differ by at
 *    most 1.     [3,9,20,null,null,15,7] -> true      [1,2,2,3,3,null,null,4,4] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Top-down brute: at each node compute height(left) and height(right) from scratch,
 *    then recurse into children -> heights recomputed by every ancestor -> O(n^2) on
 *    a skewed tree (O(n log n) if balanced).
 *
 *    Bottom-up: one postorder call returns the height, or -1 meaning "unbalanced
 *    somewhere below" (which then propagates straight up — early exit).
 *
 *          1          h(4)=1, h(3)=2, h(2)=3 on the left; right 2 has h=1
 *         / \         at 1: |3 - 1| = 2 > 1 -> return -1
 *        2   2
 *       / \
 *      3   3
 *     / \
 *    4   4
 *
 *  APPROACH 1 · TOP-DOWN, height() AT EVERY NODE        Time O(n^2) worst  Space O(h)
 *  APPROACH 2 · BOTTOM-UP HEIGHT OR -1 (best)           Time O(n)          Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each subtree's height is computed once and reused by its parent.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Top-down:  "Check the height difference at the root, then check both children recursively."
 *    Bottom-up: "Postorder returns the subtree's height, or −1 if it's already unbalanced. A node
 *                returns −1 if either child did or the heights differ by more than 1."
 *
 *  EDGE CASES   empty tree -> true; a chain of 3 nodes -> false.
 * ============================================================================
 */

import java.util.*;

public class E03_BalancedBinaryTree {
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
    static boolean topDown(TreeNode t) {
        if (t == null) return true;
        return Math.abs(height(t.left) - height(t.right)) <= 1 && topDown(t.left) && topDown(t.right);
    }

    static boolean isBalanced(TreeNode root) { return check(root) != -1; }
    private static int check(TreeNode t) {
        if (t == null) return 0;
        int L = check(t.left);
        if (L == -1) return -1;                                  // early exit
        int R = check(t.right);
        if (R == -1 || Math.abs(L - R) > 1) return -1;
        return 1 + Math.max(L, R);
    }

    public static void main(String[] args) {
        check("example 1", true, isBalanced(tree(3, 9, 20, null, null, 15, 7)));
        check("example 2", false, isBalanced(tree(1, 2, 2, 3, 3, null, null, 4, 4)));
        check("empty", true, isBalanced(null));
        Random r = new Random(65);
        for (int t = 0; t < 400; t++) { TreeNode x = randTree(r, r.nextInt(15), 0, 9); same("random", topDown(x), isBalanced(x)); }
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
