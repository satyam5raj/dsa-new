/*
 * ============================================================================
 *  EASY 02 : SUM OF ROOT TO LEAF BINARY NUMBERS               LeetCode #1022
 *  https://leetcode.com/problems/sum-of-root-to-leaf-binary-numbers/
 *  Stage 5 · Pattern 47 · Path Sum Problems
 *  Run:  java E02_SumRootToLeafBinary.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each node is 0 or 1; every root-to-leaf path is a binary number (root = most
 *    significant bit). Return the sum of all of them.
 *      [1,0,1,0,1,0,1] -> 22   (100 + 101 + 110 + 111 = 4 + 5 + 6 + 7)
 *
 *  HOW TO THINK ABOUT IT
 *    Reading bits left to right: value = value * 2 + bit (shift left, add the bit).
 *    Carry `value` down; at a leaf, add it to the total.
 *        1 -> 1 ; 1,0 -> 2 ; 1,0,0 -> 4 ; 1,0,1 -> 5 ...
 *
 *  APPROACH 1 · BUILD PATH STRINGS, PARSE AT LEAVES     Time O(n · h)  Space O(n · h)
 *  APPROACH 2 · CARRY value*2 + bit (best)              Time O(n)      Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Str: "Build each path as a string of bits and Integer.parseInt(s, 2) at the leaf."
 *    Num: "Pass the number so far; each level shifts it left and adds the node's bit; leaves
 *          return their number and internal nodes return the sum of their children."
 *
 *  EDGE CASES   single node; all zeros.
 * ============================================================================
 */

import java.util.*;

public class E02_SumRootToLeafBinary {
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

    static int viaStrings(TreeNode t) { return str(t, ""); }
    private static int str(TreeNode t, String s) {
        if (t == null) return 0;
        String p = s + t.val;
        if (t.left == null && t.right == null) return Integer.parseInt(p, 2);
        return str(t.left, p) + str(t.right, p);
    }

    static int sumRootToLeaf(TreeNode root) { return go(root, 0); }
    private static int go(TreeNode t, int value) {
        if (t == null) return 0;
        value = value * 2 + t.val;                                 // value << 1 | bit
        if (t.left == null && t.right == null) return value;
        return go(t.left, value) + go(t.right, value);
    }

    public static void main(String[] args) {
        check("example 1", 22, sumRootToLeaf(tree(1, 0, 1, 0, 1, 0, 1)));
        check("example 2", 0, sumRootToLeaf(tree(0)));
        Random r = new Random(93);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(25), 0, 1); same("random", viaStrings(x), sumRootToLeaf(x)); }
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
