/*
 * ============================================================================
 *  MEDIUM 02 : COUNT COMPLETE TREE NODES                      LeetCode #222
 *  https://leetcode.com/problems/count-complete-tree-nodes/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java M02_CountCompleteTreeNodes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count the nodes of a COMPLETE binary tree (every level full except possibly the
 *    last, which is filled from the left) in less than O(n).
 *      [1,2,3,4,5,6] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Measure the leftmost depth and the rightmost depth from a node:
 *      equal     -> the subtree is PERFECT: 2^h - 1 nodes, no need to look inside.
 *      different -> 1 + count(left) + count(right).
 *    In a complete tree at least one of the two children is always perfect, so only
 *    one recursive branch goes deep: O(log n) levels x O(log n) height measurement.
 *
 *              1           left height 3, right height 2 -> not perfect
 *            /   \         left child 2: heights 2, 2 -> perfect: 3 nodes
 *           2     3        right child 3: heights 2, 1 -> recurse: 1 + (6: 1) + 0
 *          / \   /         total 1 + 3 + 2 = 6
 *         4   5 6
 *
 *    Alternative: binary search on the last level — test "does leaf index k exist?" by
 *    walking down using k's bits. Also O(log^2 n).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Plain DFS count — O(n), ignores the "complete" hint.
 *    2. Perfect-subtree shortcut — O(log^2 n).
 *    3. Binary search on the last level's leaves — O(log^2 n), iterative.
 *
 *  APPROACH 1 · COUNT EVERY NODE                         Time O(n)        Space O(h)
 *  APPROACH 2 · PERFECT-SUBTREE SHORTCUT (best)          Time O(log^2 n)  Space O(log n)
 *  APPROACH 3 · BINARY SEARCH THE LAST LEVEL             Time O(log^2 n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS:     "1 + count(left) + count(right)."
 *    Perfect: "If leftmost and rightmost depths match the subtree is perfect, so 2^h − 1. Otherwise
 *              recurse; one side is always perfect, so I only descend one path: O(log² n)."
 *    BS:      "Levels above the last are full (2^h − 1 nodes). Binary search how many leaves the last
 *              level has; checking leaf k walks down following k's bits from the top."
 *
 *  EDGE CASES   empty tree; perfect tree; last level with one node.
 * ============================================================================
 */

import java.util.*;

public class M02_CountCompleteTreeNodes {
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

    static int countAll(TreeNode root) { return root == null ? 0 : 1 + countAll(root.left) + countAll(root.right); }

    static int countNodes(TreeNode root) {
        if (root == null) return 0;
        int lh = 0, rh = 0;
        for (TreeNode n = root; n != null; n = n.left) lh++;
        for (TreeNode n = root; n != null; n = n.right) rh++;
        if (lh == rh) return (1 << lh) - 1;                         // perfect subtree
        return 1 + countNodes(root.left) + countNodes(root.right);
    }

    static int countBinarySearch(TreeNode root) {
        if (root == null) return 0;
        int h = 0;                                                  // edges to the leftmost leaf
        for (TreeNode n = root.left; n != null; n = n.left) h++;
        if (h == 0) return 1;
        int lo = 0, hi = (1 << h) - 1;                              // last-level positions
        while (lo < hi) {                                           // find the last existing position
            int mid = (lo + hi + 1) >>> 1;
            if (exists(root, h, mid)) lo = mid; else hi = mid - 1;
        }
        return (1 << h) - 1 + lo + 1;
    }
    static boolean exists(TreeNode root, int h, int idx) {
        TreeNode n = root;
        for (int bit = h - 1; bit >= 0 && n != null; bit--) n = ((idx >> bit) & 1) == 0 ? n.left : n.right;
        return n != null;
    }

    static TreeNode complete(int n) { Integer[] v = new Integer[n]; for (int i = 0; i < n; i++) v[i] = i + 1; return tree(v); }

    public static void main(String[] args) {
        check("example 1", 6, countNodes(tree(1, 2, 3, 4, 5, 6)));
        check("empty", 0, countNodes(null));
        check("single", 1, countNodes(tree(1)));
        for (int n = 0; n <= 300; n++) {
            TreeNode t = complete(n);
            same("shortcut n=" + n, countAll(t), countNodes(t));
            same("binary search n=" + n, countAll(t), countBinarySearch(t));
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
