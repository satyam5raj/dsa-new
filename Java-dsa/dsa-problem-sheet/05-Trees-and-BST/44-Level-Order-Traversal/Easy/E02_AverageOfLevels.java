/*
 * ============================================================================
 *  EASY 02 : AVERAGE OF LEVELS IN BINARY TREE                 LeetCode #637
 *  https://leetcode.com/problems/average-of-levels-in-binary-tree/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java E02_AverageOfLevels.java
 * ============================================================================
 *
 *  PROBLEM
 *    Average value of each level.   [3,9,20,null,null,15,7] -> [3.0, 14.5, 11.0]
 *
 *  HOW TO THINK ABOUT IT
 *    Level-order BFS; keep a running sum (as long/double — values up to 2^31-1 can
 *    overflow an int sum) and divide by the level size.
 *
 *  APPROACH 1 · BUILD ALL LEVEL LISTS, THEN AVERAGE      Time O(n)  Space O(n)
 *  APPROACH 2 · BFS WITH RUNNING SUM (best)              Time O(n)  Space O(width)
 *  APPROACH 3 · DFS WITH (sum, count) PER DEPTH          Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Lists: "Level order into lists, then average each list."
 *    BFS:   "Per round, sum the popped values into a long and divide by the round's size."
 *    DFS:   "Two arrays indexed by depth: sum and count."
 *
 *  EDGE CASES   large values (sum overflow); single node.
 * ============================================================================
 */

import java.util.*;

public class E02_AverageOfLevels {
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

    static List<Double> viaLists(TreeNode root) {
        List<List<Integer>> levels = new ArrayList<>();
        fill(root, 0, levels);
        List<Double> res = new ArrayList<>();
        for (List<Integer> l : levels) { long s = 0; for (int v : l) s += v; res.add((double) s / l.size()); }
        return res;
    }
    static void fill(TreeNode t, int d, List<List<Integer>> lv) { if (t == null) return; if (d == lv.size()) lv.add(new ArrayList<>()); lv.get(d).add(t.val); fill(t.left, d + 1, lv); fill(t.right, d + 1, lv); }

    static List<Double> averageOfLevels(TreeNode root) {
        List<Double> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            int size = q.size();
            long sum = 0;
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                sum += n.val;
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add((double) sum / size);
        }
        return res;
    }

    static List<Double> viaDFS(TreeNode root) {
        List<long[]> acc = new ArrayList<>();
        dfs(root, 0, acc);
        List<Double> res = new ArrayList<>();
        for (long[] a : acc) res.add((double) a[0] / a[1]);
        return res;
    }
    private static void dfs(TreeNode t, int d, List<long[]> acc) {
        if (t == null) return;
        if (d == acc.size()) acc.add(new long[2]);
        acc.get(d)[0] += t.val; acc.get(d)[1]++;
        dfs(t.left, d + 1, acc); dfs(t.right, d + 1, acc);
    }

    public static void main(String[] args) {
        check("example 1", List.of(3.0, 14.5, 11.0), averageOfLevels(tree(3, 9, 20, null, null, 15, 7)));
        check("overflow", List.of((double) Integer.MAX_VALUE, (double) Integer.MAX_VALUE), averageOfLevels(tree(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE)));
        Random r = new Random(72);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(30), -1000, 1000);
            List<Double> want = viaLists(x);
            same("bfs", want, averageOfLevels(x));
            same("dfs", want, viaDFS(x));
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
