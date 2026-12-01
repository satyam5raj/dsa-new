/*
 * ============================================================================
 *  HARD 01 : MAXIMUM SUM BST IN BINARY TREE                   LeetCode #1373
 *  https://leetcode.com/problems/maximum-sum-bst-in-binary-tree/
 *  Stage 5 · Pattern 50 · BST Operations
 *  Run:  java H01_MaxSumBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Any binary tree. Among all subtrees that are valid BSTs, return the maximum sum of
 *    keys (at least 0 — the empty subtree counts). Values can be negative.
 *      [1,4,3,2,4,2,5,null,null,null,null,null,null,4,6] -> 20   (subtree rooted at 3)
 *      [4,3,null,1,2] -> 2        [-4,-2,-5] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: for every node, validate its subtree (O(size)) and sum it -> O(n^2).
 *
 *    Postorder returning a summary of each subtree:
 *        (isBST, min, max, sum)
 *    node's subtree is a BST iff both children are BSTs and
 *        left.max < node.val < right.min
 *    Then min = min(left.min, val), max = max(right.max, val), sum = left + right + val.
 *    Empty subtree: (true, +inf, -inf, 0) so the comparisons always pass.
 *
 *            1               subtree at 3: left 2 (BST), right 5 with 4, 6 (BST)
 *          /   \             2 < 3 < 4 -> BST, sum 2+3+5+4+6 = 20
 *         4     3            root 1: left subtree (4,2,4) is not a BST -> root isn't
 *        / \   / \
 *       2   4 2   5
 *                / \
 *               4   6
 *
 *  APPROACH 1 · VALIDATE + SUM EVERY SUBTREE              Time O(n^2)  Space O(h)
 *  APPROACH 2 · POSTORDER (isBST, min, max, sum) (best)   Time O(n)    Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Validity of a subtree only needs its children's validity plus their min/max, so
 *    every subtree is checked in O(1) from information computed once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each node, run the BST validation with bounds over its subtree and sum it."
 *    Post:  "Each call returns whether its subtree is a BST, its min, max and sum. A node forms a
 *            BST when both children do and left max < val < right min; then update the global best
 *            with the sum. Use ±infinity for empty subtrees."
 *
 *  EDGE CASES   all negative -> 0; duplicates break BST-ness.
 * ============================================================================
 */

import java.util.*;

public class H01_MaxSumBST {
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

    static boolean valid(TreeNode t, long lo, long hi) { return t == null || (t.val > lo && t.val < hi && valid(t.left, lo, t.val) && valid(t.right, t.val, hi)); }
    static int sum(TreeNode t) { return t == null ? 0 : t.val + sum(t.left) + sum(t.right); }
    static int brute(TreeNode t) {
        if (t == null) return 0;
        int here = valid(t, Long.MIN_VALUE, Long.MAX_VALUE) ? sum(t) : 0;
        return Math.max(here, Math.max(brute(t.left), brute(t.right)));
    }

    static int best;
    static int maxSumBST(TreeNode root) { best = 0; post(root); return best; }
    private static long[] post(TreeNode t) {                        // {isBST(1/0), min, max, sum}
        if (t == null) return new long[]{1, Long.MAX_VALUE, Long.MIN_VALUE, 0};
        long[] L = post(t.left), R = post(t.right);
        if (L[0] == 1 && R[0] == 1 && L[2] < t.val && t.val < R[1]) {
            long s = L[3] + R[3] + t.val;
            best = (int) Math.max(best, s);
            return new long[]{1, Math.min(L[1], t.val), Math.max(R[2], t.val), s};
        }
        return new long[]{0, 0, 0, 0};                             // not a BST: ancestors can't be either
    }

    public static void main(String[] args) {
        check("example 1", 20, maxSumBST(tree(1, 4, 3, 2, 4, 2, 5, null, null, null, null, null, null, 4, 6)));
        check("example 2", 2, maxSumBST(tree(4, 3, null, 1, 2)));
        check("example 3", 0, maxSumBST(tree(-4, -2, -5)));
        Random r = new Random(119);
        for (int t = 0; t < 400; t++) {
            TreeNode x = r.nextBoolean() ? randBST(r, 1 + r.nextInt(20), -10, 10) : randTree(r, 1 + r.nextInt(15), -6, 6);
            if (r.nextInt(3) == 0 && x.left != null) x.left.val += r.nextInt(7) - 3;
            same("random", brute(x), maxSumBST(x));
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
