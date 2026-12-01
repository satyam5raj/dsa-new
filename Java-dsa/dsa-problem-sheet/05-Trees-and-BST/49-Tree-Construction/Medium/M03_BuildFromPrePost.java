/*
 * ============================================================================
 *  MEDIUM 03 : CONSTRUCT BINARY TREE FROM PREORDER AND POSTORDER  LeetCode #889
 *  https://leetcode.com/problems/construct-binary-tree-from-preorder-and-postorder-traversal/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java M03_BuildFromPrePost.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct values; rebuild ANY tree matching the preorder and postorder.
 *      pre [1,2,4,5,3,6,7], post [4,5,2,6,7,3,1] -> [1,2,3,4,5,6,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Without inorder there's no left/right split marker, so a single child is ambiguous
 *    (left or right — both valid; we put it on the left).
 *    Root = pre[0]. If there's more, pre[1] is the root of the LEFT subtree. Find
 *    pre[1] in postorder: everything up to it in postorder is the left subtree.
 *        pre [1 | 2 4 5 | 3 6 7]     post [4 5 2 | 6 7 3 | 1]
 *        pre[1] = 2 at post index 2 -> left size 3
 *
 *    Pointer walk (no index map): consume preorder with a pointer; a node's subtree is
 *    complete when its value equals post[j] (postorder finishes it) -> then j++.
 *
 *  APPROACH 1 · LINEAR SEARCH FOR pre[1] IN POSTORDER    Time O(n^2)  Space O(h)
 *  APPROACH 2 · INDEX MAP FOR POSTORDER                  Time O(n)    Space O(n)
 *  APPROACH 3 · TWO POINTERS (pre i, post j) (best)      Time O(n)    Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Split: "pre[0] is the root; pre[1] is the left child; its position in postorder tells me the
 *            left subtree's size. Recurse on both parts."
 *    Walk:  "Create node pre[i++]. If it isn't finished (val != post[j]), build its left child;
 *            if still not finished, build its right. When val == post[j], j++ and return."
 *
 *  EDGE CASES   single node; chains (answer not unique — tests check the traversals instead).
 * ============================================================================
 */

import java.util.*;

public class M03_BuildFromPrePost {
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

    static TreeNode linear(int[] pre, int[] post) { return lin(pre, 0, pre.length - 1, post, 0); }
    private static TreeNode lin(int[] pre, int a, int b, int[] post, int c) {
        if (a > b) return null;
        TreeNode root = new TreeNode(pre[a]);
        if (a == b) return root;
        int m = c; while (post[m] != pre[a + 1]) m++;
        int k = m - c + 1;                                         // left subtree size
        root.left = lin(pre, a + 1, a + k, post, c);
        root.right = lin(pre, a + k + 1, b, post, c + k);
        return root;
    }

    static TreeNode viaMap(int[] pre, int[] post) {
        Map<Integer, Integer> pos = new HashMap<>();
        for (int i = 0; i < post.length; i++) pos.put(post[i], i);
        return mp(pre, 0, pre.length - 1, 0, pos);
    }
    private static TreeNode mp(int[] pre, int a, int b, int c, Map<Integer, Integer> pos) {
        if (a > b) return null;
        TreeNode root = new TreeNode(pre[a]);
        if (a == b) return root;
        int k = pos.get(pre[a + 1]) - c + 1;
        root.left = mp(pre, a + 1, a + k, c, pos);
        root.right = mp(pre, a + k + 1, b, c + k, pos);
        return root;
    }

    static int i, j;
    static TreeNode constructFromPrePost(int[] preorder, int[] postorder) { i = 0; j = 0; return walk(preorder, postorder); }
    private static TreeNode walk(int[] pre, int[] post) {
        TreeNode root = new TreeNode(pre[i++]);
        if (root.val != post[j]) root.left = walk(pre, post);
        if (root.val != post[j]) root.right = walk(pre, post);
        j++;                                                       // root's subtree finished
        return root;
    }

    static void preorder(TreeNode t, List<Integer> o) { if (t == null) return; o.add(t.val); preorder(t.left, o); preorder(t.right, o); }
    static void postorder(TreeNode t, List<Integer> o) { if (t == null) return; postorder(t.left, o); postorder(t.right, o); o.add(t.val); }
    static int[] arr(List<Integer> l) { return l.stream().mapToInt(Integer::intValue).toArray(); }
    static List<List<Integer>> traversals(TreeNode t) { List<Integer> a = new ArrayList<>(), b = new ArrayList<>(); preorder(t, a); postorder(t, b); return List.of(a, b); }

    public static void main(String[] args) {
        check("example 1", List.of(1, 2, 3, 4, 5, 6, 7), level(constructFromPrePost(new int[]{1, 2, 4, 5, 3, 6, 7}, new int[]{4, 5, 2, 6, 7, 3, 1})));
        check("example 2", List.of(1), level(constructFromPrePost(new int[]{1}, new int[]{1})));
        Random r = new Random(110);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(40);
            TreeNode x = randBST(r, n, 1, 200);
            List<List<Integer>> want = traversals(x);
            int[] pre = arr(want.get(0)), post = arr(want.get(1));
            same("linear", want, traversals(linear(pre, post)));
            same("map", want, traversals(viaMap(pre, post)));
            same("walk", want, traversals(constructFromPrePost(pre, post)));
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
