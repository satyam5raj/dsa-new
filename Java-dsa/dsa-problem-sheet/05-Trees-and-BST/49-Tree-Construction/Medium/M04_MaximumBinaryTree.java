/*
 * ============================================================================
 *  MEDIUM 04 : MAXIMUM BINARY TREE                            LeetCode #654
 *  https://leetcode.com/problems/maximum-binary-tree/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java M04_MaximumBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct values. Root = maximum; left subtree built from the elements LEFT of it,
 *    right subtree from the elements to its RIGHT (recursively).
 *      [3,2,1,6,0,5] -> [6,3,5,null,2,0,null,null,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Direct recursion: find the max of the range, split -> O(n^2) on sorted input.
 *
 *    Monotonic decreasing stack (this tree is a "Cartesian tree"): scan left to right.
 *    For value x:
 *        pop every stack node smaller than x; the LAST popped becomes x.left
 *        if the stack is non-empty, x becomes stack.top.right
 *        push x
 *    The bottom of the stack at the end is the root.
 *
 *        3       stack [3]
 *        2       stack [3,2]        (3.right = 2)
 *        1       stack [3,2,1]      (2.right = 1)
 *        6       pop 1,2,3 -> 6.left = 3; stack [6]
 *        0       stack [6,0]        (6.right = 0)
 *        5       pop 0 -> 5.left = 0; 6.right = 5; stack [6,5]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion with a linear max search per range: O(n^2) worst, O(n log n) average.
 *    2. Monotonic stack: O(n).
 *
 *  APPROACH 1 · RECURSIVE MAX SPLIT                      Time O(n^2) worst  Space O(n)
 *  APPROACH 2 · MONOTONIC DECREASING STACK (best)        Time O(n)          Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each value is pushed and popped once; the parent of every node is decided by its
 *    nearest greater neighbours (smaller of the two), which the stack finds in one scan.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec:   "Exactly the definition: find the max in [lo, hi], recurse on both sides."
 *    Stack: "Keep a decreasing stack. A new value adopts the last popped smaller node as its left
 *            child, and becomes the right child of the remaining top. The stack bottom is the root."
 *
 *  EDGE CASES   sorted ascending (left chain) / descending (right chain).
 * ============================================================================
 */

import java.util.*;

public class M04_MaximumBinaryTree {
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

    static TreeNode recursive(int[] a) { return rec(a, 0, a.length - 1); }
    private static TreeNode rec(int[] a, int lo, int hi) {
        if (lo > hi) return null;
        int m = lo;
        for (int i = lo; i <= hi; i++) if (a[i] > a[m]) m = i;
        TreeNode root = new TreeNode(a[m]);
        root.left = rec(a, lo, m - 1);
        root.right = rec(a, m + 1, hi);
        return root;
    }

    static TreeNode constructMaximumBinaryTree(int[] nums) {
        Deque<TreeNode> st = new ArrayDeque<>();
        for (int x : nums) {
            TreeNode node = new TreeNode(x), last = null;
            while (!st.isEmpty() && st.peek().val < x) last = st.pop();
            node.left = last;
            if (!st.isEmpty()) st.peek().right = node;
            st.push(node);
        }
        return st.peekLast();                                      // bottom = maximum = root
    }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(6, 3, 5, null, 2, 0, null, null, 1), level(constructMaximumBinaryTree(new int[]{3, 2, 1, 6, 0, 5})));
        check("example 2", Arrays.asList(3, null, 2, null, 1), level(constructMaximumBinaryTree(new int[]{3, 2, 1})));
        Random r = new Random(111);
        for (int t = 0; t < 300; t++) {
            int[] a = r.ints(1 + r.nextInt(50), 0, 1000).distinct().toArray();
            same("random", level(recursive(a)), level(constructMaximumBinaryTree(a)));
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
