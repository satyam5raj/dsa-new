/*
 * ============================================================================
 *  MIXED 06 : EVEN ODD TREE                                   LeetCode #1609
 *  https://leetcode.com/problems/even-odd-tree/
 *  Stage 5 · Mixed Test   ->  PATTERN: Level order traversal
 *  Run:  java X06_EvenOddTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Level 0, 2, 4...: all values ODD and STRICTLY INCREASING left to right.
 *    Level 1, 3, 5...: all values EVEN and STRICTLY DECREASING left to right.
 *      [1,10,4,3,null,7,9,12,8,6,null,null,2] -> true       [5,4,2,3,3,7] -> false
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Rules depend on the level's parity and on left-to-right order within a level -> BFS.
 *
 *  HOW TO THINK ABOUT IT
 *    BFS one level at a time with `prev` reset per level:
 *      even level: val odd and val > prev
 *      odd level:  val even and val < prev
 *    DFS alternative: keep lastSeen[depth] (preorder visits each level left to right).
 *
 *  APPROACH 1 · DFS WITH LAST VALUE PER DEPTH             Time O(n)  Space O(h)
 *  APPROACH 2 · BFS LEVEL BY LEVEL (pattern)              Time O(n)  Space O(width)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Preorder visits each level from left to right, so comparing with the last value seen at
 *          that depth checks the ordering."
 *    BFS: "Within each level compare each value with the previous one, checking parity and the
 *          direction for that level; return false at the first violation."
 *
 *  EDGE CASES   single node (must be odd); equal neighbours violate "strictly".
 * ============================================================================
 */

import java.util.*;

public class X06_EvenOddTree {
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

    static boolean viaDFS(TreeNode root) { return dfs(root, 0, new ArrayList<>()); }
    private static boolean dfs(TreeNode t, int d, List<Integer> last) {
        if (t == null) return true;
        boolean even = d % 2 == 0;
        if (even != (t.val % 2 == 1)) return false;                   // parity
        if (d == last.size()) last.add(t.val);
        else {
            if (even ? t.val <= last.get(d) : t.val >= last.get(d)) return false;
            last.set(d, t.val);
        }
        return dfs(t.left, d + 1, last) && dfs(t.right, d + 1, last);
    }

    static boolean isEvenOddTree(TreeNode root) {
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        for (int level = 0; !q.isEmpty(); level++) {
            boolean even = level % 2 == 0;
            int prev = even ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            for (int s = q.size(); s > 0; s--) {
                TreeNode n = q.poll();
                if (even && (n.val % 2 == 0 || n.val <= prev)) return false;
                if (!even && (n.val % 2 == 1 || n.val >= prev)) return false;
                prev = n.val;
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, isEvenOddTree(tree(1, 10, 4, 3, null, 7, 9, 12, 8, 6, null, null, 2)));
        check("example 2", false, isEvenOddTree(tree(5, 4, 2, 3, 3, 7)));
        check("example 3", false, isEvenOddTree(tree(5, 9, 1, 3, 5, 7)));
        Random r = new Random(135);
        for (int t = 0; t < 400; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(12), 1, 12);
            same("random", viaDFS(x), isEvenOddTree(x));
        }
        // build trees that satisfy the rules so "true" is exercised too
        for (int t = 0; t < 200; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(20), 0, 0);
            Deque<TreeNode> q = new ArrayDeque<>(List.of(x));
            for (int level = 0; !q.isEmpty(); level++) {
                int k = q.size(), v = level % 2 == 0 ? 1 : 1000;
                for (int i = 0; i < k; i++) {
                    TreeNode n = q.poll();
                    n.val = level % 2 == 0 ? (v += 2) : (v -= 2);
                    if (n.left != null) q.add(n.left);
                    if (n.right != null) q.add(n.right);
                }
            }
            same("valid tree", true, isEvenOddTree(x));
            same("dfs valid tree", true, viaDFS(x));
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
