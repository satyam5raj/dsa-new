/*
 * ============================================================================
 *  HARD 01 : BINARY TREE MAXIMUM PATH SUM                     LeetCode #124
 *  https://leetcode.com/problems/binary-tree-maximum-path-sum/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java H01_MaxPathSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    A path is any sequence of connected nodes (each at most once, at least one node,
 *    need not pass the root). Maximum sum of node values on a path. Values can be negative.
 *      [1,2,3] -> 6        [-10,9,20,null,null,15,7] -> 42 (15 + 20 + 7)
 *
 *  HOW TO THINK ABOUT IT
 *    Every path has one HIGHEST node where it bends: it comes up from the left, goes
 *    through the node, and down to the right (either side may be empty).
 *
 *    gain(node) = best sum of a path that starts at node and goes DOWN one side
 *               = node.val + max(0, gain(left), gain(right))
 *    At each node (postorder), the best path bending here is
 *               node.val + max(0, gain(left)) + max(0, gain(right))   -> update global
 *    but the parent can only use ONE side, so return gain(node).
 *
 *        -10            gain(15)=15, gain(7)=7, at 20: bend = 20+15+7 = 42 ✓ global
 *        /  \           gain(20) = 20 + 15 = 35 returned to -10
 *       9   20          at -10: bend = -10 + 9 + 35 = 34 < 42
 *          /  \
 *         15   7
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every pair of nodes (u, v) defines one path; sum it via the LCA, O(n^2)
 *       pairs -> O(n^3) naive, or DFS from every node summing paths O(n^2).
 *    2. Postorder with "gain down" + global best.
 *
 *  APPROACH 1 · DFS FROM EVERY NODE OVER ALL PATHS       Time O(n^2)  Space O(n)
 *  APPROACH 2 · POSTORDER GAIN + GLOBAL (best)           Time O(n)    Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each path is counted at its single highest node, using two numbers the children
 *    already computed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Treat the tree as a graph; from every node DFS to every other node, tracking the
 *            running sum, and take the maximum."
 *    Post:  "gain(n) is the best downward path starting at n; negative child gains are dropped
 *            (treated as 0). The best path that turns at n is val + left gain + right gain; I
 *            update a global with it and return val + max(child gain) to the parent."
 *
 *  EDGE CASES   all negative -> the largest single value; single node.
 * ============================================================================
 */

import java.util.*;

public class H01_MaxPathSum {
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

    static int brute(TreeNode root) {
        Map<TreeNode, List<TreeNode>> adj = new HashMap<>();
        build(root, null, adj);
        int best = Integer.MIN_VALUE;
        for (TreeNode s : adj.keySet()) best = Math.max(best, dfs(s, null, 0, adj));
        return best;
    }
    static void build(TreeNode t, TreeNode p, Map<TreeNode, List<TreeNode>> adj) {
        if (t == null) return;
        adj.computeIfAbsent(t, k -> new ArrayList<>());
        if (p != null) { adj.get(t).add(p); adj.get(p).add(t); }
        build(t.left, t, adj); build(t.right, t, adj);
    }
    private static int dfs(TreeNode u, TreeNode from, int sum, Map<TreeNode, List<TreeNode>> adj) {
        int cur = sum + u.val, best = cur;                        // path ending at u
        for (TreeNode v : adj.get(u)) if (v != from) best = Math.max(best, dfs(v, u, cur, adj));
        return best;
    }

    static int best;
    static int maxPathSum(TreeNode root) { best = Integer.MIN_VALUE; gain(root); return best; }
    private static int gain(TreeNode t) {
        if (t == null) return 0;
        int L = Math.max(0, gain(t.left)), R = Math.max(0, gain(t.right));
        best = Math.max(best, t.val + L + R);                     // path bending at t
        return t.val + Math.max(L, R);                            // one side only for the parent
    }

    public static void main(String[] args) {
        check("example 1", 6, maxPathSum(tree(1, 2, 3)));
        check("example 2", 42, maxPathSum(tree(-10, 9, 20, null, null, 15, 7)));
        check("all negative", -1, maxPathSum(tree(-3, -1, -2)));
        Random r = new Random(69);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(25), -10, 10); same("random", brute(x), maxPathSum(x)); }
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
