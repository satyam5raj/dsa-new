/*
 * ============================================================================
 *  MEDIUM 01 : INSERT INTO A BINARY SEARCH TREE               LeetCode #701
 *  https://leetcode.com/problems/insert-into-a-binary-search-tree/
 *  Stage 5 · Pattern 50 · BST Operations
 *  Run:  java M01_InsertBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Insert val (not present) and return the root. Any valid BST is accepted.
 *      [4,2,7,1,3], 5 -> [4,2,7,1,3,5]
 *
 *  HOW TO THINK ABOUT IT
 *    Walk down as if searching for val; the null spot where the search ends is exactly
 *    where val belongs. Attach a new leaf there. No rotations needed (the tree may become
 *    unbalanced — that's what AVL/red-black trees fix, not asked here).
 *
 *        4          5 > 4 -> right (7); 5 < 7 -> left (null) -> 7.left = 5
 *       / \
 *      2   7
 *
 *  APPROACH 1 · COLLECT VALUES + val, REBUILD BALANCED    Time O(n)  Space O(n)  (changes the shape)
 *  APPROACH 2 · RECURSIVE INSERT                          Time O(h)  Space O(h)
 *  APPROACH 3 · ITERATIVE INSERT (best)                   Time O(h)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rebuild: "Valid but wasteful — touches every node."
 *    Rec:     "If null, return a new node; otherwise insert into the correct side and reattach."
 *    Iter:    "Walk down remembering the parent; hang the new node on the side where I fell off."
 *
 *  EDGE CASES   empty tree -> new root.
 * ============================================================================
 */

import java.util.*;

public class M01_InsertBST {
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
    static TreeNode rebuild(TreeNode root, int val) {
        List<Integer> v = new ArrayList<>(); in(root, v); v.add(val); Collections.sort(v);
        return build(v, 0, v.size() - 1);
    }
    static TreeNode build(List<Integer> v, int lo, int hi) { if (lo > hi) return null; int m = (lo + hi) / 2; return new TreeNode(v.get(m), build(v, lo, m - 1), build(v, m + 1, hi)); }

    static TreeNode insertRec(TreeNode t, int val) {
        if (t == null) return new TreeNode(val);
        if (val < t.val) t.left = insertRec(t.left, val); else t.right = insertRec(t.right, val);
        return t;
    }

    static TreeNode insertIntoBST(TreeNode root, int val) {
        TreeNode node = new TreeNode(val);
        if (root == null) return node;
        TreeNode cur = root;
        while (true) {
            if (val < cur.val) { if (cur.left == null) { cur.left = node; break; } cur = cur.left; }
            else { if (cur.right == null) { cur.right = node; break; } cur = cur.right; }
        }
        return root;
    }

    static boolean valid(TreeNode t, long lo, long hi) { return t == null || (t.val > lo && t.val < hi && valid(t.left, lo, t.val) && valid(t.right, t.val, hi)); }

    public static void main(String[] args) {
        check("example 1", Arrays.asList(4, 2, 7, 1, 3, 5), level(insertIntoBST(tree(4, 2, 7, 1, 3), 5)));
        check("empty", List.of(5), level(insertIntoBST(null, 5)));
        Random r = new Random(115);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randBST(r, r.nextInt(30), 0, 50);
            List<Integer> vals = new ArrayList<>(); in(x, vals);
            int v; do v = r.nextInt(51); while (vals.contains(v));
            List<Integer> want = new ArrayList<>(); in(rebuild(x, v), want);
            TreeNode a = insertRec(copyTree(x), v), b = insertIntoBST(copyTree(x), v);
            List<Integer> ga = new ArrayList<>(), gb = new ArrayList<>(); in(a, ga); in(b, gb);
            same("rec values", want, ga);
            same("iter values", want, gb);
            same("same shape", level(a), level(b));
            same("valid", true, valid(b, Long.MIN_VALUE, Long.MAX_VALUE));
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
