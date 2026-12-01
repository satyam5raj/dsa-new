/*
 * ============================================================================
 *  MEDIUM 02 : LOWEST COMMON ANCESTOR OF DEEPEST LEAVES       LeetCode #1123
 *  https://leetcode.com/problems/lowest-common-ancestor-of-deepest-leaves/
 *  Stage 5 · Pattern 48 · Lowest Common Ancestor     (same as LC 865)
 *  Run:  java M02_LcaDeepestLeaves.java
 *  Height-based write-up: 05-Trees-and-BST/45-Tree-Height-and-Depth/Medium/M02_SubtreeWithAllDeepest.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the LCA of all the deepest leaves.
 *      [3,5,1,6,2,0,8,null,null,7,4] -> node 2      [1] -> 1      [0,1,3,null,2] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    LCA view: find the set S of deepest leaves, then generalise LC 236: a node is the
 *    answer if it's the lowest node whose subtree contains all of S. Postorder "count
 *    how many of S are below me"; the first (lowest) node where the count == |S| wins.
 *
 *    Height view (one pass): return (height, lca); equal child heights -> this node.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. BFS to the last level (= deepest leaves), then LCA of a set via subtree counts.
 *    2. (height, node) postorder in one pass.
 *
 *  APPROACH 1 · DEEPEST SET + COUNT-BASED LCA            Time O(n)  Space O(n)  (two passes)
 *  APPROACH 2 · (height, node) POSTORDER (best)          Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "The last BFS level is the deepest leaves. Postorder counts how many of them are in
 *            each subtree; the first node reaching the full count is their LCA."
 *    Pair:  "Each call returns its height and the LCA of its own deepest nodes; equal heights
 *            mean both sides hold deepest nodes, so the current node is the LCA."
 *
 *  EDGE CASES   one deepest leaf -> itself; a full tree -> the root.
 * ============================================================================
 */

import java.util.*;

public class M02_LcaDeepestLeaves {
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

    static TreeNode answer;
    static TreeNode viaSet(TreeNode root) {
        Set<TreeNode> deepest = new HashSet<>();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            deepest.clear();
            for (int s = q.size(); s > 0; s--) { TreeNode n = q.poll(); deepest.add(n); if (n.left != null) q.add(n.left); if (n.right != null) q.add(n.right); }
        }
        answer = null;
        count(root, deepest);
        return answer;
    }
    private static int count(TreeNode t, Set<TreeNode> s) {
        if (t == null) return 0;
        int c = count(t.left, s) + count(t.right, s) + (s.contains(t) ? 1 : 0);
        if (c == s.size() && answer == null) answer = t;           // lowest node holding all of them
        return c;
    }

    record Pair(int h, TreeNode node) {}
    static TreeNode lcaDeepestLeaves(TreeNode root) { return go(root).node; }
    private static Pair go(TreeNode t) {
        if (t == null) return new Pair(0, null);
        Pair L = go(t.left), R = go(t.right);
        if (L.h == R.h) return new Pair(L.h + 1, t);
        return L.h > R.h ? new Pair(L.h + 1, L.node) : new Pair(R.h + 1, R.node);
    }

    public static void main(String[] args) {
        check("example 1", List.of(2, 7, 4), level(lcaDeepestLeaves(tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4))));
        check("example 2", List.of(1), level(lcaDeepestLeaves(tree(1))));
        check("example 3", List.of(2), level(lcaDeepestLeaves(tree(0, 1, 3, null, 2))));
        Random r = new Random(102);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(30), 0, 9); same("same node", viaSet(x), lcaDeepestLeaves(x)); }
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
