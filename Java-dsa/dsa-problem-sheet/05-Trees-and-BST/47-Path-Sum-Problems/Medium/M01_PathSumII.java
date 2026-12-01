/*
 * ============================================================================
 *  MEDIUM 01 : PATH SUM II                                    LeetCode #113
 *  https://leetcode.com/problems/path-sum-ii/
 *  Stage 5 · Pattern 47 · Path Sum Problems
 *  Run:  java M01_PathSumII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return ALL root-to-leaf paths whose sum equals targetSum.
 *      [5,4,8,11,null,13,4,7,2,null,null,5,1], 22 -> [[5,4,11,2],[5,8,4,5]]
 *
 *  HOW TO THINK ABOUT IT
 *    Path Sum + record the path. Copying the path into every recursive call costs
 *    O(h) per node. Backtracking keeps ONE list: add the node, recurse, remove it.
 *    Copy only when a matching leaf is reached.
 *
 *  APPROACH 1 · NEW LIST PER CALL                       Time O(n · h)  Space O(n · h)
 *  APPROACH 2 · BACKTRACKING ONE LIST (best)            Time O(n + output)  Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The path is shared and modified in place; copying happens only for answers.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy: "Each call receives its own copy of the path plus the current node."
 *    Back: "Append the node, subtract it from the target, record a copy at a matching leaf,
 *           recurse, then remove the node before returning."
 *
 *  EDGE CASES   empty tree; negative values; multiple answers.
 * ============================================================================
 */

import java.util.*;

public class M01_PathSumII {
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

    static List<List<Integer>> copying(TreeNode root, int target) { List<List<Integer>> res = new ArrayList<>(); cp(root, target, new ArrayList<>(), res); return res; }
    private static void cp(TreeNode t, int rest, List<Integer> path, List<List<Integer>> res) {
        if (t == null) return;
        List<Integer> p = new ArrayList<>(path); p.add(t.val);
        rest -= t.val;
        if (t.left == null && t.right == null) { if (rest == 0) res.add(p); return; }
        cp(t.left, rest, p, res); cp(t.right, rest, p, res);
    }

    static List<List<Integer>> pathSum(TreeNode root, int targetSum) { List<List<Integer>> res = new ArrayList<>(); bt(root, targetSum, new ArrayList<>(), res); return res; }
    private static void bt(TreeNode t, int rest, List<Integer> path, List<List<Integer>> res) {
        if (t == null) return;
        path.add(t.val);                                           // choose
        rest -= t.val;
        if (t.left == null && t.right == null && rest == 0) res.add(new ArrayList<>(path));
        else { bt(t.left, rest, path, res); bt(t.right, rest, path, res); }
        path.remove(path.size() - 1);                              // un-choose
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(5, 4, 11, 2), List.of(5, 8, 4, 5)), pathSum(tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22));
        check("example 2", List.of(), pathSum(tree(1, 2, 3), 5));
        check("example 3", List.of(), pathSum(tree(1, 2), 0));
        Random r = new Random(94);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randTree(r, r.nextInt(20), -3, 3);
            int target = r.nextInt(9) - 4;
            same("random", copying(x, target), pathSum(x, target));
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
