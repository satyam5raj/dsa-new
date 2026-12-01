/*
 * ============================================================================
 *  EASY 03 : COUSINS IN BINARY TREE                           LeetCode #993
 *  https://leetcode.com/problems/cousins-in-binary-tree/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java E03_CousinsInBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique values. x and y are cousins if they're at the SAME DEPTH with DIFFERENT
 *    parents.
 *      [1,2,3,4], x=4, y=3 -> false (depths 2 and 1)
 *      [1,2,3,null,4,null,5], x=5, y=4 -> true
 *      [1,2,3,null,4], x=2, y=3 -> false (siblings: same parent)
 *
 *  HOW TO THINK ABOUT IT
 *    "Same depth" = same BFS level. Process one level at a time:
 *      - while expanding a node, if its two children are x and y -> siblings -> false
 *      - after the level: found both -> true; found exactly one -> false (other is deeper
 *        or shallower); none -> next level.
 *
 *  APPROACH 1 · DFS RECORDING (depth, parent) OF x AND y  Time O(n)  Space O(h)
 *  APPROACH 2 · BFS LEVEL BY LEVEL, EARLY STOP (best)     Time O(n) worst, stops at x's/y's level
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Find depth and parent of both values in one traversal; cousins iff depths equal and
 *          parents differ."
 *    BFS: "Scan level by level. A node whose children are exactly x and y means siblings. If one
 *          level contains both, they're cousins; if only one, they can't be."
 *
 *  EDGE CASES   x or y is the root (no cousin); siblings.
 * ============================================================================
 */

import java.util.*;

public class E03_CousinsInBinaryTree {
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

    static int[] info(TreeNode t, int parent, int depth, int target) {   // {depth, parentVal} or null
        if (t == null) return null;
        if (t.val == target) return new int[]{depth, parent};
        int[] l = info(t.left, t.val, depth + 1, target);
        return l != null ? l : info(t.right, t.val, depth + 1, target);
    }
    static boolean viaDFS(TreeNode root, int x, int y) {
        int[] a = info(root, -1, 0, x), b = info(root, -1, 0, y);
        return a[0] == b[0] && a[1] != b[1];
    }

    static boolean isCousins(TreeNode root, int x, int y) {
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            boolean foundX = false, foundY = false;
            for (int size = q.size(); size > 0; size--) {
                TreeNode n = q.poll();
                if (n.val == x) foundX = true;
                if (n.val == y) foundY = true;
                if (n.left != null && n.right != null &&
                    ((n.left.val == x && n.right.val == y) || (n.left.val == y && n.right.val == x))) return false;   // siblings
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            if (foundX && foundY) return true;
            if (foundX || foundY) return false;
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", false, isCousins(tree(1, 2, 3, 4), 4, 3));
        check("example 2", true, isCousins(tree(1, 2, 3, null, 4, null, 5), 5, 4));
        check("example 3", false, isCousins(tree(1, 2, 3, null, 4), 2, 3));
        Random r = new Random(73);
        for (int t = 0; t < 400; t++) {
            int n = 2 + r.nextInt(20);
            TreeNode x = randBST(r, n, 1, n);                     // unique values 1..n, random-ish shape
            int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n - 1);
            if (b >= a) b++;
            same("random", viaDFS(x, a, b), isCousins(x, a, b));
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
