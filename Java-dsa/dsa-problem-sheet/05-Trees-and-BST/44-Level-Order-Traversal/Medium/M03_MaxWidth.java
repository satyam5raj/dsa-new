/*
 * ============================================================================
 *  MEDIUM 03 : MAXIMUM WIDTH OF BINARY TREE                   LeetCode #662
 *  https://leetcode.com/problems/maximum-width-of-binary-tree/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java M03_MaxWidth.java
 * ============================================================================
 *
 *  PROBLEM
 *    Width of a level = distance between its leftmost and rightmost non-null nodes,
 *    COUNTING the null positions between them (as if the tree were complete).
 *    Return the max width.
 *      [1,3,2,5,3,null,9] -> 4        [1,3,2,5,null,null,9,6,null,7] -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Number positions like a heap: root = 0, left = 2i, right = 2i + 1.
 *    Width of a level = lastPos - firstPos + 1.
 *          1            pos 0
 *         / \
 *        3   2          pos 0, 1
 *       /     \
 *      5       9        pos 0 and 3 -> width 4
 *
 *    Danger: on a 3000-deep chain positions reach 2^3000. Fix: RENORMALISE each level
 *    by subtracting the level's first position before computing children. Positions
 *    within a level then fit easily (the width answer fits in 32 bits per the problem).
 *
 *    Brute: physically materialise the level including nulls (queue of nodes WITH null
 *    placeholders, trimmed at both ends) -> the number of placeholders can explode.
 *
 *  APPROACH 1 · BFS WITH NULL PLACEHOLDERS (trimmed)     Time O(sum of level widths) — exponential worst
 *  APPROACH 2 · BFS WITH HEAP INDICES, RENORMALISED      Time O(n)  Space O(width) (best)
 *  APPROACH 3 · DFS STORING THE FIRST INDEX PER DEPTH    Time O(n)  Space O(h)  (needs big-index care)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Nulls:   "Keep nulls in the queue between real nodes so the level length is the width."
 *    Indices: "Store (node, index) in the BFS queue; children get 2i and 2i+1. Width is last − first
 *              + 1. Subtract the level's first index from each index so numbers stay small."
 *    DFS:     "Record the first index seen at each depth; at every node compute index − first + 1."
 *
 *  EDGE CASES   single node -> 1; deep chains (index overflow without renormalising).
 * ============================================================================
 */

import java.util.*;

public class M03_MaxWidth {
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

    static int viaPlaceholders(TreeNode root) {
        List<TreeNode> level = new ArrayList<>(List.of(root));
        int best = 0;
        while (!level.isEmpty()) {
            best = Math.max(best, level.size());
            List<TreeNode> next = new ArrayList<>();
            for (TreeNode n : level) {
                next.add(n == null ? null : n.left);
                next.add(n == null ? null : n.right);
            }
            int a = 0, b = next.size() - 1;
            while (a <= b && next.get(a) == null) a++;
            while (b >= a && next.get(b) == null) b--;
            level = a > b ? new ArrayList<>() : new ArrayList<>(next.subList(a, b + 1));
        }
        return best;
    }

    static int widthOfBinaryTree(TreeNode root) {
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        Deque<Long> idx = new ArrayDeque<>(List.of(0L));
        long best = 0;
        while (!q.isEmpty()) {
            int size = q.size();
            long first = idx.peek(), last = first;
            for (int i = 0; i < size; i++) {
                TreeNode n = q.poll();
                long p = idx.poll() - first;                      // renormalise
                last = p;
                if (n.left != null) { q.add(n.left); idx.add(2 * p); }
                if (n.right != null) { q.add(n.right); idx.add(2 * p + 1); }
            }
            best = Math.max(best, last + 1);
        }
        return (int) best;
    }

    public static void main(String[] args) {
        check("example 1", 4, widthOfBinaryTree(tree(1, 3, 2, 5, 3, null, 9)));
        check("example 2", 7, widthOfBinaryTree(tree(1, 3, 2, 5, null, null, 9, 6, null, 7)));
        check("example 3", 2, widthOfBinaryTree(tree(1, 3, 2, 5)));
        TreeNode zig = new TreeNode(0), cur = zig;                // 3000-deep zigzag chain: indices would overflow
        for (int i = 0; i < 3000; i++) { TreeNode c = new TreeNode(0); if (i % 2 == 0) cur.left = c; else cur.right = c; cur = c; }
        check("deep chain", 1, widthOfBinaryTree(zig));
        Random r = new Random(76);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(14), 0, 9); same("random", viaPlaceholders(x), widthOfBinaryTree(x)); }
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
