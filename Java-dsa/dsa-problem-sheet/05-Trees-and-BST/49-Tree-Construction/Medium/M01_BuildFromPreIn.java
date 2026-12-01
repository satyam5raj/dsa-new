/*
 * ============================================================================
 *  MEDIUM 01 : CONSTRUCT BINARY TREE FROM PREORDER AND INORDER   LeetCode #105
 *  https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java M01_BuildFromPreIn.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct values. Rebuild the tree from its preorder and inorder traversals.
 *      preorder [3,9,20,15,7], inorder [9,3,15,20,7] -> [3,9,20,null,null,15,7]
 *
 *  HOW TO THINK ABOUT IT
 *    preorder[0] is the root. In inorder, everything LEFT of the root belongs to the
 *    left subtree, everything right to the right subtree. The left subtree has
 *    k = (root's inorder index - inLo) nodes, and they come right after the root in
 *    preorder.
 *        pre [3 | 9 | 20 15 7]   in [9 | 3 | 15 20 7]   -> k = 1
 *
 *    Speed-ups:
 *      - HashMap value -> inorder index (no linear search),
 *      - pass index bounds (no array copies),
 *      - a single running pointer into preorder: build left fully, then right.
 *
 *    Iterative stack version: push nodes as left children until the stack top equals
 *    inorder[j]; then pop while it matches, and attach the next preorder value as the
 *    right child of the last popped node.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion with linear search and copyOfRange -> O(n^2).
 *    2. Index map + bounds + preorder pointer -> O(n).
 *    3. (Mention) stack-based O(n) without recursion.
 *
 *  APPROACH 1 · LINEAR SEARCH + ARRAY COPIES              Time O(n^2)  Space O(n^2) worst
 *  APPROACH 2 · INDEX MAP + BOUNDS (best)                 Time O(n)    Space O(n)
 *  APPROACH 3 · ITERATIVE STACK                           Time O(n)    Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:  "Root is pre[0]; find it in inorder; recurse on the copied left and right parts."
 *    Map:   "Same split, but the hashmap gives the root's inorder index in O(1), I pass ranges
 *            instead of copying, and a global pointer walks preorder."
 *    Stack: "Preorder values go down-left on a stack until the top matches the next inorder value;
 *            then I pop matches and hang the next value on the right of the last popped node."
 *
 *  EDGE CASES   single node; skewed trees (worst case for linear search).
 * ============================================================================
 */

import java.util.*;

public class M01_BuildFromPreIn {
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

    static TreeNode viaCopies(int[] pre, int[] in) {
        if (pre.length == 0) return null;
        TreeNode root = new TreeNode(pre[0]);
        int k = 0; while (in[k] != pre[0]) k++;
        root.left = viaCopies(Arrays.copyOfRange(pre, 1, 1 + k), Arrays.copyOfRange(in, 0, k));
        root.right = viaCopies(Arrays.copyOfRange(pre, 1 + k, pre.length), Arrays.copyOfRange(in, k + 1, in.length));
        return root;
    }

    static int p;
    static Map<Integer, Integer> pos;
    static TreeNode buildTree(int[] preorder, int[] inorder) {
        pos = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) pos.put(inorder[i], i);
        p = 0;
        return build(preorder, 0, inorder.length - 1);
    }
    private static TreeNode build(int[] pre, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(pre[p++]);
        int m = pos.get(root.val);
        root.left = build(pre, lo, m - 1);                         // consumes exactly the left part of preorder
        root.right = build(pre, m + 1, hi);
        return root;
    }

    static TreeNode viaStack(int[] pre, int[] in) {
        TreeNode root = new TreeNode(pre[0]);
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        for (int i = 1, j = 0; i < pre.length; i++) {
            TreeNode node = new TreeNode(pre[i]), parent = null;
            while (!st.isEmpty() && st.peek().val == in[j]) { parent = st.pop(); j++; }
            if (parent != null) parent.right = node; else st.peek().left = node;
            st.push(node);
        }
        return root;
    }

    static void preorder(TreeNode t, List<Integer> o) { if (t == null) return; o.add(t.val); preorder(t.left, o); preorder(t.right, o); }
    static void inorder(TreeNode t, List<Integer> o) { if (t == null) return; inorder(t.left, o); o.add(t.val); inorder(t.right, o); }
    static int[] arr(List<Integer> l) { return l.stream().mapToInt(Integer::intValue).toArray(); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(3, 9, 20, null, null, 15, 7), level(buildTree(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7})));
        check("example 2", List.of(-1), level(buildTree(new int[]{-1}, new int[]{-1})));
        Random r = new Random(108);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(40);
            TreeNode x = randTree(r, n, 0, 0);
            List<TreeNode> all = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(x));
            while (!st.isEmpty()) { TreeNode c = st.pop(); all.add(c); c.val = all.size() * 3 - 50; if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            List<Integer> pr = new ArrayList<>(), io = new ArrayList<>(); preorder(x, pr); inorder(x, io);
            List<Integer> want = level(x);
            same("copies", want, level(viaCopies(arr(pr), arr(io))));
            same("map", want, level(buildTree(arr(pr), arr(io))));
            same("stack", want, level(viaStack(arr(pr), arr(io))));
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
