/*
 * ============================================================================
 *  MIXED 05 : ALL ELEMENTS IN TWO BINARY SEARCH TREES         LeetCode #1305
 *  https://leetcode.com/problems/all-elements-in-two-binary-search-trees/
 *  Stage 5 · Mixed Test   ->  PATTERN: Inorder + merge two sorted streams
 *  Run:  java X05_AllElementsTwoBSTs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all values from both BSTs in ascending order.
 *      [2,1,4] and [1,0,3] -> [0,1,1,2,3,4]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    BST -> inorder is sorted; two sorted sequences -> merge (as in merge sort).
 *
 *  HOW TO THINK ABOUT IT
 *    1. Collect everything and sort: O((m+n) log(m+n)).
 *    2. Inorder each tree into a list, two-pointer merge: O(m+n).
 *    3. Two lazy inorder iterators (stacks) merged on the fly: O(m+n) time, O(h1+h2)
 *       extra besides the output.
 *
 *  APPROACH 1 · COLLECT + SORT                           Time O(N log N)  Space O(N)
 *  APPROACH 2 · TWO INORDER LISTS + MERGE (pattern)      Time O(N)        Space O(N)
 *  APPROACH 3 · TWO ITERATORS MERGED LAZILY              Time O(N)        Space O(h1 + h2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Throw everything in a list and sort — ignores the BST property."
 *    Merge: "Inorder gives two sorted lists; merge them with two pointers."
 *    Iter:  "Keep a left-spine stack per tree; repeatedly pop the smaller top and push its right
 *            child's left spine."
 *
 *  EDGE CASES   one tree empty; duplicates across trees.
 * ============================================================================
 */

import java.util.*;

public class X05_AllElementsTwoBSTs {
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

    static List<Integer> viaSort(TreeNode a, TreeNode b) { List<Integer> o = new ArrayList<>(); in(a, o); in(b, o); Collections.sort(o); return o; }

    static List<Integer> viaMerge(TreeNode a, TreeNode b) {
        List<Integer> x = new ArrayList<>(), y = new ArrayList<>(), res = new ArrayList<>();
        in(a, x); in(b, y);
        int i = 0, j = 0;
        while (i < x.size() || j < y.size()) res.add(j == y.size() || (i < x.size() && x.get(i) <= y.get(j)) ? x.get(i++) : y.get(j++));
        return res;
    }

    static List<Integer> getAllElements(TreeNode root1, TreeNode root2) {
        Deque<TreeNode> s1 = new ArrayDeque<>(), s2 = new ArrayDeque<>();
        push(s1, root1); push(s2, root2);
        List<Integer> res = new ArrayList<>();
        while (!s1.isEmpty() || !s2.isEmpty()) {
            Deque<TreeNode> s = s2.isEmpty() || (!s1.isEmpty() && s1.peek().val <= s2.peek().val) ? s1 : s2;
            TreeNode n = s.pop();
            res.add(n.val);
            push(s, n.right);
        }
        return res;
    }
    static void push(Deque<TreeNode> s, TreeNode t) { for (; t != null; t = t.left) s.push(t); }

    public static void main(String[] args) {
        check("example 1", List.of(0, 1, 1, 2, 3, 4), getAllElements(tree(2, 1, 4), tree(1, 0, 3)));
        check("example 2", List.of(1, 1, 8, 8), getAllElements(tree(1, null, 8), tree(8, 1)));
        Random r = new Random(134);
        for (int t = 0; t < 300; t++) {
            TreeNode a = randBST(r, r.nextInt(20), -30, 30), b = randBST(r, r.nextInt(20), -30, 30);
            List<Integer> want = viaSort(a, b);
            same("merge", want, viaMerge(a, b));
            same("iterators", want, getAllElements(a, b));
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
