/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST UNIVALUE PATH                          LeetCode #687
 *  https://leetcode.com/problems/longest-univalue-path/
 *  Stage 5 · Pattern 46 · Diameter and Balanced Trees
 *  Run:  java M01_LongestUnivaluePath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest path (in EDGES) where every node has the same value. Any start/end.
 *      [5,4,5,1,1,null,5] -> 2       [1,4,5,4,4,null,5] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Diameter with a filter: an arm can only continue into a child that has the SAME
 *    value. arm(node) = longest downward equal-value path starting at node.
 *        L = (left child has node's value)  ? 1 + arm(left)  : 0
 *        R = (right child has node's value) ? 1 + arm(right) : 0
 *        best = max(best, L + R); return max(L, R)
 *    Important: still RECURSE into children whose values differ — they may hold their
 *    own long paths.
 *
 *          5              at the root: right child 5 matches -> R = 1 + arm(5) = 2
 *         / \             left child 4 differs -> L = 0 -> best 2
 *        4   5
 *       / \   \
 *      1   1   5
 *
 *  APPROACH 1 · FROM EVERY NODE, DFS OVER EQUAL NEIGHBOURS   Time O(n^2)  Space O(n)
 *  APPROACH 2 · ARM RECURSION (diameter pattern, best)       Time O(n)    Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Treat equal-valued neighbours as a graph; from every node find the longest simple
 *            path in its component."
 *    Arm:   "Like diameter, but an arm only extends into a child with the same value. Update the
 *            global with left + right arms; return the longer arm."
 *
 *  EDGE CASES   empty tree -> 0; all values equal (= diameter).
 * ============================================================================
 */

import java.util.*;

public class M01_LongestUnivaluePath {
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
        int best = 0;
        for (TreeNode s : adj.keySet()) best = Math.max(best, far(s, null, adj));
        return best;
    }
    static void build(TreeNode t, TreeNode p, Map<TreeNode, List<TreeNode>> adj) {
        if (t == null) return;
        adj.computeIfAbsent(t, k -> new ArrayList<>());
        if (p != null && p.val == t.val) { adj.get(t).add(p); adj.get(p).add(t); }
        build(t.left, t, adj); build(t.right, t, adj);
    }
    private static int far(TreeNode u, TreeNode from, Map<TreeNode, List<TreeNode>> adj) {
        int best = 0;
        for (TreeNode v : adj.get(u)) if (v != from) best = Math.max(best, 1 + far(v, u, adj));
        return best;
    }

    static int best;
    static int longestUnivaluePath(TreeNode root) { best = 0; arm(root); return best; }
    private static int arm(TreeNode t) {
        if (t == null) return 0;
        int l = arm(t.left), r = arm(t.right);                    // always recurse
        int L = (t.left != null && t.left.val == t.val) ? l + 1 : 0;
        int R = (t.right != null && t.right.val == t.val) ? r + 1 : 0;
        best = Math.max(best, L + R);
        return Math.max(L, R);
    }

    public static void main(String[] args) {
        check("example 1", 2, longestUnivaluePath(tree(5, 4, 5, 1, 1, null, 5)));
        check("example 2", 2, longestUnivaluePath(tree(1, 4, 5, 4, 4, null, 5)));
        check("empty", 0, longestUnivaluePath(null));
        Random r = new Random(88);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(25), 0, 1); same("random", brute(x), longestUnivaluePath(x)); }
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
