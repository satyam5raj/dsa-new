/*
 * ============================================================================
 *  EASY 01 : BINARY TREE PREORDER TRAVERSAL                   LeetCode #144
 *  https://leetcode.com/problems/binary-tree-preorder-traversal/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java E01_PreorderTraversal.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the preorder (node, left, right) values.   [1,null,2,3] -> [1,2,3]
 *
 *  HOW TO THINK ABOUT IT
 *        1            visit 1, go left (none), go right: visit 2, go left: visit 3
 *         \
 *          2
 *         /
 *        3
 *    Iterative: a stack holds "what's still to do". Pop a node, visit it, push RIGHT
 *    then LEFT (so left comes out first).
 *
 *    Morris (O(1) space): if the node has a left subtree, find its in-order predecessor
 *    (rightmost of the left subtree).
 *       - predecessor.right == null -> visit node, thread predecessor.right = node, go left
 *       - predecessor.right == node -> we came back: remove the thread, go right
 *    No left child -> visit, go right.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    Write the recursive version, then the stack version (they usually ask), then
 *    mention Morris for O(1) space.
 *
 *  APPROACH 1 · RETURN-NEW-LISTS RECURSION               Time O(n · h) copying  Space O(n)
 *  APPROACH 2 · RECURSION INTO ONE LIST                  Time O(n)  Space O(h)
 *  APPROACH 3 · EXPLICIT STACK                           Time O(n)  Space O(h)
 *  APPROACH 4 · MORRIS TRAVERSAL (best space)            Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Concat: "[node] + pre(left) + pre(right) — simple, but copies lists at every level."
 *    Rec:    "Pass one list down; add the node, recurse left, recurse right."
 *    Stack:  "Pop, record, push right then left."
 *    Morris: "Temporarily point the left subtree's rightmost node back to the current node so I
 *             can return without a stack; remove the link on the way back."
 *
 *  EDGE CASES   empty tree; left-only and right-only chains.
 * ============================================================================
 */

import java.util.*;

public class E01_PreorderTraversal {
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

    static List<Integer> concat(TreeNode t) {
        if (t == null) return new ArrayList<>();
        List<Integer> res = new ArrayList<>(List.of(t.val));
        res.addAll(concat(t.left));
        res.addAll(concat(t.right));
        return res;
    }

    static List<Integer> preorderRec(TreeNode root) { List<Integer> out = new ArrayList<>(); rec(root, out); return out; }
    private static void rec(TreeNode t, List<Integer> out) { if (t == null) return; out.add(t.val); rec(t.left, out); rec(t.right, out); }

    static List<Integer> preorderTraversal(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            out.add(n.val);
            if (n.right != null) st.push(n.right);
            if (n.left != null) st.push(n.left);
        }
        return out;
    }

    static List<Integer> preorderMorris(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) { out.add(cur.val); cur = cur.right; continue; }
            TreeNode pred = cur.left;
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) { out.add(cur.val); pred.right = cur; cur = cur.left; }   // first visit
            else { pred.right = null; cur = cur.right; }                                      // returning
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 2, 3), preorderTraversal(tree(1, null, 2, 3)));
        check("empty", List.of(), preorderTraversal(null));
        check("example 3", List.of(1, 2, 4, 5, 6, 7, 3, 8, 9), preorderTraversal(tree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9)));
        Random r = new Random(48);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(30), 0, 99);
            List<Integer> want = concat(x), shape = level(x);
            same("rec", want, preorderRec(x));
            same("stack", want, preorderTraversal(x));
            same("morris", want, preorderMorris(x));
            same("morris restores the tree", shape, level(x));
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
