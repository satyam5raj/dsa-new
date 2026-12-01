/*
 * ============================================================================
 *  MEDIUM 01 : HOUSE ROBBER III                               LeetCode #337
 *  https://leetcode.com/problems/house-robber-iii/
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java M01_HouseRobberIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Houses form a binary tree; robbing two directly-linked houses (parent and child) triggers the alarm.
 *    Max money.
 *      [3,2,3,null,3,null,1] -> 7 (3 + 3 + 1)        [3,4,5,1,3,null,1] -> 9 (4 + 5)
 *
 *  HOW TO THINK ABOUT IT
 *    Naive: rob(node) = max(node.val + rob(grandchildren), rob(children)) — the grandchildren get
 *    recomputed again and again (exponential). Memo on the node fixes it.
 *    Cleaner: return a PAIR from each node:
 *        take = node.val + skipL + skipR          (children must be skipped)
 *        skip = max(takeL, skipL) + max(takeR, skipR)
 *
 *  APPROACH 1 · RECURSION WITH GRANDCHILDREN             Time exponential
 *  APPROACH 2 · SAME + HashMap MEMO                      Time O(n)  Space O(n)
 *  APPROACH 3 · (take, skip) PAIR DFS (best)             Time O(n)  Space O(height)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each node reports two numbers: the best for its subtree if it's robbed and if it isn't. Robbing the
 *     node means its children can't be; not robbing it lets each child choose its better option."
 *
 *  EDGE CASES   single node; skewed tree.
 * ============================================================================
 */

import java.util.*;

public class M01_HouseRobberIII {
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

    static int plain(TreeNode t) {
        if (t == null) return 0;
        int take = t.val;
        if (t.left != null) take += plain(t.left.left) + plain(t.left.right);
        if (t.right != null) take += plain(t.right.left) + plain(t.right.right);
        return Math.max(take, plain(t.left) + plain(t.right));
    }

    static int memo(TreeNode t, Map<TreeNode, Integer> m) {
        if (t == null) return 0;
        Integer c = m.get(t); if (c != null) return c;
        int take = t.val;
        if (t.left != null) take += memo(t.left.left, m) + memo(t.left.right, m);
        if (t.right != null) take += memo(t.right.left, m) + memo(t.right.right, m);
        int ans = Math.max(take, memo(t.left, m) + memo(t.right, m)); m.put(t, ans); return ans;
    }

    static int rob(TreeNode root) { int[] r = dfs(root); return Math.max(r[0], r[1]); }
    private static int[] dfs(TreeNode t) {                 // {take, skip}
        if (t == null) return new int[]{0, 0};
        int[] l = dfs(t.left), r = dfs(t.right);
        return new int[]{t.val + l[1] + r[1], Math.max(l[0], l[1]) + Math.max(r[0], r[1])};
    }

    public static void main(String[] args) {
        check("example 1", 7, rob(tree(3, 2, 3, null, 3, null, 1)));
        check("example 2", 9, rob(tree(3, 4, 5, 1, 3, null, 1)));
        Random r = new Random(510);
        for (int t = 0; t < 300; t++) { TreeNode root = randTree(r, 1 + r.nextInt(18), 0, 20); int want = plain(root); same("memo", want, memo(root, new HashMap<>())); same("pair", want, rob(root)); }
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
