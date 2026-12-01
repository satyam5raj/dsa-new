/*
 * ============================================================================
 *  EASY 03 : INVERT BINARY TREE                               LeetCode #226
 *  https://leetcode.com/problems/invert-binary-tree/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java E03_InvertTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Mirror the tree: swap left and right children at every node.
 *         4                 4
 *       /   \             /   \
 *      2     7    ->     7     2
 *     / \   / \         / \   / \
 *    1   3 6   9       9   6 3   1
 *
 *  HOW TO THINK ABOUT IT
 *    invert(node): swap its children, then invert each child. Order doesn't matter
 *    (pre- or post-order both work) as long as every node gets one swap.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Build a new mirrored copy (extra O(n) memory).
 *    2. Swap in place recursively.
 *    3. BFS: pop a node, swap its children, push them (no recursion).
 *
 *  APPROACH 1 · BUILD A MIRRORED COPY                     Time O(n)  Space O(n)
 *  APPROACH 2 · IN-PLACE RECURSIVE SWAP (pattern)         Time O(n)  Space O(h)
 *  APPROACH 3 · IN-PLACE BFS SWAP                         Time O(n)  Space O(width)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy: "mirror(n) = new node with left = mirror(n.right), right = mirror(n.left)."
 *    Rec:  "Swap the two children, then invert both subtrees; return the root."
 *    BFS:  "Queue of nodes; each pop swaps its children and enqueues them."
 *
 *  EDGE CASES   empty tree; single node.
 * ============================================================================
 */

import java.util.*;

public class E03_InvertTree {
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

    static TreeNode mirrorCopy(TreeNode n) {
        if (n == null) return null;
        return new TreeNode(n.val, mirrorCopy(n.right), mirrorCopy(n.left));
    }

    static TreeNode invertTree(TreeNode root) {
        if (root == null) return null;
        TreeNode t = root.left; root.left = root.right; root.right = t;
        invertTree(root.left);
        invertTree(root.right);
        return root;
    }

    static TreeNode invertBFS(TreeNode root) {
        if (root == null) return null;
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            TreeNode t = n.left; n.left = n.right; n.right = t;
            if (n.left != null) q.add(n.left);
            if (n.right != null) q.add(n.right);
        }
        return root;
    }

    public static void main(String[] args) {
        check("example 1", List.of(4, 7, 2, 9, 6, 3, 1), level(invertTree(tree(4, 2, 7, 1, 3, 6, 9))));
        check("example 2", List.of(2, 3, 1), level(invertTree(tree(2, 1, 3))));
        check("empty", List.of(), level(invertTree(null)));
        Random r = new Random(42);
        for (int t = 0; t < 300; t++) {
            TreeNode a = randTree(r, r.nextInt(20), 0, 9);
            List<Integer> want = level(mirrorCopy(a));
            same("recursive", want, level(invertTree(copyTree(a))));
            same("bfs", want, level(invertBFS(copyTree(a))));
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
