/*
 * ============================================================================
 *  MIXED 09 : MAXIMUM DIFFERENCE BETWEEN NODE AND ANCESTOR    LeetCode #1026
 *  https://leetcode.com/problems/maximum-difference-between-node-and-ancestor/
 *  Stage 5 · Mixed Test   ->  PATTERN: Top-down DFS carrying min/max of the path
 *  Run:  java X09_MaxAncestorDiff.java
 * ============================================================================
 *
 *  PROBLEM
 *    Max |a.val - b.val| where a is an ancestor of b.
 *      [8,3,10,1,6,null,14,null,null,4,7,13] -> 7   (|8 - 1|)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    For a fixed node b, the best ancestor is either the path's MIN or MAX — so only two
 *    numbers about the path matter. Carry them down (like Count Good Nodes).
 *
 *  HOW TO THINK ABOUT IT
 *    dfs(node, lo, hi): lo/hi include node; at a leaf (or null) the answer for this path
 *    is hi - lo. The max over all root-to-leaf paths is the answer.
 *        path 8 -> 3 -> 1: lo 1, hi 8 -> 7
 *
 *  APPROACH 1 · FOR EACH NODE, COMPARE WITH EVERY ANCESTOR (path list)  Time O(n · h)
 *  APPROACH 2 · CARRY PATH MIN AND MAX (pattern, best)                  Time O(n)  Space O(h)
 *  APPROACH 3 · BOTTOM-UP: RETURN SUBTREE MIN/MAX                       Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Path:  "Keep the root path in a list and compare each node with all of its ancestors."
 *    Down:  "Pass the min and max seen on the path; at the end of a path, max − min is a candidate."
 *    Up:    "Each subtree returns its min and max; a node compares itself with both."
 *
 *  EDGE CASES   two nodes; equal values -> 0.
 * ============================================================================
 */

import java.util.*;

public class X09_MaxAncestorDiff {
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

    static int brute(TreeNode root) { return path(root, new ArrayList<>()); }
    private static int path(TreeNode t, List<Integer> anc) {
        if (t == null) return 0;
        int best = 0;
        for (int a : anc) best = Math.max(best, Math.abs(a - t.val));
        anc.add(t.val);
        best = Math.max(best, Math.max(path(t.left, anc), path(t.right, anc)));
        anc.remove(anc.size() - 1);
        return best;
    }

    static int maxAncestorDiff(TreeNode root) { return down(root, root.val, root.val); }
    private static int down(TreeNode t, int lo, int hi) {
        if (t == null) return hi - lo;
        lo = Math.min(lo, t.val); hi = Math.max(hi, t.val);
        return Math.max(down(t.left, lo, hi), down(t.right, lo, hi));
    }

    static int bestUp;
    static int bottomUp(TreeNode root) { bestUp = 0; up(root); return bestUp; }
    private static int[] up(TreeNode t) {                           // {min, max} of the subtree
        int lo = t.val, hi = t.val;
        for (TreeNode c : new TreeNode[]{t.left, t.right}) {
            if (c == null) continue;
            int[] m = up(c);
            bestUp = Math.max(bestUp, Math.max(Math.abs(t.val - m[0]), Math.abs(t.val - m[1])));
            lo = Math.min(lo, m[0]); hi = Math.max(hi, m[1]);
        }
        return new int[]{lo, hi};
    }

    public static void main(String[] args) {
        check("example 1", 7, maxAncestorDiff(tree(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13)));
        check("example 2", 3, maxAncestorDiff(tree(1, null, 2, null, 0, 3)));
        Random r = new Random(138);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 2 + r.nextInt(30), 0, 100);
            int want = brute(x);
            same("down", want, maxAncestorDiff(x));
            same("up", want, bottomUp(x));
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
