/*
 * ============================================================================
 *  EASY 02 : TWO SUM IV - INPUT IS A BST                      LeetCode #653
 *  https://leetcode.com/problems/two-sum-iv-input-is-a-bst/
 *  Stage 5 · Pattern 50 · BST Operations
 *  Run:  java E02_TwoSumBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    Are there two DIFFERENT nodes whose values add up to k?
 *      [5,3,6,2,4,null,7], k 9 -> true       k 28 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Any tree: traverse with a HashSet of seen values (classic Two Sum) -> O(n) space.
 *    BST: inorder is sorted -> two pointers. Materialising the array costs O(n) space;
 *    instead run TWO lazy iterators: ascending (left spine stack) and descending (right
 *    spine stack). Move them like two pointers until they meet.
 *        sorted 2 3 4 5 6 7, k 9: 2+7=9 ✓
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)  Space O(n)
 *  APPROACH 2 · HASH SET DURING TRAVERSAL                Time O(n)    Space O(n)
 *  APPROACH 3 · INORDER ARRAY + TWO POINTERS             Time O(n)    Space O(n)
 *  APPROACH 4 · TWO BST ITERATORS (best space)           Time O(n)    Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:    "Walk the tree; if k − val was seen, done; otherwise add val."
 *    Array:  "Inorder gives sorted values; move two pointers inward."
 *    Iters:  "Same two pointers, but each pointer is a BST iterator with its own stack: one yields
 *             ascending values, one descending. Stop when they meet."
 *
 *  EDGE CASES   k = 2·val with a single such node (must be two different nodes); single node.
 * ============================================================================
 */

import java.util.*;

public class E02_TwoSumBST {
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

    static boolean allPairs(TreeNode root, int k) {
        List<Integer> v = new ArrayList<>(); in(root, v);
        for (int i = 0; i < v.size(); i++) for (int j = i + 1; j < v.size(); j++) if (v.get(i) + v.get(j) == k) return true;
        return false;
    }

    static boolean viaSet(TreeNode t, int k, Set<Integer> seen) {
        if (t == null) return false;
        if (seen.contains(k - t.val)) return true;
        seen.add(t.val);
        return viaSet(t.left, k, seen) || viaSet(t.right, k, seen);
    }

    static boolean viaArray(TreeNode root, int k) {
        List<Integer> v = new ArrayList<>(); in(root, v);
        for (int i = 0, j = v.size() - 1; i < j; ) { int s = v.get(i) + v.get(j); if (s == k) return true; if (s < k) i++; else j--; }
        return false;
    }

    static boolean findTarget(TreeNode root, int k) {
        Deque<TreeNode> lo = new ArrayDeque<>(), hi = new ArrayDeque<>();
        for (TreeNode n = root; n != null; n = n.left) lo.push(n);
        for (TreeNode n = root; n != null; n = n.right) hi.push(n);
        while (!lo.isEmpty() && !hi.isEmpty() && lo.peek() != hi.peek()) {
            int s = lo.peek().val + hi.peek().val;
            if (s == k) return true;
            if (s < k) { TreeNode n = lo.pop(); for (n = n.right; n != null; n = n.left) lo.push(n); }     // next larger
            else { TreeNode n = hi.pop(); for (n = n.left; n != null; n = n.right) hi.push(n); }          // next smaller
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", true, findTarget(tree(5, 3, 6, 2, 4, null, 7), 9));
        check("example 2", false, findTarget(tree(5, 3, 6, 2, 4, null, 7), 28));
        check("same node twice", false, findTarget(tree(1), 2));
        Random r = new Random(114);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randBST(r, 1 + r.nextInt(25), -20, 20);
            int k = r.nextInt(61) - 30;
            boolean want = allPairs(x, k);
            same("set", want, viaSet(x, k, new HashSet<>()));
            same("array", want, viaArray(x, k));
            same("iterators", want, findTarget(x, k));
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
