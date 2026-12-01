/*
 * ============================================================================
 *  HARD 02 : RECOVER A TREE FROM PREORDER TRAVERSAL  (revisited as construction)  #1028
 *  https://leetcode.com/problems/recover-a-tree-from-preorder-traversal/
 *  Stage 5 · Pattern 49 · Tree Construction
 *  Run:  java H02_RecoverTreeFromPreorder.java
 *  Full write-up (pairs + recursion vs one-pass path stack):
 *    05-Trees-and-BST/41-Preorder-Traversal/Hard/H01_RecoverTreeFromPreorder.java
 * ============================================================================
 *
 *  WHY IT'S A CONSTRUCTION PROBLEM
 *    Every construction problem answers "where does a node attach?". Here the dash
 *    count gives the depth, and in preorder the parent of a depth-d node is the most
 *    recent node of depth d-1. An array `lastAtDepth[d]` answers that in O(1) — even
 *    simpler than a stack:
 *        node at depth d:  parent = lastAtDepth[d-1]; attach left if free, else right;
 *                          lastAtDepth[d] = node
 *
 *  APPROACH 1 · PATH STACK (in the full write-up)        Time O(n)  Space O(h)
 *  APPROACH 2 · lastAtDepth ARRAY                        Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Parse (depth, value). In preorder, a node's parent is the latest node one level up, so I keep
 *     the latest node per depth and attach to it — left first, right second."
 * ============================================================================
 */

import java.util.*;

public class H02_RecoverTreeFromPreorder {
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

    static TreeNode viaStack(String s) {
        Deque<TreeNode> path = new ArrayDeque<>();
        for (int i = 0; i < s.length(); ) {
            int d = 0; while (s.charAt(i) == '-') { d++; i++; }
            int v = 0; while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            TreeNode node = new TreeNode(v);
            while (path.size() > d) path.pop();
            if (!path.isEmpty()) { TreeNode p = path.peek(); if (p.left == null) p.left = node; else p.right = node; }
            path.push(node);
        }
        return path.peekLast();
    }

    static TreeNode recoverFromPreorder(String s) {
        List<TreeNode> lastAtDepth = new ArrayList<>();
        for (int i = 0; i < s.length(); ) {
            int d = 0; while (s.charAt(i) == '-') { d++; i++; }
            int v = 0; while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            TreeNode node = new TreeNode(v);
            if (d > 0) { TreeNode p = lastAtDepth.get(d - 1); if (p.left == null) p.left = node; else p.right = node; }
            if (d == lastAtDepth.size()) lastAtDepth.add(node); else lastAtDepth.set(d, node);
        }
        return lastAtDepth.get(0);
    }

    static void encode(TreeNode t, int d, StringBuilder sb) { if (t == null) return; sb.append("-".repeat(d)).append(t.val); encode(t.left, d + 1, sb); encode(t.right, d + 1, sb); }
    static void fix(TreeNode t) { if (t == null) return; if (t.left == null && t.right != null) { t.left = t.right; t.right = null; } fix(t.left); fix(t.right); }

    public static void main(String[] args) {
        check("example 1", List.of(1, 2, 5, 3, 4, 6, 7), level(recoverFromPreorder("1-2--3--4-5--6--7")));
        check("example 3", Arrays.asList(1, 401, null, 349, 88, 90), level(recoverFromPreorder("1-401--349---90--88")));
        Random r = new Random(112);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(30), 1, 999); fix(x);
            StringBuilder sb = new StringBuilder(); encode(x, 0, sb);
            same("random", level(viaStack(sb.toString())), level(recoverFromPreorder(sb.toString())));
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
