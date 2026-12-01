/*
 * ============================================================================
 *  EASY 03 : BINARY TREE PATHS  (revisited as preorder)       LeetCode #257
 *  https://leetcode.com/problems/binary-tree-paths/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java E03_BinaryTreePaths.java
 *  Full write-up (string concat vs StringBuilder backtracking vs stack):
 *    04-Recursion-and-Backtracking/38-Backtracking-with-Constraints/Easy/E01_BinaryTreePaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    All root-to-leaf paths as "1->2->5".   [1,2,3,null,5] -> ["1->2->5","1->3"]
 *
 *  WHY IT'S A PREORDER PROBLEM
 *    The path is information flowing DOWN from the root: each node appends itself to
 *    what its parent passed, BEFORE visiting its children. That's preorder. With an
 *    explicit stack of (node, pathSoFar), the paths come out in preorder (left first).
 *
 *  APPROACH 1 · RECURSIVE PREORDER PASSING THE PATH      Time O(n · h)
 *  APPROACH 2 · ITERATIVE PREORDER STACK (node, path)    Time O(n · h)  (no recursion)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Preorder: extend the path with the current node, record it at a leaf, otherwise pass it to
 *     the children. Iteratively, push (child, path + '->' + child) right first, left second."
 * ============================================================================
 */

import java.util.*;

public class E03_BinaryTreePaths {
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

    static List<String> pathsRec(TreeNode root) { List<String> res = new ArrayList<>(); rec(root, "", res); return res; }
    private static void rec(TreeNode n, String path, List<String> res) {
        if (n == null) return;
        String p = path.isEmpty() ? "" + n.val : path + "->" + n.val;    // node first (preorder)
        if (n.left == null && n.right == null) { res.add(p); return; }
        rec(n.left, p, res);
        rec(n.right, p, res);
    }

    static List<String> binaryTreePaths(TreeNode root) {
        List<String> res = new ArrayList<>();
        if (root == null) return res;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, "" + root.val});
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0]; String p = (String) top[1];
            if (n.left == null && n.right == null) res.add(p);
            if (n.right != null) st.push(new Object[]{n.right, p + "->" + n.right.val});
            if (n.left != null) st.push(new Object[]{n.left, p + "->" + n.left.val});
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("1->2->5", "1->3"), binaryTreePaths(tree(1, 2, 3, null, 5)));
        check("single", List.of("1"), binaryTreePaths(tree(1)));
        Random r = new Random(50);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(15), -9, 9); same("same order", pathsRec(x), binaryTreePaths(x)); }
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
