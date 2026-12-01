/*
 * ============================================================================
 *  EASY 02 : CONSTRUCT STRING FROM BINARY TREE                LeetCode #606
 *  https://leetcode.com/problems/construct-string-from-binary-tree/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java E02_Tree2Str.java
 * ============================================================================
 *
 *  PROBLEM
 *    Preorder string with parentheses around children, omitting empty "()" pairs EXCEPT
 *    when a node has a right child but no left child (then "()" keeps the meaning).
 *      [1,2,3,4] -> "1(2(4))(3)"       [1,2,3,null,4] -> "1(2()(4))(3)"
 *
 *  HOW TO THINK ABOUT IT
 *    Rules per node:
 *      leaf                    -> "val"
 *      left only               -> "val(left)"
 *      right only              -> "val()(right)"     <- the empty pair is REQUIRED
 *      both                    -> "val(left)(right)"
 *
 *  APPROACH 1 · STRING CONCATENATION RECURSION           Time O(n · h) copying  Space O(n · h)
 *  APPROACH 2 · ONE StringBuilder, PREORDER (best)       Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Concat:  "Return val + "(" + left + ")" ... following the rules; each level copies strings."
 *    Builder: "Append into one builder during preorder: value, then '(' left ')' if there is a left
 *              child OR a right child, then '(' right ')' only if there is a right child."
 *
 *  EDGE CASES   negative values; right-only chains.
 * ============================================================================
 */

import java.util.*;

public class E02_Tree2Str {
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

    static String concat(TreeNode t) {
        if (t == null) return "";
        if (t.left == null && t.right == null) return "" + t.val;
        if (t.right == null) return t.val + "(" + concat(t.left) + ")";
        return t.val + "(" + concat(t.left) + ")(" + concat(t.right) + ")";
    }

    static String tree2str(TreeNode root) { StringBuilder sb = new StringBuilder(); write(root, sb); return sb.toString(); }
    private static void write(TreeNode t, StringBuilder sb) {
        if (t == null) return;
        sb.append(t.val);
        if (t.left == null && t.right == null) return;
        sb.append('('); write(t.left, sb); sb.append(')');      // always when the node has any child
        if (t.right != null) { sb.append('('); write(t.right, sb); sb.append(')'); }
    }

    public static void main(String[] args) {
        check("example 1", "1(2(4))(3)", tree2str(tree(1, 2, 3, 4)));
        check("example 2", "1(2()(4))(3)", tree2str(tree(1, 2, 3, null, 4)));
        Random r = new Random(107);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(25), -9, 9); same("random", concat(x), tree2str(x)); }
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
