/*
 * ============================================================================
 *  MIXED 02 : FLIP EQUIVALENT BINARY TREES                    LeetCode #951
 *  https://leetcode.com/problems/flip-equivalent-binary-trees/
 *  Stage 5 · Mixed Test   ->  PATTERN: Binary tree recursion (two trees in lockstep)
 *  Run:  java X02_FlipEquivalent.java
 * ============================================================================
 *
 *  PROBLEM
 *    A flip swaps a node's two children. Can some sequence of flips turn tree 1 into
 *    tree 2? Values are unique within each tree.
 *      [1,2,3,4,5,6,null,null,null,7,8] vs [1,3,2,null,6,4,5,null,null,null,null,8,7] -> true
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Same Tree, except children may be swapped" -> lockstep recursion with two options.
 *
 *  HOW TO THINK ABOUT IT
 *    flipEquiv(a, b):
 *      both null -> true; one null or values differ -> false
 *      (no flip)  flipEquiv(a.left, b.left)  && flipEquiv(a.right, b.right)
 *      (flip)     flipEquiv(a.left, b.right) && flipEquiv(a.right, b.left)
 *    Trying both is fine, but values are unique, so the matching child is determined by
 *    value — at most ONE option needs to be explored (canonical form idea).
 *
 *    Canonical form: at every node put the child with the smaller value (null first) on
 *    the left; two trees are flip-equivalent iff their canonical forms are identical.
 *
 *  APPROACH 1 · TRY BOTH OPTIONS RECURSIVELY             Time O(n) here (unique values: one branch fails fast)
 *  APPROACH 2 · CANONICAL FORM + SAME TREE (best)        Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Both:  "Roots must match; then either the children match directly or crosswise."
 *    Canon: "Normalise both trees by ordering children by value, then compare them like Same Tree."
 *
 *  EDGE CASES   both empty -> true; different sizes.
 * ============================================================================
 */

import java.util.*;

public class X02_FlipEquivalent {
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

    static boolean flipEquiv(TreeNode a, TreeNode b) {
        if (a == null || b == null) return a == b;
        if (a.val != b.val) return false;
        return (flipEquiv(a.left, b.left) && flipEquiv(a.right, b.right))
            || (flipEquiv(a.left, b.right) && flipEquiv(a.right, b.left));
    }

    static String canon(TreeNode t) {
        if (t == null) return "#";
        String l = canon(t.left), r = canon(t.right);
        int lv = t.left == null ? -1 : t.left.val, rv = t.right == null ? -1 : t.right.val;
        return lv <= rv ? "(" + t.val + "," + l + "," + r + ")" : "(" + t.val + "," + r + "," + l + ")";
    }
    static boolean viaCanon(TreeNode a, TreeNode b) { return canon(a).equals(canon(b)); }

    static void randomFlips(TreeNode t, Random r) { if (t == null) return; if (r.nextBoolean()) { TreeNode x = t.left; t.left = t.right; t.right = x; } randomFlips(t.left, r); randomFlips(t.right, r); }

    public static void main(String[] args) {
        check("example 1", true, flipEquiv(tree(1, 2, 3, 4, 5, 6, null, null, null, 7, 8), tree(1, 3, 2, null, 6, 4, 5, null, null, null, null, 8, 7)));
        check("example 2", true, flipEquiv(null, null));
        check("example 3", false, flipEquiv(null, tree(1)));
        Random r = new Random(131);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20);
            TreeNode a = randBST(r, n, 0, 99), b = copyTree(a);
            randomFlips(b, r);
            if (r.nextInt(3) == 0) { List<TreeNode> all = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(b)); while (!st.isEmpty()) { TreeNode c = st.pop(); all.add(c); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); } all.get(r.nextInt(all.size())).val += 100; }
            same("random", viaCanon(a, b), flipEquiv(a, b));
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
