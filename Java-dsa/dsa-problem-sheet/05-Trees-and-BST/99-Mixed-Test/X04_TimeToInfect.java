/*
 * ============================================================================
 *  MIXED 04 : AMOUNT OF TIME FOR BINARY TREE TO BE INFECTED   LeetCode #2385
 *  https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/
 *  Stage 5 · Mixed Test   ->  PATTERN: Tree -> graph + BFS
 *  Run:  java X04_TimeToInfect.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique values. At minute 0 the node `start` is infected; each minute infection
 *    spreads to adjacent nodes (parent and children). Minutes until all are infected.
 *      [1,5,3,null,4,10,6,9,2], start 3 -> 4
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Spreading in ALL directions (including up) from a node = BFS on the tree viewed as an
 *    undirected graph. The answer is the eccentricity of `start` (the farthest distance).
 *
 *  HOW TO THINK ABOUT IT
 *    1. Parent map (or adjacency lists) via one DFS.
 *    2. BFS from start; count levels.
 *
 *    One-pass DFS alternative: for each node, return its depth info; when the start node
 *    is in a subtree at distance d, the farthest node through the current ancestor is
 *    d + height(other subtree) + 1. Also O(n), no map.
 *
 *  APPROACH 1 · PARENT MAP + BFS (pattern)               Time O(n)  Space O(n)
 *  APPROACH 2 · SINGLE DFS (distance-to-start + heights) Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Record each node's parent, then BFS from the start over left, right and parent; the
 *          number of rounds minus one is the time."
 *    DFS: "Postorder returns a subtree's height, or (if it contains start) the negative distance to
 *          start. At an ancestor of start, the farthest node through it is distance + other side's
 *          height; the subtree below start contributes start's own height."
 *
 *  EDGE CASES   single node -> 0; start is the root; start is a leaf.
 * ============================================================================
 */

import java.util.*;

public class X04_TimeToInfect {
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

    static int amountOfTime(TreeNode root, int start) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        TreeNode s = null;
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            if (n.val == start) s = n;
            if (n.left != null) { parent.put(n.left, n); st.push(n.left); }
            if (n.right != null) { parent.put(n.right, n); st.push(n.right); }
        }
        Deque<TreeNode> q = new ArrayDeque<>(List.of(s));
        Set<TreeNode> seen = new HashSet<>(List.of(s));
        int minutes = -1;
        while (!q.isEmpty()) {
            minutes++;
            for (int k = q.size(); k > 0; k--) {
                TreeNode n = q.poll();
                for (TreeNode nb : new TreeNode[]{n.left, n.right, parent.get(n)})
                    if (nb != null && seen.add(nb)) q.add(nb);
            }
        }
        return minutes;
    }

    static int best;
    static int oneDFS(TreeNode root, int start) { best = 0; dfs(root, start); return best; }
    // returns height (>= 0) if start isn't below, or -(distance to start) - 1 if it is
    private static int dfs(TreeNode t, int start) {
        if (t == null) return 0;
        int L = dfs(t.left, start), R = dfs(t.right, start);
        if (t.val == start) { best = Math.max(best, Math.max(L, R)); return -1; }   // farthest below start
        if (L >= 0 && R >= 0) return 1 + Math.max(L, R);
        int dist = L < 0 ? -L : -R;                                  // edges from t's child-side to start, +1
        int other = L < 0 ? R : L;
        best = Math.max(best, dist + other);
        return -(dist + 1);
    }

    static TreeNode labelled(Random r, int n) {
        TreeNode x = randTree(r, n, 0, 0);
        int[] k = {1};
        Deque<TreeNode> st = new ArrayDeque<>(List.of(x));
        while (!st.isEmpty()) { TreeNode c = st.pop(); c.val = k[0]++; if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
        return x;
    }

    public static void main(String[] args) {
        check("example 1", 4, amountOfTime(tree(1, 5, 3, null, 4, 10, 6, 9, 2), 3));
        check("example 2", 0, amountOfTime(tree(1), 1));
        check("dfs example 1", 4, oneDFS(tree(1, 5, 3, null, 4, 10, 6, 9, 2), 3));
        Random r = new Random(133);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(30);
            TreeNode x = labelled(r, n);
            int s = 1 + r.nextInt(n);
            same("random", amountOfTime(x, s), oneDFS(x, s));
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
