/*
 * ============================================================================
 *  MEDIUM 02 : SMALLEST SUBTREE WITH ALL THE DEEPEST NODES    LeetCode #865
 *  https://leetcode.com/problems/smallest-subtree-with-all-the-deepest-nodes/
 *  Stage 5 · Pattern 45 · Tree Height and Depth       (same as LC 1123)
 *  Run:  java M02_SubtreeWithAllDeepest.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the root of the smallest subtree containing ALL the deepest nodes (= their
 *    lowest common ancestor).
 *      [3,5,1,6,2,0,8,null,null,7,4] -> node 2 (subtree [2,7,4])
 *
 *  HOW TO THINK ABOUT IT
 *    Compare the heights of the two children:
 *        equal   -> deepest nodes exist on BOTH sides -> this node is the answer
 *        left taller  -> the answer is inside the left subtree
 *        right taller -> inside the right subtree
 *
 *    Brute: at every step call height() on both children -> O(n^2) on skewed trees.
 *    One pass: postorder returns a PAIR (height, answer node for this subtree):
 *        (hl, al), (hr, ar) from children
 *        hl == hr -> (hl + 1, node)
 *        hl > hr  -> (hl + 1, al)
 *        else     -> (hr + 1, ar)
 *
 *                 3            heights: 5 -> 2, 1 -> 2  equal? no: 5's subtree height 3 vs 1's 2
 *               /   \          go into 5: children 6 (h 1) and 2 (h 2) -> into 2:
 *              5     1         children 7 (h 1) and 4 (h 1) equal -> answer 2
 *             / \   / \
 *            6   2 0   8
 *               / \
 *              7   4
 *
 *  APPROACH 1 · WALK DOWN COMPARING height() CALLS       Time O(n^2) worst  Space O(h)
 *  APPROACH 2 · POSTORDER RETURNING (height, node) (best) Time O(n)         Space O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Heights are computed once, bottom-up, together with the answer.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Walk:  "Starting at the root, move to the taller child until both children have equal height."
 *    Pair:  "Each call returns its subtree height and the LCA of its deepest nodes. Equal child
 *            heights mean this node is the LCA; otherwise pass up the taller side's answer."
 *
 *  EDGE CASES   single deepest node (answer is that leaf); root itself.
 * ============================================================================
 */

import java.util.*;

public class M02_SubtreeWithAllDeepest {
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

    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }
    static TreeNode walk(TreeNode root) {
        TreeNode cur = root;
        while (true) {
            int hl = height(cur.left), hr = height(cur.right);
            if (hl == hr) return cur;
            cur = hl > hr ? cur.left : cur.right;
        }
    }

    record Pair(int h, TreeNode node) {}
    static TreeNode subtreeWithAllDeepest(TreeNode root) { return go(root).node; }
    private static Pair go(TreeNode t) {
        if (t == null) return new Pair(0, null);
        Pair L = go(t.left), R = go(t.right);
        if (L.h == R.h) return new Pair(L.h + 1, t);
        return L.h > R.h ? new Pair(L.h + 1, L.node) : new Pair(R.h + 1, R.node);
    }

    public static void main(String[] args) {
        check("example 1", List.of(2, 7, 4), level(subtreeWithAllDeepest(tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4))));
        check("example 2", List.of(1), level(subtreeWithAllDeepest(tree(1))));
        check("example 3", List.of(2), level(subtreeWithAllDeepest(tree(0, 1, 3, null, 2))));
        Random r = new Random(84);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, 1 + r.nextInt(30), 0, 99); same("same node", walk(x), subtreeWithAllDeepest(x)); }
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
