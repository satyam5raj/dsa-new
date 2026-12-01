/*
 * ============================================================================
 *  MEDIUM 02 : DISTRIBUTE COINS IN BINARY TREE  (revisited as tree DP)   LeetCode #979
 *  https://leetcode.com/problems/distribute-coins-in-binary-tree/
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java M02_DistributeCoins.java
 *  Full write-up: 05-Trees-and-BST/43-Postorder-Traversal/Medium/M03_DistributeCoins.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    n nodes, n coins in total; a move sends one coin across one edge. Each edge must carry exactly
 *    |coins in the subtree below − nodes in that subtree| coins (the excess or deficit has to cross it).
 *    Tree DP returns that EXCESS per subtree; summing |excess| over all child edges is the answer.
 *      [3,0,0] -> 2      [0,3,0] -> 3
 *
 *  APPROACH 1 · FOR EACH EDGE, RECOUNT ITS SUBTREE       Time O(n^2)
 *  APPROACH 2 · ONE DFS RETURNING EXCESS                 Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Whatever a subtree has too much or too little of must pass through its parent edge, so that edge
 *     costs |excess|. A post-order DFS returns each subtree's excess = coins − nodes."
 * ============================================================================
 */

import java.util.*;

public class M02_DistributeCoins {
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

    static int coins(TreeNode t) { return t == null ? 0 : t.val + coins(t.left) + coins(t.right); }
    static int quadratic(TreeNode t) {                       // each non-root node: its subtree crosses the edge to its parent
        if (t == null) return 0;
        int here = 0;
        for (TreeNode c : new TreeNode[]{t.left, t.right}) if (c != null) here += Math.abs(coins(c) - size(c));
        return here + quadratic(t.left) + quadratic(t.right);
    }

    static int moves;
    static int distributeCoins(TreeNode root) { moves = 0; excess(root); return moves; }
    private static int excess(TreeNode t) {
        if (t == null) return 0;
        int l = excess(t.left), r = excess(t.right);
        moves += Math.abs(l) + Math.abs(r);
        return t.val + l + r - 1;
    }

    public static void main(String[] args) {
        check("example 1", 2, distributeCoins(tree(3, 0, 0)));
        check("example 2", 3, distributeCoins(tree(0, 3, 0)));
        Random r = new Random(511);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); TreeNode root = randTree(r, n, 0, 0);
            List<TreeNode> nodes = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(root)); while (!st.isEmpty()) { TreeNode x = st.pop(); nodes.add(x); if (x.left != null) st.push(x.left); if (x.right != null) st.push(x.right); }
            for (int k = 0; k < nodes.size(); k++) nodes.get(r.nextInt(nodes.size())).val++;   // exactly n coins
            same("random", quadratic(root), distributeCoins(root));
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
