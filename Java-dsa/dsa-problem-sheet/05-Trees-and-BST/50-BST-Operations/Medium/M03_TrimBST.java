/*
 * ============================================================================
 *  MEDIUM 03 : TRIM A BINARY SEARCH TREE                      LeetCode #669
 *  https://leetcode.com/problems/trim-a-binary-search-tree/
 *  Stage 5 · Pattern 50 · BST Operations
 *  Run:  java M03_TrimBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Remove every node outside [low, high], KEEPING the relative structure of the
 *    survivors (a node's descendants stay its descendants).
 *      [1,0,2], low 1, high 2 -> [1,null,2]
 *      [3,0,4,null,2,null,null,1], low 1, high 3 -> [3,2,null,1]
 *
 *  HOW TO THINK ABOUT IT
 *    BST bounds prune whole subtrees:
 *      node.val < low  -> node AND its entire left subtree are too small;
 *                         the answer is trim(node.right)
 *      node.val > high -> node and its right subtree go; answer is trim(node.left)
 *      otherwise       -> keep node; trim both children
 *
 *        3            low 1, high 3: 3 ok; left 0 < 1 -> replaced by trim(2)
 *       / \           2 ok, its left 1 ok -> 3.left = 2 (with child 1); 4 > 3 -> null
 *      0   4
 *       \
 *        2
 *       /
 *      1
 *
 *  APPROACH 1 · RE-INSERT KEPT VALUES IN PREORDER        Time O(n · h)  Space O(n)
 *               (a sorted rebuild would change the shape; preorder order keeps each survivor
 *                under its nearest surviving ancestor, which is exactly the required tree)
 *  APPROACH 2 · RECURSIVE BOUNDS PRUNING (best)           Time O(n)  Space O(h)
 *  APPROACH 3 · ITERATIVE: fix the root, then each side   Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No new nodes and no re-insertion: out-of-range subtrees are dropped by moving one
 *    pointer, and their discarded halves are never visited.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Insert the in-range values into a new BST in preorder order — a parent is inserted
 *            before its descendants, so the structure is preserved."
 *    Rec:  "If the node is too small, everything on its left is too, so return the trimmed right
 *           subtree; symmetric if too big; otherwise trim both children and keep the node."
 *    Iter: "Move the root into range first. Then walk down the left spine: whenever a left child
 *           is too small, replace it by its right child; same on the right side with high."
 *
 *  EDGE CASES   everything out of range -> null; root out of range.
 * ============================================================================
 */

import java.util.*;

public class M03_TrimBST {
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

    static TreeNode trimBST(TreeNode root, int low, int high) {
        if (root == null) return null;
        if (root.val < low) return trimBST(root.right, low, high);
        if (root.val > high) return trimBST(root.left, low, high);
        root.left = trimBST(root.left, low, high);
        root.right = trimBST(root.right, low, high);
        return root;
    }

    static TreeNode trimIterative(TreeNode root, int low, int high) {
        while (root != null && (root.val < low || root.val > high)) root = root.val < low ? root.right : root.left;
        if (root == null) return null;
        for (TreeNode cur = root; cur != null; cur = cur.left)          // left side: only `low` can be violated
            while (cur.left != null && cur.left.val < low) cur.left = cur.left.right;
        for (TreeNode cur = root; cur != null; cur = cur.right)         // right side: only `high`
            while (cur.right != null && cur.right.val > high) cur.right = cur.right.left;
        return root;
    }

    // APPROACH 1: re-insert survivors in preorder (keeps the structure)
    static TreeNode reference(TreeNode root, int low, int high) {
        List<Integer> pre = new ArrayList<>(); pre(root, pre);
        TreeNode r = null;
        for (int v : pre) if (v >= low && v <= high) r = bstInsert(r, v);
        return r;
    }
    static void pre(TreeNode t, List<Integer> o) { if (t == null) return; o.add(t.val); pre(t.left, o); pre(t.right, o); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(1, null, 2), level(trimBST(tree(1, 0, 2), 1, 2)));
        check("example 2", Arrays.asList(3, 2, null, 1), level(trimBST(tree(3, 0, 4, null, 2, null, null, 1), 1, 3)));
        Random r = new Random(117);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randBST(r, 1 + r.nextInt(30), 0, 40);
            int a = r.nextInt(41), b = r.nextInt(41), lo = Math.min(a, b), hi = Math.max(a, b);
            List<Integer> want = level(reference(x, lo, hi));
            same("recursive", want, level(trimBST(copyTree(x), lo, hi)));
            same("iterative", want, level(trimIterative(copyTree(x), lo, hi)));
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
