/*
 * ============================================================================
 *  EASY 01 : PATH SUM                                         LeetCode #112
 *  https://leetcode.com/problems/path-sum/
 *  Stage 5 · Pattern 47 · Path Sum Problems
 *  Run:  java E01_PathSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is there a ROOT-TO-LEAF path whose values add up to targetSum?
 *      [5,4,8,11,null,13,4,7,2,null,null,null,1], 22 -> true (5+4+11+2)
 *      [1,2,3], 5 -> false        [], 0 -> false (no path at all)
 *
 *  HOW TO THINK ABOUT IT
 *    Pass the REMAINING target down: at a node, remaining -= val; at a leaf, check
 *    remaining == 0. Must stop only at LEAVES (a node with one child is not an end).
 *
 *          5  (22 -> 17)
 *         /
 *        4  (17 -> 13)
 *       /
 *      11 (13 -> 2)
 *     /  \
 *    7    2  (2 -> 0 at a leaf ✓)
 *
 *  APPROACH 1 · COLLECT ALL PATHS, SUM EACH             Time O(n · h)  Space O(n · h)
 *  APPROACH 2 · RECURSION WITH REMAINING TARGET (best)  Time O(n)      Space O(h)
 *  APPROACH 3 · ITERATIVE STACK OF (node, remaining)    Time O(n)      Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Paths: "Enumerate root-to-leaf paths, sum each."
 *    Rec:   "Subtract the node's value and ask the children for the rest; a leaf succeeds when
 *            the remainder is zero."
 *    Stack: "Push (child, remaining − child.val); pop and check leaves."
 *
 *  EDGE CASES   empty tree -> false even if target is 0; negative values (can't prune early).
 * ============================================================================
 */

import java.util.*;

public class E01_PathSum {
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

    static boolean viaPaths(TreeNode root, int target) {
        List<List<Integer>> paths = new ArrayList<>();
        collect(root, new ArrayList<>(), paths);
        for (List<Integer> p : paths) { int s = 0; for (int v : p) s += v; if (s == target) return true; }
        return false;
    }
    static void collect(TreeNode t, List<Integer> path, List<List<Integer>> out) {
        if (t == null) return;
        List<Integer> p = new ArrayList<>(path); p.add(t.val);
        if (t.left == null && t.right == null) { out.add(p); return; }
        collect(t.left, p, out); collect(t.right, p, out);
    }

    static boolean hasPathSum(TreeNode root, int targetSum) {
        if (root == null) return false;
        int rest = targetSum - root.val;
        if (root.left == null && root.right == null) return rest == 0;
        return hasPathSum(root.left, rest) || hasPathSum(root.right, rest);
    }

    static boolean viaStack(TreeNode root, int target) {
        if (root == null) return false;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, target - root.val});
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0]; int rest = (int) top[1];
            if (n.left == null && n.right == null && rest == 0) return true;
            if (n.left != null) st.push(new Object[]{n.left, rest - n.left.val});
            if (n.right != null) st.push(new Object[]{n.right, rest - n.right.val});
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", true, hasPathSum(tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, null, 1), 22));
        check("example 2", false, hasPathSum(tree(1, 2, 3), 5));
        check("example 3", false, hasPathSum(null, 0));
        check("one child is not a leaf", false, hasPathSum(tree(1, 2), 1));
        Random r = new Random(92);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randTree(r, r.nextInt(15), -5, 5);
            int target = r.nextInt(21) - 10;
            boolean want = viaPaths(x, target);
            same("rec", want, hasPathSum(x, target));
            same("stack", want, viaStack(x, target));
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
