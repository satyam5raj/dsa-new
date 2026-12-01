/*
 * ============================================================================
 *  HARD 01 : VERTICAL ORDER TRAVERSAL OF A BINARY TREE        LeetCode #987
 *  https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java H01_VerticalOrderTraversal.java
 * ============================================================================
 *
 *  PROBLEM
 *    Node at (row, col): left child (row+1, col-1), right child (row+1, col+1). Return
 *    columns from leftmost to rightmost; inside a column, top to bottom; nodes at the
 *    SAME (row, col) are sorted by VALUE.
 *      [3,9,20,null,null,15,7] -> [[9],[3,15],[20],[7]]
 *      [1,2,3,4,6,5,7] -> [[4],[2],[1,5,6],[3],[7]]   (5 and 6 share (2,0): sorted)
 *
 *  HOW TO THINK ABOUT IT
 *    Each node gets a key (col, row, val). Sorting all triples gives the exact required
 *    order; then split by column.
 *
 *    BFS variant: BFS visits rows in order, so within a column nodes arrive by row
 *    automatically; only ties (same row AND col) need sorting. Bucket by column (offset
 *    by the min column) and sort small groups of the same row.
 *
 *              1 (0,0)
 *            /    \
 *       2 (1,-1)  3 (1,1)
 *       /  \      /  \
 *  4(2,-2) 6(2,0) 5(2,0) 7(2,2)      col 0: 1 (row 0), then 5, 6 (row 2, sorted by value)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. DFS collecting (col, row, val) triples, sort, group — O(n log n), simple and correct.
 *    2. BFS by rows, columns in a map, sort only equal-row groups (still O(n log n) worst,
 *       usually much less sorting).
 *
 *  APPROACH 1 · TRIPLES + GLOBAL SORT                    Time O(n log n)  Space O(n)
 *  APPROACH 2 · BFS + COLUMN BUCKETS + TIE SORTS (best)  Time O(n log w)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort: "Record (column, row, value) for every node, sort lexicographically, and cut the sorted
 *           list into columns."
 *    BFS:  "Level order gives rows in order. For each level, group nodes by column, sort each group
 *           by value, and append to that column's list. Columns are output from min to max."
 *
 *  EDGE CASES   many nodes at the same position; single node.
 * ============================================================================
 */

import java.util.*;

public class H01_VerticalOrderTraversal {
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

    static List<List<Integer>> viaSort(TreeNode root) {
        List<int[]> t = new ArrayList<>();
        collect(root, 0, 0, t);
        t.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] != b[1] ? a[1] - b[1] : a[2] - b[2]);
        List<List<Integer>> res = new ArrayList<>();
        Integer prevCol = null;
        for (int[] x : t) {
            if (prevCol == null || x[0] != prevCol) { res.add(new ArrayList<>()); prevCol = x[0]; }
            res.get(res.size() - 1).add(x[2]);
        }
        return res;
    }
    static void collect(TreeNode n, int row, int col, List<int[]> out) {
        if (n == null) return;
        out.add(new int[]{col, row, n.val});
        collect(n.left, row + 1, col - 1, out); collect(n.right, row + 1, col + 1, out);
    }

    static List<List<Integer>> verticalTraversal(TreeNode root) {
        TreeMap<Integer, List<Integer>> cols = new TreeMap<>();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        Deque<Integer> qc = new ArrayDeque<>(List.of(0));
        while (!q.isEmpty()) {
            Map<Integer, List<Integer>> rowGroups = new HashMap<>();   // this row only
            for (int s = q.size(); s > 0; s--) {
                TreeNode n = q.poll(); int c = qc.poll();
                rowGroups.computeIfAbsent(c, k -> new ArrayList<>()).add(n.val);
                if (n.left != null) { q.add(n.left); qc.add(c - 1); }
                if (n.right != null) { q.add(n.right); qc.add(c + 1); }
            }
            for (var e : rowGroups.entrySet()) {
                Collections.sort(e.getValue());                    // ties at the same (row, col)
                cols.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(e.getValue());
            }
        }
        return new ArrayList<>(cols.values());
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(9), List.of(3, 15), List.of(20), List.of(7)), verticalTraversal(tree(3, 9, 20, null, null, 15, 7)));
        check("example 2", List.of(List.of(4), List.of(2), List.of(1, 5, 6), List.of(3), List.of(7)), verticalTraversal(tree(1, 2, 3, 4, 5, 6, 7)));
        check("example 3", List.of(List.of(4), List.of(2), List.of(1, 5, 6), List.of(3), List.of(7)), verticalTraversal(tree(1, 2, 3, 4, 6, 5, 7)));
        Random r = new Random(78);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(30), 0, 9); same("random", viaSort(x), verticalTraversal(x)); }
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
