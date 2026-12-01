/*
 * ============================================================================
 *  MEDIUM 02 : LONGEST ZIGZAG PATH IN A BINARY TREE           LeetCode #1372
 *  https://leetcode.com/problems/longest-zigzag-path-in-a-binary-tree/
 *  Stage 5 · Pattern 46 · Diameter and Balanced Trees
 *  Run:  java M02_LongestZigZag.java
 * ============================================================================
 *
 *  PROBLEM
 *    A zigzag path goes DOWN, alternating left/right at every step. Its length is the
 *    number of edges. Return the longest one (any start node).
 *      [1,null,1,1,1,null,null,1,1,null,1,null,null,null,1] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    For each node return TWO arms:
 *        goL(node) = longest zigzag starting at node whose first move is LEFT
 *                  = 1 + goR(node.left)       (after going left, the next move is right)
 *        goR(node) = 1 + goL(node.right)
 *    null child -> that arm is 0. Update the global with both arms at every node.
 *
 *    Top-down variant: dfs(node, cameFromLeft, length) — moving the "other" way extends
 *    the length, moving the same way restarts at 1.
 *
 *  APPROACH 1 · WALK FROM EVERY NODE, BOTH START DIRECTIONS   Time O(n · h)  Space O(h)
 *  APPROACH 2 · POSTORDER RETURNING (goL, goR) (best)         Time O(n)      Space O(h)
 *  APPROACH 3 · TOP-DOWN WITH DIRECTION + LENGTH              Time O(n)      Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From every node, simulate a zigzag starting left and starting right; take the max."
 *    Pair:  "Each node returns the zigzag length if it first goes left, and if it first goes right.
 *            Going left means continuing with the left child's 'go right' value, plus one edge."
 *    Down:  "Pass along which way I arrived and the current length; turning extends, going straight
 *            restarts at 1."
 *
 *  EDGE CASES   single node -> 0; straight chain -> 1.
 * ============================================================================
 */

import java.util.*;

public class M02_LongestZigZag {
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
        int best = 0;
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            for (boolean left : new boolean[]{true, false}) {
                int len = 0; boolean goLeft = left;
                for (TreeNode c = n; ; ) {
                    TreeNode nx = goLeft ? c.left : c.right;
                    if (nx == null) break;
                    len++; c = nx; goLeft = !goLeft;
                }
                best = Math.max(best, len);
            }
            if (n.left != null) st.push(n.left);
            if (n.right != null) st.push(n.right);
        }
        return best;
    }

    static int best;
    static int longestZigZag(TreeNode root) { best = 0; arms(root); return best; }
    private static int[] arms(TreeNode t) {                        // {goLeft, goRight}
        if (t == null) return new int[]{-1, -1};                    // so 1 + (-1) = 0 for a missing child
        int[] L = arms(t.left), R = arms(t.right);
        int goLeft = 1 + L[1], goRight = 1 + R[0];
        best = Math.max(best, Math.max(goLeft, goRight));
        return new int[]{goLeft, goRight};
    }

    static int bestTD;
    static int topDown(TreeNode root) { bestTD = 0; td(root.left, true, 1); td(root.right, false, 1); return bestTD; }
    private static void td(TreeNode t, boolean cameAsLeft, int len) {
        if (t == null) return;
        bestTD = Math.max(bestTD, len);
        td(t.left, true, cameAsLeft ? 1 : len + 1);                // going left after a left move restarts
        td(t.right, false, cameAsLeft ? len + 1 : 1);
    }

    public static void main(String[] args) {
        check("example 1", 3, longestZigZag(tree(1, null, 1, 1, 1, null, null, 1, 1, null, 1, null, null, null, 1)));
        check("example 2", 4, longestZigZag(tree(1, 1, 1, null, 1, null, null, 1, 1, null, 1)));
        check("single", 0, longestZigZag(tree(1)));
        Random r = new Random(89);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(30), 0, 0);
            int want = brute(x);
            same("pair", want, longestZigZag(x));
            same("top-down", want, topDown(x));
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
