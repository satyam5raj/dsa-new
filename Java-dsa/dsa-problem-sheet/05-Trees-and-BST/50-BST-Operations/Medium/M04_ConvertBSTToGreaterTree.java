/*
 * ============================================================================
 *  MEDIUM 04 : CONVERT BST TO GREATER TREE                    LeetCode #538
 *  https://leetcode.com/problems/convert-bst-to-greater-tree/
 *  Stage 5 · Pattern 50 · BST Operations     (same as LC 1038)
 *  Run:  java M04_ConvertBSTToGreaterTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Replace each value with itself + the sum of all values GREATER than it.
 *      [4,1,6,0,2,5,7,null,null,null,3,null,null,null,8]
 *        -> [30,36,21,36,35,26,15,null,null,null,33,null,null,null,8]
 *
 *  HOW TO THINK ABOUT IT
 *    In sorted order the new value is a SUFFIX SUM. Visiting the BST in REVERSE inorder
 *    (right, node, left) yields values from largest to smallest -> keep a running sum:
 *        8 -> 8 ; 7 -> 15 ; 6 -> 21 ; 5 -> 26 ; 4 -> 30 ; 3 -> 33 ; ...
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. For each node, sum all values greater than it (full traversal) -> O(n^2).
 *    2. Reverse inorder with a running sum -> O(n).
 *    3. Reverse Morris traversal -> O(1) extra space.
 *
 *  APPROACH 1 · PER-NODE SUM OF LARGER VALUES            Time O(n^2)  Space O(n)
 *  APPROACH 2 · REVERSE INORDER RUNNING SUM (best)       Time O(n)    Space O(h)
 *  APPROACH 3 · REVERSE MORRIS                           Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Collect values; for each node add every larger value."
 *    Rev:   "Right, node, left visits in decreasing order; add the node's value to a running total
 *            and write the total back."
 *    Morris:"The same order using threads from each node's in-order successor (leftmost of the
 *            right subtree) — no stack."
 *
 *  EDGE CASES   single node; negative values.
 * ============================================================================
 */

import java.util.*;

public class M04_ConvertBSTToGreaterTree {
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

    static TreeNode brute(TreeNode root) {
        List<TreeNode> nodes = new ArrayList<>(); collect(root, nodes);
        int[] orig = new int[nodes.size()];
        for (int i = 0; i < orig.length; i++) orig[i] = nodes.get(i).val;
        for (int i = 0; i < orig.length; i++) { int s = 0; for (int v : orig) if (v >= orig[i]) s += v; nodes.get(i).val = s; }
        return root;
    }
    static void collect(TreeNode t, List<TreeNode> o) { if (t == null) return; o.add(t); collect(t.left, o); collect(t.right, o); }

    static int running;
    static TreeNode convertBST(TreeNode root) { running = 0; rev(root); return root; }
    private static void rev(TreeNode t) {
        if (t == null) return;
        rev(t.right);
        running += t.val;
        t.val = running;
        rev(t.left);
    }

    static TreeNode morris(TreeNode root) {
        int sum = 0;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.right == null) { sum += cur.val; cur.val = sum; cur = cur.left; continue; }
            TreeNode succ = cur.right;
            while (succ.left != null && succ.left != cur) succ = succ.left;
            if (succ.left == null) { succ.left = cur; cur = cur.right; }
            else { succ.left = null; sum += cur.val; cur.val = sum; cur = cur.left; }
        }
        return root;
    }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(30, 36, 21, 36, 35, 26, 15, null, null, null, 33, null, null, null, 8),
              level(convertBST(tree(4, 1, 6, 0, 2, 5, 7, null, null, null, 3, null, null, null, 8))));
        check("example 2", Arrays.asList(1, null, 1), level(convertBST(tree(0, null, 1))));
        Random r = new Random(118);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randBST(r, 1 + r.nextInt(30), -50, 50);
            List<Integer> want = level(brute(copyTree(x)));
            same("reverse inorder", want, level(convertBST(copyTree(x))));
            same("morris", want, level(morris(copyTree(x))));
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
