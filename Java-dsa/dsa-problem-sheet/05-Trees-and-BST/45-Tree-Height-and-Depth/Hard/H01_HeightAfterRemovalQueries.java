/*
 * ============================================================================
 *  HARD 01 : HEIGHT OF BINARY TREE AFTER SUBTREE REMOVAL QUERIES   LeetCode #2458
 *  https://leetcode.com/problems/height-of-binary-tree-after-subtree-removal-queries/
 *  Stage 5 · Pattern 45 · Tree Height and Depth
 *  Run:  java H01_HeightAfterRemovalQueries.java
 * ============================================================================
 *
 *  PROBLEM
 *    n nodes with values 1..n. For each query q (independent), remove the subtree rooted
 *    at the node with value q (q isn't the root) and report the tree's height (in EDGES).
 *    n, queries up to 10^5.
 *      root [1,3,4,2,null,6,5,null,null,null,null,null,7], queries [4] -> [2]
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: for each query, recompute the height skipping that subtree -> O(n · q).
 *
 *    After removing node v, the remaining tree's height is the best root-to-node path
 *    that AVOIDS v's subtree. Compute for every node, top-down:
 *        up(v) = the best height achievable OUTSIDE v's subtree
 *    with depth(node) and height(node) (bottom-up, in edges):
 *        for a node p with children L and R:
 *          up(L) = max(up(p), depth(p) + 1 + height(R))     (if R exists, else up(p) vs depth(p))
 *          up(R) = max(up(p), depth(p) + 1 + height(L))
 *        and at minimum depth(p) itself (the path can stop at p).
 *    Then answer(q) = up(q). O(n) precompute, O(1) per query.
 *
 *          1 (d0)          remove 4: the rest is 1, 3, 2 -> longest path 1-3-2 = 2 edges
 *         /    \           up(4) = max(up(1)=0, depth(1) + 1 + height(3)) = 0 + 1 + 1 = 2 ✓
 *        3      4
 *       /      / \
 *      2      6   5
 *                  \
 *                   7
 *
 *    Alternative (also O(n)): an Euler tour puts each subtree in a contiguous range of
 *    the order; the answer is the max depth outside [tin, tout] = max(prefixMax, suffixMax).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recompute per query.
 *    2. Precompute depth, height, and "best outside" top-down.
 *    3. (Mention) Euler tour + prefix/suffix max of depths.
 *
 *  APPROACH 1 · RECOMPUTE HEIGHT PER QUERY               Time O(n · q)
 *  APPROACH 2 · DEPTH + HEIGHT + BEST-OUTSIDE (best)     Time O(n + q)  Space O(n)
 *  APPROACH 3 · EULER TOUR + PREFIX/SUFFIX MAX           Time O(n + q)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every query's answer is a value that can be pushed down from the parent in O(1), so all
 *    n possible answers are precomputed in one traversal.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each query, DFS the tree ignoring that subtree and take the max depth."
 *    Up:    "Postorder for heights, then top-down: removing a child leaves the parent's own best
 *            outside value, or a path that goes through the parent into the sibling:
 *            depth(parent) + 1 + height(sibling). That's the answer for that child."
 *    Euler: "Record each node's depth in DFS order; a subtree is a contiguous block; take the max
 *            depth to the left and right of the block."
 *
 *  EDGE CASES   removing a node with no sibling (answer = depth of its parent or other branches).
 * ============================================================================
 */

import java.util.*;

public class H01_HeightAfterRemovalQueries {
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

    static int[] brute(TreeNode root, int[] queries) {
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) res[i] = deepest(root, queries[i], 0);
        return res;
    }
    private static int deepest(TreeNode t, int removed, int d) {
        if (t == null || t.val == removed) return -1;
        return Math.max(d, Math.max(deepest(t.left, removed, d + 1), deepest(t.right, removed, d + 1)));
    }

    static int[] treeQueries(TreeNode root, int[] queries) {
        int n = size(root);
        int[] height = new int[n + 2], up = new int[n + 2];
        heights(root, height);
        push(root, 0, 0, height, up);
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) res[i] = up[queries[i]];
        return res;
    }
    private static int heights(TreeNode t, int[] h) {               // height in edges; null -> -1
        if (t == null) return -1;
        h[t.val] = 1 + Math.max(heights(t.left, h), heights(t.right, h));
        return h[t.val];
    }
    private static void push(TreeNode p, int depth, int bestOutside, int[] h, int[] up) {
        if (p == null) return;
        int hl = p.left == null ? -1 : h[p.left.val], hr = p.right == null ? -1 : h[p.right.val];
        int base = Math.max(bestOutside, depth);                     // path may end at p
        if (p.left != null) { up[p.left.val] = Math.max(base, depth + 1 + hr); push(p.left, depth + 1, up[p.left.val], h, up); }
        if (p.right != null) { up[p.right.val] = Math.max(base, depth + 1 + hl); push(p.right, depth + 1, up[p.right.val], h, up); }
    }

    static int[] eulerTour(TreeNode root, int[] queries) {
        int n = size(root);
        int[] tin = new int[n + 2], tout = new int[n + 2], depthAt = new int[n];
        int[] timer = {0};
        euler(root, 0, tin, tout, depthAt, timer);
        int[] pre = new int[n + 1], suf = new int[n + 2];
        pre[0] = 0;
        for (int i = 0; i < n; i++) pre[i + 1] = Math.max(pre[i], depthAt[i]);
        for (int i = n - 1; i >= 0; i--) suf[i] = Math.max(suf[i + 1], depthAt[i]);
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) res[i] = Math.max(pre[tin[queries[i]]], suf[tout[queries[i]] + 1]);
        return res;
    }
    private static void euler(TreeNode t, int d, int[] tin, int[] tout, int[] depthAt, int[] timer) {
        if (t == null) return;
        tin[t.val] = timer[0];
        depthAt[timer[0]++] = d;
        euler(t.left, d + 1, tin, tout, depthAt, timer);
        euler(t.right, d + 1, tin, tout, depthAt, timer);
        tout[t.val] = timer[0] - 1;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2}, treeQueries(tree(1, 3, 4, 2, null, 6, 5, null, null, null, null, null, 7), new int[]{4}));
        check("example 2", new int[]{3, 2, 3, 2}, treeQueries(tree(5, 8, 9, 2, 1, 3, 7, 4, 6), new int[]{3, 2, 4, 8}));
        Random r = new Random(85);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(30);
            TreeNode x = randTree(r, n, 0, 0);
            List<Integer> vals = new ArrayList<>(); for (int i = 1; i <= n; i++) vals.add(i);
            Collections.shuffle(vals, r);
            Deque<TreeNode> st = new ArrayDeque<>(List.of(x)); int k = 0;
            while (!st.isEmpty()) { TreeNode c = st.pop(); c.val = vals.get(k++); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            int[] q = new int[5];
            for (int i = 0; i < q.length; i++) { do q[i] = 1 + r.nextInt(n); while (q[i] == x.val); }
            int[] want = brute(x, q);
            same("up", want, treeQueries(x, q));
            same("euler", want, eulerTour(x, q));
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
