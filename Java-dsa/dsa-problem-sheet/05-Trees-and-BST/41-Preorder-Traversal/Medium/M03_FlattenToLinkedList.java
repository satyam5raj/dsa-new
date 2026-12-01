/*
 * ============================================================================
 *  MEDIUM 03 : FLATTEN BINARY TREE TO LINKED LIST  (revisited as preorder)  #114
 *  https://leetcode.com/problems/flatten-binary-tree-to-linked-list/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java M03_FlattenToLinkedList.java
 *  Full write-up (list, reverse preorder, Morris O(1)):
 *    05-Trees-and-BST/40-Binary-Tree-Fundamentals/Medium/M04_FlattenToLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rewire the tree into a right-pointer chain in PREORDER, left pointers null.
 *
 *  WHY IT'S A PREORDER PROBLEM
 *    The output order IS preorder. With the iterative preorder stack you can rewire
 *    on the fly: pop a node, push right then left, then point the node's right at
 *    whatever is now on top of the stack (= the next preorder node).
 *
 *       stack [1] -> pop 1, push 5, 2 -> 1.right = 2 (top), 1.left = null
 *       pop 2, push 4, 3 -> 2.right = 3 ...
 *
 *  APPROACH 1 · COLLECT PREORDER, RELINK                 Time O(n)  Space O(n)
 *  APPROACH 2 · PREORDER STACK, LINK TO THE TOP          Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Iterative preorder; after pushing a node's children, the stack top is the next node in
 *     preorder, so I set node.right to it and node.left to null. Morris gives O(1) space."
 * ============================================================================
 */

import java.util.*;

public class M03_FlattenToLinkedList {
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

    static void flattenList(TreeNode root) {
        List<TreeNode> pre = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) { TreeNode n = st.pop(); pre.add(n); if (n.right != null) st.push(n.right); if (n.left != null) st.push(n.left); }
        for (int i = 0; i < pre.size(); i++) { pre.get(i).left = null; pre.get(i).right = i + 1 < pre.size() ? pre.get(i + 1) : null; }
    }

    static void flatten(TreeNode root) {
        Deque<TreeNode> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            if (n.right != null) st.push(n.right);
            if (n.left != null) st.push(n.left);
            n.left = null;
            n.right = st.peek();                                  // next node in preorder (null at the end)
        }
    }

    static List<Integer> chain(TreeNode t) { List<Integer> out = new ArrayList<>(); for (; t != null; t = t.right) { out.add(t.val); if (t.left != null) { out.add(-999); break; } } return out; }

    public static void main(String[] args) {
        TreeNode a = tree(1, 2, 5, 3, 4, null, 6);
        flatten(a);
        check("example 1", List.of(1, 2, 3, 4, 5, 6), chain(a));
        Random r = new Random(53);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(20), 0, 50), b1 = copyTree(x), b2 = copyTree(x);
            flattenList(b1); flatten(b2);
            same("stack", chain(b1), chain(b2));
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
