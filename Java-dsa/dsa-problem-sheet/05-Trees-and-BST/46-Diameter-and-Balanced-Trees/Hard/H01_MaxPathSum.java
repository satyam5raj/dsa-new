/*
 * ============================================================================
 *  HARD 01 : BINARY TREE MAXIMUM PATH SUM  (revisited)        LeetCode #124
 *  https://leetcode.com/problems/binary-tree-maximum-path-sum/
 *  Stage 5 · Pattern 46 · Diameter and Balanced Trees
 *  Run:  java H01_MaxPathSum.java
 *  Full write-up (brute force over all paths, gain recursion):
 *    05-Trees-and-BST/43-Postorder-Traversal/Hard/H01_MaxPathSum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    It's diameter with WEIGHTS: arms are sums instead of lengths, and a negative arm is
 *    worse than no arm at all, so each arm is clamped at 0:
 *        L = max(0, gain(left)), R = max(0, gain(right))
 *        best = max(best, val + L + R); return val + max(L, R)
 *    Shown here ITERATIVELY (postorder with one stack + a gain map) so deep trees don't
 *    overflow the call stack.
 *
 *  APPROACH 1 · RECURSIVE GAIN                           Time O(n)  Space O(h)
 *  APPROACH 2 · ITERATIVE POSTORDER + GAIN MAP           Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "It's the diameter pattern with sums: return the best downward sum, ignore negative arms,
 *     and record val + both arms as a candidate at every node."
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

    static int bestR;
    static int recursive(TreeNode root) { bestR = Integer.MIN_VALUE; gain(root); return bestR; }
    private static int gain(TreeNode t) {
        if (t == null) return 0;
        int L = Math.max(0, gain(t.left)), R = Math.max(0, gain(t.right));
        bestR = Math.max(bestR, t.val + L + R);
        return t.val + Math.max(L, R);
    }

    static int maxPathSum(TreeNode root) {
        Map<TreeNode, Integer> g = new HashMap<>();
        int best = Integer.MIN_VALUE;
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root, last = null;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            TreeNode top = st.peek();
            if (top.right != null && top.right != last) { cur = top.right; continue; }
            st.pop(); last = top;
            int L = Math.max(0, g.getOrDefault(top.left, 0)), R = Math.max(0, g.getOrDefault(top.right, 0));
            best = Math.max(best, top.val + L + R);
            g.put(top, top.val + Math.max(L, R));
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 6, maxPathSum(tree(1, 2, 3)));
        check("example 2", 42, maxPathSum(tree(-10, 9, 20, null, null, 15, 7)));
        TreeNode chain = null;
        for (int i = 0; i < 20000; i++) chain = new TreeNode(1, chain, null);
        check("deep chain", 20000, maxPathSum(chain));
        Random r = new Random(90);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(30), -10, 10); same("random", recursive(x), maxPathSum(x)); }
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
