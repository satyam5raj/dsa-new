/*
 * ============================================================================
 *  HARD 02 : MINIMUM OPERATIONS TO SORT A BINARY TREE BY LEVEL   LeetCode #2471
 *  https://leetcode.com/problems/minimum-number-of-operations-to-sort-a-binary-tree-by-level/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java H02_MinOpsSortLevels.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique values. One operation swaps the values of two nodes ON THE SAME LEVEL.
 *    Minimum operations so every level is strictly increasing left to right.
 *      [1,4,3,7,6,8,5,null,null,null,null,9,null,10] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Levels are independent: BFS gives each level as an array; the answer is the sum of
 *    "minimum swaps to sort this array".
 *
 *    Minimum swaps to sort an array of distinct values = n - (number of CYCLES) in the
 *    permutation "position -> where its value belongs". A cycle of length L needs L - 1
 *    swaps.
 *        [7, 6, 8, 5]  sorted [5, 6, 7, 8]
 *        7 belongs at 2, 8 belongs at 3... cycles: (0 -> 2 -> 3 -> 0) length 3, (1) length 1
 *        swaps = (3 - 1) + 0 = 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. BFS + for each level greedily swap the correct value into each position
 *       (selection-sort style, searching linearly) -> O(w^2) per level.
 *    2. BFS + index map: same greedy with O(1) lookups -> O(w log w) per level (sort).
 *    3. Count cycles directly (same complexity, no mutation).
 *
 *  APPROACH 1 · SELECTION-STYLE SWAPS, LINEAR SEARCH      Time O(sum w^2)
 *  APPROACH 2 · SWAPS WITH A VALUE->INDEX MAP             Time O(n log n)
 *  APPROACH 3 · CYCLE COUNTING (best)                     Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each swap fixes at least one element and a cycle of L elements can't be fixed in
 *    fewer than L - 1 swaps, so cycles give the exact minimum without simulation.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Greedy: "For each position, if the wrong value is there, find where the right one is and swap
 *             it in — each swap fixes one position, and that's optimal."
 *    Map:    "Same, but a map from value to current index makes finding it O(1)."
 *    Cycles: "Sort a copy to know each value's target index; follow position → target index until
 *             back at the start; a cycle of length L costs L − 1 swaps."
 *
 *  EDGE CASES   already sorted levels -> 0; single node.
 * ============================================================================
 */

import java.util.*;

public class H02_MinOpsSortLevels {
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

    static List<int[]> levels(TreeNode root) {
        List<int[]> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            int[] lvl = new int[q.size()];
            for (int i = 0; i < lvl.length; i++) { TreeNode n = q.poll(); lvl[i] = n.val; if (n.left != null) q.add(n.left); if (n.right != null) q.add(n.right); }
            res.add(lvl);
        }
        return res;
    }

    static int greedyLinear(TreeNode root) {
        int ops = 0;
        for (int[] a : levels(root)) {
            int[] s = a.clone(); Arrays.sort(s);
            for (int i = 0; i < a.length; i++)
                if (a[i] != s[i]) {
                    int j = i + 1; while (a[j] != s[i]) j++;
                    int t = a[i]; a[i] = a[j]; a[j] = t; ops++;
                }
        }
        return ops;
    }

    static int greedyMap(TreeNode root) {
        int ops = 0;
        for (int[] a : levels(root)) {
            int[] s = a.clone(); Arrays.sort(s);
            Map<Integer, Integer> pos = new HashMap<>();
            for (int i = 0; i < a.length; i++) pos.put(a[i], i);
            for (int i = 0; i < a.length; i++)
                if (a[i] != s[i]) {
                    int j = pos.get(s[i]);
                    pos.put(a[i], j); pos.put(a[j], i);
                    int t = a[i]; a[i] = a[j]; a[j] = t; ops++;
                }
        }
        return ops;
    }

    static int minimumOperations(TreeNode root) {
        int ops = 0;
        for (int[] a : levels(root)) {
            int n = a.length;
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) order[i] = i;
            Arrays.sort(order, Comparator.comparingInt(i -> a[i]));  // order[k] = index of k-th smallest
            boolean[] seen = new boolean[n];
            for (int i = 0; i < n; i++) {
                if (seen[i]) continue;
                int len = 0;
                for (int j = i; !seen[j]; j = order[j]) { seen[j] = true; len++; }
                ops += len - 1;
            }
        }
        return ops;
    }

    public static void main(String[] args) {
        check("example 1", 3, minimumOperations(tree(1, 4, 3, 7, 6, 8, 5, null, null, null, null, 9, null, 10)));
        check("example 2", 3, minimumOperations(tree(1, 3, 2, 7, 6, 5, 4)));
        check("example 3", 0, minimumOperations(tree(1, 2, 3, 4, 5, 6)));
        Random r = new Random(79);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(40);
            TreeNode x = randTree(r, n, 0, 0);
            List<Integer> vals = new ArrayList<>(); for (int i = 1; i <= n; i++) vals.add(i);
            Collections.shuffle(vals, r);
            Deque<TreeNode> st = new ArrayDeque<>(List.of(x)); int k = 0;
            while (!st.isEmpty()) { TreeNode c = st.pop(); c.val = vals.get(k++); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            int want = greedyLinear(x);
            same("map", want, greedyMap(x));
            same("cycles", want, minimumOperations(x));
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
