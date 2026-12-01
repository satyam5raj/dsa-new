/*
 * ============================================================================
 *  EASY 02 : MINIMUM ABSOLUTE DIFFERENCE IN BST               LeetCode #530
 *  https://leetcode.com/problems/minimum-absolute-difference-in-bst/
 *  Stage 5 · Pattern 42 · Inorder Traversal       (same as LC 783)
 *  Run:  java E02_MinAbsDifferenceBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum |a - b| between the values of any two different nodes of a BST.
 *      [4,2,6,1,3] -> 1         [1,0,48,null,null,12,49] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    In a sorted list, the closest pair is always ADJACENT. Inorder of a BST is sorted,
 *    so compare each node with the previous inorder node only.
 *        inorder 1 2 3 4 6 -> diffs 1 1 1 2 -> 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. All pairs O(n^2).
 *    2. Inorder into an array, adjacent differences.
 *    3. Inorder with a `prev` value — no array.
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)  Space O(n)
 *  APPROACH 2 · INORDER ARRAY + ADJACENT DIFFS           Time O(n)    Space O(n)
 *  APPROACH 3 · INORDER WITH prev (best)                 Time O(n)    Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Compare every pair of values."
 *    Array: "Inorder gives sorted values; the minimum gap is between neighbours."
 *    Prev:  "Same, but I only remember the previous value during the walk."
 *
 *  EDGE CASES   two nodes; large values (differences fit in int: values ≤ 10^5).
 * ============================================================================
 */

import java.util.*;

public class E02_MinAbsDifferenceBST {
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

    static int allPairs(TreeNode root) {
        List<Integer> v = new ArrayList<>(); collect(root, v);
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < v.size(); i++) for (int j = i + 1; j < v.size(); j++) best = Math.min(best, Math.abs(v.get(i) - v.get(j)));
        return best;
    }
    static void collect(TreeNode t, List<Integer> out) { if (t == null) return; collect(t.left, out); out.add(t.val); collect(t.right, out); }

    static int viaArray(TreeNode root) {
        List<Integer> v = new ArrayList<>(); collect(root, v);
        int best = Integer.MAX_VALUE;
        for (int i = 1; i < v.size(); i++) best = Math.min(best, v.get(i) - v.get(i - 1));
        return best;
    }

    static Integer prev;
    static int best;
    static int getMinimumDifference(TreeNode root) { prev = null; best = Integer.MAX_VALUE; walk(root); return best; }
    private static void walk(TreeNode t) {
        if (t == null) return;
        walk(t.left);
        if (prev != null) best = Math.min(best, t.val - prev);
        prev = t.val;
        walk(t.right);
    }

    public static void main(String[] args) {
        check("example 1", 1, getMinimumDifference(tree(4, 2, 6, 1, 3)));
        check("example 2", 1, getMinimumDifference(tree(1, 0, 48, null, null, 12, 49)));
        Random r = new Random(57);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randBST(r, 2 + r.nextInt(25), 0, 300);
            int want = allPairs(x);
            same("array", want, viaArray(x));
            same("prev", want, getMinimumDifference(x));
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
