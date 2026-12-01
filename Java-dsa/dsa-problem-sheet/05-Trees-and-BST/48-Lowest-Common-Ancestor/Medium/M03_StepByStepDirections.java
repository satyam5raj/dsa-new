/*
 * ============================================================================
 *  MEDIUM 03 : STEP-BY-STEP DIRECTIONS FROM A BINARY TREE NODE TO ANOTHER   #2096
 *  https://leetcode.com/problems/step-by-step-directions-from-a-binary-tree-node-to-another/
 *  Stage 5 · Pattern 48 · Lowest Common Ancestor
 *  Run:  java M03_StepByStepDirections.java
 * ============================================================================
 *
 *  PROBLEM
 *    n nodes with values 1..n. Return the shortest instructions from startValue to
 *    destValue using 'U' (to parent), 'L' (left child), 'R' (right child).
 *      [5,1,2,3,null,6,4], start 3, dest 6 -> "UURL"
 *
 *  HOW TO THINK ABOUT IT
 *    The shortest path goes UP from start to the LCA, then DOWN to dest.
 *    Root paths as direction strings:
 *        root -> 3 : "LL"        root -> 6 : "RL"
 *    Drop their common prefix (that's the part above the LCA):
 *        start rest "LL", dest rest "RL"
 *    Answer = "U" repeated (start rest length) + dest rest = "UU" + "RL"
 *
 *            5
 *           / \
 *          1   2
 *         /   / \
 *        3   6   4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Treat the tree as a graph (parent map), BFS from start to dest remembering the
 *       move that reached each node, then rebuild the path.
 *    2. Two root paths + strip common prefix (implicit LCA).
 *
 *  APPROACH 1 · BFS ON THE TREE-AS-GRAPH                 Time O(n)  Space O(n)
 *  APPROACH 2 · ROOT PATHS, STRIP COMMON PREFIX (best)   Time O(n)  Space O(h)
 *
 *  WHY THE SECOND IS PREFERRED
 *    No parent map or visited set; the LCA falls out of the common prefix.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Add parent links, BFS from start with 'U', 'L', 'R' edges, store how each node was
 *            reached, and backtrack from dest to get the string."
 *    Paths: "Find the L/R path from the root to each node. The shared prefix leads to their LCA;
 *            from start I go up once per remaining step, then follow dest's remaining steps."
 *
 *  EDGE CASES   start is an ancestor of dest ("" + down moves); dest is an ancestor of start ("U...").
 * ============================================================================
 */

import java.util.*;

public class M03_StepByStepDirections {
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

    static String viaBFS(TreeNode root, int s, int d) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Map<Integer, TreeNode> byVal = new HashMap<>();
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        parent.put(root, null);
        while (!st.isEmpty()) {
            TreeNode n = st.pop(); byVal.put(n.val, n);
            if (n.left != null) { parent.put(n.left, n); st.push(n.left); }
            if (n.right != null) { parent.put(n.right, n); st.push(n.right); }
        }
        Map<TreeNode, TreeNode> from = new HashMap<>();
        Map<TreeNode, Character> move = new HashMap<>();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(byVal.get(s)));
        from.put(byVal.get(s), null);
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            if (n.val == d) break;
            TreeNode[] nb = {parent.get(n), n.left, n.right};
            char[] mv = {'U', 'L', 'R'};
            for (int i = 0; i < 3; i++)
                if (nb[i] != null && !from.containsKey(nb[i])) { from.put(nb[i], n); move.put(nb[i], mv[i]); q.add(nb[i]); }
        }
        StringBuilder sb = new StringBuilder();
        for (TreeNode c = byVal.get(d); from.get(c) != null; c = from.get(c)) sb.append(move.get(c));
        return sb.reverse().toString();
    }

    static boolean path(TreeNode t, int v, StringBuilder sb) {
        if (t == null) return false;
        if (t.val == v) return true;
        sb.append('L');
        if (path(t.left, v, sb)) return true;
        sb.setCharAt(sb.length() - 1, 'R');
        if (path(t.right, v, sb)) return true;
        sb.deleteCharAt(sb.length() - 1);
        return false;
    }
    static String getDirections(TreeNode root, int startValue, int destValue) {
        StringBuilder a = new StringBuilder(), b = new StringBuilder();
        path(root, startValue, a); path(root, destValue, b);
        int i = 0;
        while (i < a.length() && i < b.length() && a.charAt(i) == b.charAt(i)) i++;   // common prefix = above the LCA
        return "U".repeat(a.length() - i) + b.substring(i);
    }

    public static void main(String[] args) {
        check("example 1", "UURL", getDirections(tree(5, 1, 2, 3, null, 6, 4), 3, 6));
        check("example 2", "L", getDirections(tree(2, 1), 2, 1));
        Random r = new Random(103);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(30);
            TreeNode x = randTree(r, n, 0, 0);
            List<TreeNode> all = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(x));
            while (!st.isEmpty()) { TreeNode c = st.pop(); all.add(c); c.val = all.size(); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            int s = 1 + r.nextInt(n), d = 1 + r.nextInt(n - 1);
            if (d >= s) d++;
            same("random", viaBFS(x, s, d), getDirections(x, s, d));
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
