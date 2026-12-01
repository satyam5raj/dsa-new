/*
 * ============================================================================
 *  MEDIUM 02 : BINARY TREE RIGHT SIDE VIEW                    LeetCode #199
 *  https://leetcode.com/problems/binary-tree-right-side-view/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java M02_RightSideView.java
 * ============================================================================
 *
 *  PROBLEM
 *    Values visible from the right side, top to bottom = the LAST node of each level.
 *      [1,2,3,null,5,null,4] -> [1,3,4]       [1,2,3,4] -> [1,3,4]  (4 is visible: level 2 has only 4)
 *
 *  HOW TO THINK ABOUT IT
 *    It is NOT "follow right pointers" — a left subtree can stick out deeper:
 *         1
 *        / \          right pointers give 1, 3; but level 2's only node is 4 -> [1,3,4]
 *       2   3
 *      /
 *     4
 *    BFS: record the last node popped on each level.
 *    DFS: visit RIGHT before LEFT with depth; the first node reached at a new depth is the
 *         visible one.
 *
 *  APPROACH 1 · FULL LEVEL LISTS, TAKE LAST              Time O(n)  Space O(n)
 *  APPROACH 2 · BFS, LAST OF EACH LEVEL                  Time O(n)  Space O(width)
 *  APPROACH 3 · DFS RIGHT-FIRST (best for narrow trees)  Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Lists: "Level order, then the last element of each level."
 *    BFS:   "While popping a level, the node with index size − 1 is the visible one."
 *    DFS:   "Preorder visiting right child first; when depth equals the answer size, this is the
 *            first node seen at that depth, i.e. the rightmost."
 *
 *  EDGE CASES   empty; left-skewed tree (every node visible).
 * ============================================================================
 */

import java.util.*;

public class M02_RightSideView {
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

    static List<Integer> viaLists(TreeNode root) {
        List<List<Integer>> lv = new ArrayList<>();
        fill(root, 0, lv);
        List<Integer> res = new ArrayList<>();
        for (List<Integer> l : lv) res.add(l.get(l.size() - 1));
        return res;
    }
    static void fill(TreeNode t, int d, List<List<Integer>> lv) { if (t == null) return; if (d == lv.size()) lv.add(new ArrayList<>()); lv.get(d).add(t.val); fill(t.left, d + 1, lv); fill(t.right, d + 1, lv); }

    static List<Integer> rightSideView(TreeNode root) {
        List<Integer> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                if (i == size - 1) res.add(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
        }
        return res;
    }

    static List<Integer> viaDFS(TreeNode root) { List<Integer> res = new ArrayList<>(); dfs(root, 0, res); return res; }
    private static void dfs(TreeNode t, int d, List<Integer> res) {
        if (t == null) return;
        if (d == res.size()) res.add(t.val);                     // first node at this depth
        dfs(t.right, d + 1, res);
        dfs(t.left, d + 1, res);
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 3, 4), rightSideView(tree(1, 2, 3, null, 5, null, 4)));
        check("example 2", List.of(1, 3, 4, 5), rightSideView(tree(1, 2, 3, 4, null, null, null, 5)));
        check("example 3", List.of(1, 3), rightSideView(tree(1, null, 3)));
        check("empty", List.of(), rightSideView(null));
        Random r = new Random(75);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(30), 0, 99);
            List<Integer> want = viaLists(x);
            same("bfs", want, rightSideView(x));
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
