/*
 * ============================================================================
 *  MEDIUM 03 : DISTRIBUTE COINS IN BINARY TREE                LeetCode #979
 *  https://leetcode.com/problems/distribute-coins-in-binary-tree/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java M03_DistributeCoins.java
 * ============================================================================
 *
 *  PROBLEM
 *    n nodes, n coins in total. A move sends one coin along one edge. Minimum moves so
 *    every node has exactly one coin.
 *      [3,0,0] -> 2        [0,3,0] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Look at the EDGE between a node and its parent. The subtree below it has some
 *    coins and some nodes; its EXCESS = coins - nodes must cross that edge (up if
 *    positive, down if negative), one move per coin. Coins never need to cross an edge
 *    twice, so:
 *        answer = sum over all edges of |excess(subtree below the edge)|
 *    Postorder computes excess(node) = node.val - 1 + excess(left) + excess(right).
 *
 *          0            excess(left 3) = 3 - 1 = +2  -> 2 moves across the left edge
 *         / \           excess(right 0) = -1         -> 1 move across the right edge
 *        3   0          total 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: compute each subtree's coin and node count with separate traversals per
 *       node -> O(n^2).
 *    2. One postorder pass returning the excess -> O(n).
 *    (Simulation of individual coin moves is possible but messy — the edge-flow view
 *    avoids it.)
 *
 *  APPROACH 1 · PER-NODE SUBTREE COUNTS                  Time O(n^2)  Space O(h)
 *  APPROACH 2 · POSTORDER EXCESS (best)                  Time O(n)    Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each subtree's excess is computed once and passed up instead of recounted.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each non-root node, |coins in subtree − nodes in subtree| coins must cross the edge
 *            to its parent; sum those."
 *    Post:  "dfs returns coins − nodes for a subtree. At each node add |left excess| + |right
 *            excess| to the answer and return val − 1 + left + right."
 *
 *  EDGE CASES   single node (0 moves); all coins at a leaf of a long chain.
 * ============================================================================
 */

import java.util.*;

public class M03_DistributeCoins {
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
    static int brute(TreeNode root) {
        int moves = 0;
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            for (TreeNode c : new TreeNode[]{n.left, n.right})
                if (c != null) { moves += Math.abs(coins(c) - size(c)); st.push(c); }
        }
        return moves;
    }

    static int moves;
    static int distributeCoins(TreeNode root) { moves = 0; excess(root); return moves; }
    private static int excess(TreeNode t) {
        if (t == null) return 0;
        int L = excess(t.left), R = excess(t.right);
        moves += Math.abs(L) + Math.abs(R);                      // coins crossing the two child edges
        return t.val - 1 + L + R;
    }

    public static void main(String[] args) {
        check("example 1", 2, distributeCoins(tree(3, 0, 0)));
        check("example 2", 3, distributeCoins(tree(0, 3, 0)));
        Random r = new Random(68);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20);
            TreeNode x = randTree(r, n, 0, 0);
            List<TreeNode> all = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(x));
            while (!st.isEmpty()) { TreeNode c = st.pop(); all.add(c); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            for (int k = 0; k < n; k++) all.get(r.nextInt(n)).val++;   // n coins in total
            same("random", brute(x), distributeCoins(x));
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
