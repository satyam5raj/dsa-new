/*
 * ============================================================================
 *  MEDIUM 02 : DELETE NODE IN A BST                           LeetCode #450
 *  https://leetcode.com/problems/delete-node-in-a-bst/
 *  Stage 5 · Pattern 50 · BST Operations
 *  Run:  java M02_DeleteNodeBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Delete the node with value key (if present) and return the root. O(h) expected.
 *      [5,3,6,2,4,null,7], key 3 -> [5,4,6,2,null,null,7]  (or [5,2,6,null,4,null,7])
 *
 *  HOW TO THINK ABOUT IT
 *    Find it (one path), then three cases:
 *      0 children -> just remove it (return null to the parent)
 *      1 child    -> replace it by that child
 *      2 children -> its INORDER SUCCESSOR (leftmost of the right subtree) is the next
 *                    larger value; copy it into the node, then delete the successor
 *                    from the right subtree (it has no left child, so that's case 0/1).
 *
 *           5                 delete 3: successor = 4 (leftmost of 3's right subtree)
 *          / \                copy 4 into 3's node, delete 4 below
 *         3   6        ->          5
 *        / \   \                  / \
 *       2   4   7                4   6
 *                               /     \
 *                              2       7
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect all values except key, rebuild a BST -> O(n).
 *    2. Recursive delete with the three cases -> O(h).
 *
 *  APPROACH 1 · REBUILD WITHOUT THE KEY                  Time O(n log n)  Space O(n)
 *  APPROACH 2 · RECURSIVE DELETE, SUCCESSOR (best)       Time O(h)        Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rebuild: "Correct but ignores the structure."
 *    Delete:  "Recurse to the key's side and reassign the child pointer. At the key: no left child
 *              -> return the right; no right -> return the left; otherwise copy the successor's
 *              value and delete the successor from the right subtree."
 *
 *  EDGE CASES   key absent; delete the root; delete from a single-node tree.
 * ============================================================================
 */

import java.util.*;

public class M02_DeleteNodeBST {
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

    static void in(TreeNode t, List<Integer> o) { if (t == null) return; in(t.left, o); o.add(t.val); in(t.right, o); }
    static TreeNode rebuild(TreeNode root, int key) {
        List<Integer> v = new ArrayList<>(); in(root, v); v.remove(Integer.valueOf(key));
        TreeNode r = null; for (int x : v) r = bstInsert(r, x); return r;
    }

    static TreeNode deleteNode(TreeNode root, int key) {
        if (root == null) return null;
        if (key < root.val) root.left = deleteNode(root.left, key);
        else if (key > root.val) root.right = deleteNode(root.right, key);
        else {
            if (root.left == null) return root.right;
            if (root.right == null) return root.left;
            TreeNode s = root.right;
            while (s.left != null) s = s.left;                     // inorder successor
            root.val = s.val;
            root.right = deleteNode(root.right, s.val);
        }
        return root;
    }

    static boolean valid(TreeNode t, long lo, long hi) { return t == null || (t.val > lo && t.val < hi && valid(t.left, lo, t.val) && valid(t.right, t.val, hi)); }
    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(5, 4, 6, 2, null, null, 7), level(deleteNode(tree(5, 3, 6, 2, 4, null, 7), 3)));
        check("example 2 (absent)", Arrays.asList(5, 3, 6, 2, 4, null, 7), level(deleteNode(tree(5, 3, 6, 2, 4, null, 7), 0)));
        check("example 3 (empty)", List.of(), level(deleteNode(null, 0)));
        Random r = new Random(116);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randBST(r, 1 + r.nextInt(30), 0, 40);
            int key = r.nextInt(41);
            int h = height(x);
            List<Integer> want = new ArrayList<>(); in(rebuild(copyTree(x), key), want);
            TreeNode got = deleteNode(copyTree(x), key);
            List<Integer> g = new ArrayList<>(); in(got, g);
            same("values", want, g);
            same("still a BST", true, valid(got, Long.MIN_VALUE, Long.MAX_VALUE));
            same("height did not grow", true, height(got) <= h);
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
