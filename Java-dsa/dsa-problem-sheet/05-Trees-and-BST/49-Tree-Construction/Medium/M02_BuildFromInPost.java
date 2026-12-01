/*
 * ============================================================================
 *  MEDIUM 02 : CONSTRUCT BINARY TREE FROM INORDER AND POSTORDER  LeetCode #106
 *  https://leetcode.com/problems/construct-binary-tree-from-inorder-and-postorder-traversal/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java M02_BuildFromInPost.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct values; rebuild from inorder and postorder.
 *      inorder [9,3,15,20,7], postorder [9,15,7,20,3] -> [3,9,20,null,null,15,7]
 *
 *  HOW TO THINK ABOUT IT
 *    Mirror image of LC 105: the root is the LAST postorder value. Reading postorder
 *    BACKWARDS gives root, right subtree, left subtree (reverse of L, R, N). So with a
 *    pointer moving from the end, build the RIGHT subtree before the LEFT.
 *        post [9 15 7 20 | 3]  -> root 3; in [9 | 3 | 15 20 7]
 *        pointer next takes 20 (root of right part), ...
 *
 *  APPROACH 1 · LINEAR SEARCH + RANGES                    Time O(n^2)  Space O(h)
 *  APPROACH 2 · INDEX MAP, POINTER FROM THE END (best)    Time O(n)    Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Root = last of postorder; scan inorder for it; left size k gives postorder ranges."
 *    Map:    "Hashmap for inorder positions; consume postorder from the back; because that order is
 *             root, right, left, I build the right child before the left."
 *
 *  EDGE CASES   single node; chains.
 * ============================================================================
 */

import java.util.*;

public class M02_BuildFromInPost {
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

    static TreeNode linear(int[] in, int[] post) { return lin(in, 0, in.length - 1, post, 0, post.length - 1); }
    private static TreeNode lin(int[] in, int il, int ih, int[] post, int pl, int ph) {
        if (il > ih) return null;
        TreeNode root = new TreeNode(post[ph]);
        int m = il; while (in[m] != root.val) m++;
        int k = m - il;                                           // left subtree size
        root.left = lin(in, il, m - 1, post, pl, pl + k - 1);
        root.right = lin(in, m + 1, ih, post, pl + k, ph - 1);
        return root;
    }

    static int p;
    static Map<Integer, Integer> pos;
    static TreeNode buildTree(int[] inorder, int[] postorder) {
        pos = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) pos.put(inorder[i], i);
        p = postorder.length - 1;
        return build(postorder, 0, inorder.length - 1);
    }
    private static TreeNode build(int[] post, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(post[p--]);
        int m = pos.get(root.val);
        root.right = build(post, m + 1, hi);                      // right first: postorder read backwards
        root.left = build(post, lo, m - 1);
        return root;
    }

    static void inorder(TreeNode t, List<Integer> o) { if (t == null) return; inorder(t.left, o); o.add(t.val); inorder(t.right, o); }
    static void postorder(TreeNode t, List<Integer> o) { if (t == null) return; postorder(t.left, o); postorder(t.right, o); o.add(t.val); }
    static int[] arr(List<Integer> l) { return l.stream().mapToInt(Integer::intValue).toArray(); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(3, 9, 20, null, null, 15, 7), level(buildTree(new int[]{9, 3, 15, 20, 7}, new int[]{9, 15, 7, 20, 3})));
        check("example 2", List.of(-1), level(buildTree(new int[]{-1}, new int[]{-1})));
        Random r = new Random(109);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(40);
            TreeNode x = randBST(r, n, -100, 100);
            List<Integer> io = new ArrayList<>(), po = new ArrayList<>(); inorder(x, io); postorder(x, po);
            List<Integer> want = level(x);
            same("linear", want, level(linear(arr(io), arr(po))));
            same("map", want, level(buildTree(arr(io), arr(po))));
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
