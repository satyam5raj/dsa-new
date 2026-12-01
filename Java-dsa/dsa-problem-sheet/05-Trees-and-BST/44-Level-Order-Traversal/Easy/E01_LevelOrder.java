/*
 * ============================================================================
 *  EASY 01 : BINARY TREE LEVEL ORDER TRAVERSAL                LeetCode #102
 *  https://leetcode.com/problems/binary-tree-level-order-traversal/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java E01_LevelOrder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Values level by level, left to right.
 *      [3,9,20,null,null,15,7] -> [[3],[9,20],[15,7]]
 *
 *  HOW TO THINK ABOUT IT
 *    BFS. The trick that makes it "by level": at the start of each round, size = q.size()
 *    is exactly the number of nodes on the current level. Pop that many.
 *
 *    DFS also works: pass depth; when depth == levels.size(), start a new list; append.
 *    Left is visited before right, so each level's order is preserved.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for d = 0..height-1, a DFS collecting nodes at depth d -> O(n · h).
 *    2. BFS with the size snapshot.
 *    3. DFS with a depth parameter (same O(n), recursion).
 *
 *  APPROACH 1 · ONE DFS PER DEPTH                       Time O(n · h)  Space O(h)
 *  APPROACH 2 · BFS WITH SIZE SNAPSHOT (best)           Time O(n)      Space O(width)
 *  APPROACH 3 · DFS WITH DEPTH INDEX                    Time O(n)      Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Per-depth: "For each depth, walk the tree and keep nodes at that depth."
 *    BFS:       "Queue; each round processes q.size() nodes = one level, enqueuing their children."
 *    DFS:       "Preorder with depth; levels[depth].add(val), creating the list on first visit."
 *
 *  EDGE CASES   empty -> []; single node.
 * ============================================================================
 */

import java.util.*;

public class E01_LevelOrder {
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

    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }
    static List<List<Integer>> perDepth(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        for (int d = 0; d < height(root); d++) { List<Integer> lvl = new ArrayList<>(); collect(root, 0, d, lvl); res.add(lvl); }
        return res;
    }
    private static void collect(TreeNode t, int depth, int want, List<Integer> out) {
        if (t == null || depth > want) return;
        if (depth == want) { out.add(t.val); return; }
        collect(t.left, depth + 1, want, out); collect(t.right, depth + 1, want, out);
    }

    static List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            List<Integer> lvl = new ArrayList<>();
            for (int size = q.size(); size > 0; size--) {
                TreeNode n = q.poll();
                lvl.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add(lvl);
        }
        return res;
    }

    static List<List<Integer>> levelOrderDFS(TreeNode root) { List<List<Integer>> res = new ArrayList<>(); dfs(root, 0, res); return res; }
    private static void dfs(TreeNode t, int d, List<List<Integer>> res) {
        if (t == null) return;
        if (d == res.size()) res.add(new ArrayList<>());
        res.get(d).add(t.val);
        dfs(t.left, d + 1, res); dfs(t.right, d + 1, res);
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(3), List.of(9, 20), List.of(15, 7)), levelOrder(tree(3, 9, 20, null, null, 15, 7)));
        check("single", List.of(List.of(1)), levelOrder(tree(1)));
        check("empty", List.of(), levelOrder(null));
        Random r = new Random(71);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(30), 0, 99);
            List<List<Integer>> want = perDepth(x);
            same("bfs", want, levelOrder(x));
            same("dfs", want, levelOrderDFS(x));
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
