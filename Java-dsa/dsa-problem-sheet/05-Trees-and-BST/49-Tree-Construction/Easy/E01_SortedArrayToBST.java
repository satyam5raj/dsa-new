/*
 * ============================================================================
 *  EASY 01 : CONVERT SORTED ARRAY TO BINARY SEARCH TREE       LeetCode #108
 *  https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java E01_SortedArrayToBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted, distinct values -> a HEIGHT-BALANCED BST.
 *      [-10,-3,0,5,9] -> [0,-3,9,-10,null,5] or [0,-10,5,null,-3,null,9] (both valid;
 *      this code picks the lower middle, giving the second)
 *
 *  HOW TO THINK ABOUT IT
 *    Inserting in order gives a chain (height n). For balance, the root must split the
 *    values evenly: take the MIDDLE as root, recurse on the two halves.
 *        [-10 -3 | 0 | 5 9]  -> root 0, left from [-10, -3], right from [5, 9]
 *
 *  APPROACH 1 · INSERT IN ORDER (wrong shape)            Time O(n^2)  height n — NOT balanced
 *  APPROACH 2 · MIDDLE AS ROOT, RECURSE ON BOUNDS (best) Time O(n)    Space O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    It meets the balance requirement by construction and touches each value once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Insert: "Plain insertion of sorted data degenerates into a linked list — this is why we
 *             need to pick roots ourselves."
 *    Middle: "build(lo, hi): mid = (lo+hi)/2 is the root; left = build(lo, mid−1), right =
 *             build(mid+1, hi). Subtree sizes differ by at most one, so it's balanced."
 *
 *  EDGE CASES   one element; two elements (either can be the root).
 * ============================================================================
 */

import java.util.*;

public class E01_SortedArrayToBST {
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

    static TreeNode insertInOrder(int[] nums) { TreeNode root = null; for (int v : nums) root = bstInsert(root, v); return root; }

    static TreeNode sortedArrayToBST(int[] nums) { return build(nums, 0, nums.length - 1); }
    private static TreeNode build(int[] a, int lo, int hi) {
        if (lo > hi) return null;
        int mid = (lo + hi) >>> 1;
        TreeNode root = new TreeNode(a[mid]);
        root.left = build(a, lo, mid - 1);
        root.right = build(a, mid + 1, hi);
        return root;
    }

    static int bal(TreeNode t) { if (t == null) return 0; int L = bal(t.left), R = bal(t.right); return (L < 0 || R < 0 || Math.abs(L - R) > 1) ? -1 : 1 + Math.max(L, R); }
    static void in(TreeNode t, List<Integer> out) { if (t == null) return; in(t.left, out); out.add(t.val); in(t.right, out); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(0, -10, 5, null, -3, null, 9), level(sortedArrayToBST(new int[]{-10, -3, 0, 5, 9})));
        check("example 2", Arrays.asList(1, null, 3), level(sortedArrayToBST(new int[]{1, 3})));
        check("insertion is a chain (height 5)", -1, bal(insertInOrder(new int[]{1, 2, 3, 4, 5})));
        Random r = new Random(106);
        for (int t = 0; t < 300; t++) {
            int[] a = r.ints(1 + r.nextInt(60), -1000, 1000).distinct().sorted().toArray();
            TreeNode x = sortedArrayToBST(a);
            List<Integer> inorder = new ArrayList<>(); in(x, inorder);
            same("inorder = input", Arrays.stream(a).boxed().toList(), inorder);
            same("balanced", true, bal(x) >= 0);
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
