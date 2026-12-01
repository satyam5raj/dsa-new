/*
 * ============================================================================
 *  MEDIUM 02 : PATH SUM III                                   LeetCode #437
 *  https://leetcode.com/problems/path-sum-iii/
 *  Stage 5 · Pattern 47 · Path Sum Problems
 *  Run:  java M02_PathSumIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count DOWNWARD paths (any start node, any end node below it) whose values sum to
 *    targetSum. Values can be negative; sums can exceed int.
 *      [10,5,-3,3,2,null,11,3,-2,null,1], 8 -> 3     (5->3, 5->2->1, -3->11)
 *
 *  HOW TO THINK ABOUT IT
 *    It's "subarray sum equals k" (LC 560) on every root-to-node path.
 *    running(node) = sum from the root to node. A downward path from a (exclusive) to
 *    node sums to running(node) - running(a). So:
 *        count += number of ancestors-prefixes equal to running - target
 *    Keep a HashMap of the prefix sums on the CURRENT root path (start with {0: 1} so
 *    paths beginning at the root count). Add on entry, remove on exit.
 *
 *        path 10 -> 5 -> 3 : running 10, 15, 18; target 8: 18 - 8 = 10 is in the map ✓ (5->3)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. From every node, DFS downward counting paths that hit the target -> O(n · h)
 *       (O(n^2) skewed).
 *    2. Prefix-sum map with backtracking -> O(n).
 *
 *  APPROACH 1 · DFS FROM EVERY START NODE               Time O(n · h)  Space O(h)
 *  APPROACH 2 · PREFIX SUMS ON THE ROOT PATH (best)     Time O(n)      Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of re-walking down from every start, each END node asks the map how many
 *    starts work — one lookup.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each node as a start, walk down every path and count when the sum hits target."
 *    Prefix: "Running sum from the root; the number of valid starts for a path ending here equals
 *             how many earlier prefixes on this root path equal running − target. A map holds those
 *             prefixes; I add mine before going to the children and remove it when I return."
 *
 *  EDGE CASES   use long sums; zero-sum stretches; target 0.
 * ============================================================================
 */

import java.util.*;

public class M02_PathSumIII {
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

    static int brute(TreeNode root, int target) {
        if (root == null) return 0;
        return from(root, 0, target) + brute(root.left, target) + brute(root.right, target);
    }
    private static int from(TreeNode t, long sum, int target) {
        if (t == null) return 0;
        sum += t.val;
        return (sum == target ? 1 : 0) + from(t.left, sum, target) + from(t.right, sum, target);
    }

    static int pathSum(TreeNode root, int targetSum) {
        Map<Long, Integer> prefix = new HashMap<>();
        prefix.put(0L, 1);                                         // empty prefix: paths starting at the root
        return dfs(root, 0, targetSum, prefix);
    }
    private static int dfs(TreeNode t, long running, int target, Map<Long, Integer> prefix) {
        if (t == null) return 0;
        running += t.val;
        int count = prefix.getOrDefault(running - target, 0);
        prefix.merge(running, 1, Integer::sum);
        count += dfs(t.left, running, target, prefix) + dfs(t.right, running, target, prefix);
        prefix.merge(running, -1, Integer::sum);                   // leave this path
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, pathSum(tree(10, 5, -3, 3, 2, null, 11, 3, -2, null, 1), 8));
        check("example 2", 3, pathSum(tree(5, 4, 8, 11, null, 13, 4, 7, 2, null, null, 5, 1), 22));
        check("overflow", 0, pathSum(tree(1000000000, 1000000000, null, 294967296, null, 1000000000, null, 1000000000, null, 1000000000), 0));
        Random r = new Random(95);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randTree(r, r.nextInt(30), -3, 3);
            int target = r.nextInt(7) - 3;
            same("random", brute(x, target), pathSum(x, target));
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
