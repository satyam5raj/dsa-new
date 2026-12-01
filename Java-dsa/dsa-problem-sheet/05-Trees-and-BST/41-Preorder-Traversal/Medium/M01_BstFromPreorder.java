/*
 * ============================================================================
 *  MEDIUM 01 : CONSTRUCT BST FROM PREORDER TRAVERSAL          LeetCode #1008
 *  https://leetcode.com/problems/construct-binary-search-tree-from-preorder-traversal/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java M01_BstFromPreorder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Given the preorder of a BST (distinct values), rebuild the tree.
 *      [8,5,1,7,10,12] ->        8
 *                              /   \
 *                             5     10
 *                            / \      \
 *                           1   7      12
 *
 *  HOW TO THINK ABOUT IT
 *    Preorder puts the root first. In a BST everything smaller than the root comes
 *    next (left subtree), then everything larger (right subtree).
 *
 *    Brute A: insert values one by one into an empty BST -> O(n · h) (O(n^2) if sorted).
 *    Brute B: root = pre[lo]; scan for the first value > root to split -> O(n^2) worst.
 *
 *    Upper bound: build(bound) consumes values while the next value < bound.
 *        build(∞): take 8; left = build(8) takes 5, then left = build(5) takes 1 ...
 *                  right of 5 = build(8) takes 7; 10 > 8 so return ... right of 8 = build(∞)
 *    Every value is consumed exactly once -> O(n).
 *
 *    Monotonic stack: walk the values; the parent of a new value is the LAST stack node
 *    popped that is smaller than it (then it's a right child), else it's the left child of
 *    the top.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. "Insert each value into a BST" — correct, O(n^2) worst.
 *    2. Divide by the first larger value — still O(n^2) worst.
 *    3. Shared index + upper bound — O(n).
 *
 *  APPROACH 1 · REPEATED BST INSERTION                   Time O(n^2) worst  Space O(h)
 *  APPROACH 2 · SPLIT AT FIRST LARGER VALUE              Time O(n^2) worst  (O(n log n) with binary search)
 *  APPROACH 3 · UPPER-BOUND RECURSION (best)             Time O(n)  Space O(h)
 *  APPROACH 4 · MONOTONIC STACK                          Time O(n)  Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of searching for where the left subtree ends, the bound tells the recursion
 *    when to stop; the shared index never goes backwards.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Insert: "A BST's preorder replayed as insertions recreates the same tree."
 *    Split:  "Root first, then the smaller block, then the larger block; recurse on both blocks."
 *    Bound:  "Keep a global index. build(bound) returns null if the next value exceeds bound;
 *             otherwise it takes it as a node, builds the left with bound = node.val and the
 *             right with the parent's bound."
 *    Stack:  "Maintain the current root-to-node path as a stack of decreasing values; pop
 *             smaller ones to find the parent for a right child."
 *
 *  EDGE CASES   one value; strictly increasing (right chain); strictly decreasing.
 * ============================================================================
 */

import java.util.*;

public class M01_BstFromPreorder {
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

    static TreeNode byInsertion(int[] pre) { TreeNode root = null; for (int v : pre) root = bstInsert(root, v); return root; }

    static TreeNode bySplit(int[] pre) { return split(pre, 0, pre.length - 1); }
    private static TreeNode split(int[] pre, int lo, int hi) {
        if (lo > hi) return null;
        TreeNode root = new TreeNode(pre[lo]);
        int m = lo + 1;
        while (m <= hi && pre[m] < pre[lo]) m++;                 // first larger value
        root.left = split(pre, lo + 1, m - 1);
        root.right = split(pre, m, hi);
        return root;
    }

    static int idx;
    static TreeNode bstFromPreorder(int[] preorder) { idx = 0; return build(preorder, Integer.MAX_VALUE); }
    private static TreeNode build(int[] pre, int bound) {
        if (idx == pre.length || pre[idx] > bound) return null;
        TreeNode root = new TreeNode(pre[idx++]);
        root.left = build(pre, root.val);
        root.right = build(pre, bound);
        return root;
    }

    static TreeNode byStack(int[] pre) {
        TreeNode root = new TreeNode(pre[0]);
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        for (int i = 1; i < pre.length; i++) {
            TreeNode node = new TreeNode(pre[i]), parent = st.peek();
            while (!st.isEmpty() && st.peek().val < pre[i]) parent = st.pop();
            if (parent.val < pre[i]) parent.right = node; else parent.left = node;
            st.push(node);
        }
        return root;
    }

    static void preorder(TreeNode t, List<Integer> out) { if (t == null) return; out.add(t.val); preorder(t.left, out); preorder(t.right, out); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(8, 5, 10, 1, 7, null, 12), level(bstFromPreorder(new int[]{8, 5, 1, 7, 10, 12})));
        check("example 2", Arrays.asList(1, null, 3), level(bstFromPreorder(new int[]{1, 3})));
        Random r = new Random(51);
        for (int t = 0; t < 300; t++) {
            TreeNode bst = randBST(r, 1 + r.nextInt(30), 1, 100);
            List<Integer> pre = new ArrayList<>(); preorder(bst, pre);
            int[] a = pre.stream().mapToInt(Integer::intValue).toArray();
            List<Integer> want = level(byInsertion(a));
            same("original shape", level(bst), want);
            same("split", want, level(bySplit(a)));
            same("bound", want, level(bstFromPreorder(a)));
            same("stack", want, level(byStack(a)));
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
