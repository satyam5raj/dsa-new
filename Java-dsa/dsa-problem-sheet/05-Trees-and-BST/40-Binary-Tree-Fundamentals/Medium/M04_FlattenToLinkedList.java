/*
 * ============================================================================
 *  MEDIUM 04 : FLATTEN BINARY TREE TO LINKED LIST             LeetCode #114
 *  https://leetcode.com/problems/flatten-binary-tree-to-linked-list/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java M04_FlattenToLinkedList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Flatten IN PLACE into a "linked list" using right pointers, in PREORDER; all left
 *    pointers become null.
 *          1                1 -> 2 -> 3 -> 4 -> 5 -> 6
 *         / \
 *        2   5
 *       / \   \
 *      3   4   6
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: collect nodes in preorder into a list, then relink list[i].right = list[i+1].
 *
 *    Reverse preorder (right, left, node) visits 6,5,4,3,2,1 — the list BACKWARDS. Keep
 *    `prev` = the node processed last; set node.right = prev, node.left = null, prev = node.
 *
 *    Morris-style O(1): at node with a left child, find the rightmost node of the left
 *    subtree (the last node of the left part in preorder); hang node.right under it,
 *    move left to right, clear left, continue to node.right.
 *
 *        1: left subtree's rightmost is 4 -> 4.right = 5;  1.right = 2, 1.left = null
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Preorder list + relink (O(n) extra).
 *    2. Reverse-preorder recursion with prev (O(h) stack).
 *    3. Morris rewiring (O(1) extra).
 *
 *  APPROACH 1 · PREORDER LIST + RELINK                   Time O(n)  Space O(n)
 *  APPROACH 2 · REVERSE PREORDER WITH prev               Time O(n)  Space O(h)
 *  APPROACH 3 · MORRIS-STYLE REWIRING (best)             Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:   "Record preorder, then chain each node to the next via right."
 *    Rev:    "Visit right, then left, then the node; each node's right becomes the previously
 *             visited node. That builds the list from the tail."
 *    Morris: "For each node with a left child, attach its right subtree to the rightmost node of
 *             its left subtree, then move the left subtree to the right. Each edge is walked a
 *             constant number of times."
 *
 *  EDGE CASES   empty tree; only left children; only right children (already flat).
 * ============================================================================
 */

import java.util.*;

public class M04_FlattenToLinkedList {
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
        preorder(root, pre);
        for (int i = 0; i < pre.size(); i++) { pre.get(i).left = null; pre.get(i).right = i + 1 < pre.size() ? pre.get(i + 1) : null; }
    }
    static void preorder(TreeNode t, List<TreeNode> out) { if (t == null) return; out.add(t); preorder(t.left, out); preorder(t.right, out); }

    static TreeNode prev;
    static void flattenReverse(TreeNode root) { prev = null; rev(root); }
    private static void rev(TreeNode n) {
        if (n == null) return;
        rev(n.right);
        rev(n.left);
        n.right = prev;
        n.left = null;
        prev = n;
    }

    static void flatten(TreeNode root) {
        for (TreeNode cur = root; cur != null; cur = cur.right) {
            if (cur.left == null) continue;
            TreeNode tail = cur.left;
            while (tail.right != null) tail = tail.right;          // last preorder node of the left part
            tail.right = cur.right;
            cur.right = cur.left;
            cur.left = null;
        }
    }

    static List<Integer> chain(TreeNode t) {                      // also asserts all lefts are null
        List<Integer> out = new ArrayList<>();
        for (; t != null; t = t.right) { out.add(t.val); if (t.left != null) { out.add(-999); break; } }
        return out;
    }

    public static void main(String[] args) {
        TreeNode a = tree(1, 2, 5, 3, 4, null, 6);
        flatten(a);
        check("example 1", List.of(1, 2, 3, 4, 5, 6), chain(a));
        flatten(null);
        check("empty ok", true, true);
        Random r = new Random(45);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(20), 0, 50);
            TreeNode b1 = copyTree(x), b2 = copyTree(x), b3 = copyTree(x);
            flattenList(b1); flattenReverse(b2); flatten(b3);
            List<Integer> want = chain(b1);
            same("reverse", want, chain(b2));
            same("morris", want, chain(b3));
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
