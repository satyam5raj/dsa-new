/*
 * ============================================================================
 *  MIXED 03 : MAXIMUM PRODUCT OF SPLITTED BINARY TREE         LeetCode #1339
 *  https://leetcode.com/problems/maximum-product-of-splitted-binary-tree/
 *  Stage 5 · Mixed Test   ->  PATTERN: Postorder subtree sums
 *  Run:  java X03_MaxProductSplitTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove one edge -> two trees. Maximise (sum of one) × (sum of the other); return it
 *    modulo 1e9+7 (maximise BEFORE taking the modulo). Values ≥ 1, up to 5·10^4 nodes.
 *      [1,2,3,4,5,6] -> 110 (11 × 10)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Cutting the edge above node v leaves sum(subtree v) and total - sum(subtree v). We
 *    need EVERY subtree sum -> one postorder pass.
 *
 *  HOW TO THINK ABOUT IT
 *    Pass 1: total = sum of all values (postorder returns subtree sums; record them).
 *    Then: best = max over subtrees s of s · (total - s) — use long; the product can reach
 *    ~ (2.5·10^8)^2 / 4.
 *
 *          1             subtree sums: 4, 5, 2->11, 6, 3->9, root 21
 *         / \            cut above 2: 11 × 10 = 110 ✓ best
 *        2   3
 *       / \  /
 *      4  5 6
 *
 *  APPROACH 1 · FOR EACH EDGE, RECOMPUTE THE SUBTREE SUM  Time O(n^2)  Space O(h)
 *  APPROACH 2 · ONE POSTORDER, STORE ALL SUBTREE SUMS     Time O(n)    Space O(n)
 *  APPROACH 3 · TWO POSTORDER PASSES, NO LIST (best)      Time O(n)    Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each non-root node compute its subtree sum from scratch."
 *    List:  "Postorder returns each subtree's sum; collect them; the last one is the total; then
 *            maximise s · (total − s)."
 *    Two:   "First pass computes the total; second pass recomputes subtree sums and evaluates the
 *            product on the fly."
 *
 *  EDGE CASES   two nodes; overflow (use long, mod only at the end).
 * ============================================================================
 */

import java.util.*;

public class X03_MaxProductSplitTree {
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

    static final long MOD = 1_000_000_007L;

    static long sum(TreeNode t) { return t == null ? 0 : t.val + sum(t.left) + sum(t.right); }
    static long brute(TreeNode root) {
        long total = sum(root), best = 0;
        Deque<TreeNode> st = new ArrayDeque<>();
        if (root.left != null) st.push(root.left);
        if (root.right != null) st.push(root.right);
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            long s = sum(n);
            best = Math.max(best, s * (total - s));
            if (n.left != null) st.push(n.left);
            if (n.right != null) st.push(n.right);
        }
        return best % MOD;
    }

    static long viaList(TreeNode root) {
        List<Long> sums = new ArrayList<>();
        collect(root, sums);
        long total = sums.get(sums.size() - 1), best = 0;
        for (long s : sums) best = Math.max(best, s * (total - s));
        return best % MOD;
    }
    private static long collect(TreeNode t, List<Long> sums) {
        if (t == null) return 0;
        long s = t.val + collect(t.left, sums) + collect(t.right, sums);
        sums.add(s);
        return s;
    }

    static long treeSum, bestProduct;
    static int maxProduct(TreeNode root) {
        treeSum = sum(root); bestProduct = 0;
        second(root);
        return (int) (bestProduct % MOD);
    }
    private static long second(TreeNode t) {
        if (t == null) return 0;
        long s = t.val + second(t.left) + second(t.right);
        bestProduct = Math.max(bestProduct, s * (treeSum - s));
        return s;
    }

    public static void main(String[] args) {
        check("example 1", 110, maxProduct(tree(1, 2, 3, 4, 5, 6)));
        check("example 2", 90, maxProduct(tree(1, null, 2, 3, 4, null, null, 5, 6)));
        Random r = new Random(132);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 2 + r.nextInt(30), 1, 10000);
            long want = brute(x);
            same("list", want, viaList(x));
            same("two passes", want, (long) maxProduct(x));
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
