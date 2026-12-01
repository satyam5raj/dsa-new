/*
 * ============================================================================
 *  HARD 01 : RECOVER BINARY SEARCH TREE                       LeetCode #99
 *  https://leetcode.com/problems/recover-binary-search-tree/
 *  Stage 5 · Pattern 42 · Inorder Traversal
 *  Run:  java H01_RecoverBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Exactly two nodes' VALUES were swapped by mistake. Fix the tree without changing
 *    its structure. Follow-up: O(1) space.
 *      [1,3,null,null,2] -> [3,1,null,null,2]       [3,1,4,null,null,2] -> [2,1,4,null,null,3]
 *
 *  HOW TO THINK ABOUT IT
 *    The inorder should be sorted; with two values swapped it has "drops" (prev > cur):
 *      swapped far apart:  1 [6] 3 4 5 [2] 7   -> drops at 6>3 and 5>2
 *                          first = the BIGGER of the first drop (6)
 *                          second = the SMALLER of the last drop (2)
 *      swapped adjacent:   1 2 [4][3] 5        -> one drop 4>3: first = 4, second = 3
 *    Rule: on every drop, if first is unset set first = prev; ALWAYS set second = cur.
 *    Then swap first.val and second.val.
 *
 *    Morris inorder gives the same walk with O(1) extra space.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Collect the values inorder, sort them, write them back inorder -> O(n log n).
 *    2. Inorder with prev, find the two misplaced nodes, swap -> O(n), O(h).
 *    3. Same with Morris -> O(1) space.
 *
 *  APPROACH 1 · SORT VALUES + REWRITE                    Time O(n log n)  Space O(n)
 *  APPROACH 2 · INORDER, DETECT TWO DROPS                Time O(n)        Space O(h)
 *  APPROACH 3 · MORRIS INORDER (best)                    Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only two positions are wrong; detecting the "drops" in the sorted order finds them
 *    in one pass with no array.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:   "Read the inorder values, sort, and write them back in inorder positions."
 *    Drops:  "Walking inorder, a decrease marks a misplaced value. The first decrease's left value
 *             and the last decrease's right value are the swapped pair (one decrease if adjacent).
 *             Swap their values."
 *    Morris: "The same comparisons inside a Morris traversal — visit happens when there's no left
 *             child or when I return through a thread."
 *
 *  EDGE CASES   swapped nodes adjacent in inorder; root involved; two-node tree.
 * ============================================================================
 */

import java.util.*;

public class H01_RecoverBST {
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

    static void recoverSort(TreeNode root) {
        List<TreeNode> nodes = new ArrayList<>(); in(root, nodes);
        List<Integer> vals = new ArrayList<>(); for (TreeNode n : nodes) vals.add(n.val);
        Collections.sort(vals);
        for (int i = 0; i < nodes.size(); i++) nodes.get(i).val = vals.get(i);
    }
    static void in(TreeNode t, List<TreeNode> out) { if (t == null) return; in(t.left, out); out.add(t); in(t.right, out); }

    static TreeNode first, second, prev;
    static void visit(TreeNode cur) {
        if (prev != null && prev.val > cur.val) {
            if (first == null) first = prev;                   // bigger value of the first drop
            second = cur;                                      // smaller value of the last drop
        }
        prev = cur;
    }

    static void recoverStack(TreeNode root) {
        first = second = prev = null;
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            visit(cur);
            cur = cur.right;
        }
        int t = first.val; first.val = second.val; second.val = t;
    }

    static void recoverTree(TreeNode root) {
        first = second = prev = null;
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) { visit(cur); cur = cur.right; continue; }
            TreeNode pred = cur.left;
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) { pred.right = cur; cur = cur.left; }
            else { pred.right = null; visit(cur); cur = cur.right; }
        }
        int t = first.val; first.val = second.val; second.val = t;
    }

    public static void main(String[] args) {
        TreeNode a = tree(1, 3, null, null, 2); recoverTree(a);
        check("example 1", Arrays.asList(3, 1, null, null, 2), level(a));
        TreeNode b = tree(3, 1, 4, null, null, 2); recoverTree(b);
        check("example 2", Arrays.asList(2, 1, 4, null, null, 3), level(b));
        Random r = new Random(62);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randBST(r, 2 + r.nextInt(25), 0, 100);
            List<Integer> good = level(x);
            List<TreeNode> nodes = new ArrayList<>(); in(x, nodes);
            int i = r.nextInt(nodes.size()), j = r.nextInt(nodes.size() - 1);
            if (j >= i) j++;
            int tmp = nodes.get(i).val; nodes.get(i).val = nodes.get(j).val; nodes.get(j).val = tmp;   // break it
            TreeNode c1 = copyTree(x), c2 = copyTree(x), c3 = copyTree(x);
            recoverSort(c1); recoverStack(c2); recoverTree(c3);
            same("sort", good, level(c1));
            same("stack", good, level(c2));
            same("morris", good, level(c3));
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
