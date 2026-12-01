/*
 * ============================================================================
 *  EASY 01 : MAXIMUM DEPTH OF BINARY TREE                     LeetCode #104
 *  https://leetcode.com/problems/maximum-depth-of-binary-tree/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java E01_MaxDepth.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of nodes on the longest root-to-leaf path.
 *        3
 *       / \          -> 3
 *      9  20
 *         / \
 *        15  7
 *
 *  HOW TO THINK ABOUT IT
 *    depth(null) = 0, depth(node) = 1 + max(depth(left), depth(right)).
 *    Or count BFS levels. Or carry (node, depth) on an explicit stack.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    Say the recurrence, write it in 3 lines, mention the stack depth is the tree height
 *    (O(n) for a skewed tree) and offer the iterative version if recursion depth is a concern.
 *
 *  APPROACH 1 · BFS LEVEL COUNT                         Time O(n)  Space O(width)
 *  APPROACH 2 · RECURSION 1 + max (pattern)             Time O(n)  Space O(h)
 *  APPROACH 3 · ITERATIVE DFS WITH (node, depth) STACK  Time O(n)  Space O(h) — no recursion limit
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    All are O(n). Recursion is the clearest; the stack version avoids StackOverflow on
 *    100k-deep skewed trees. (There's no asymptotic win here — this problem teaches the shape.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Process the tree level by level and count levels."
 *    Rec:   "Empty tree has depth 0; otherwise one plus the deeper child."
 *    Stack: "Push (root, 1); pop, update the max, push children with depth + 1."
 *
 *  EDGE CASES   empty tree -> 0; skewed tree (depth n).
 * ============================================================================
 */

import java.util.*;

public class E01_MaxDepth {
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

    static int maxDepthBFS(TreeNode root) {
        if (root == null) return 0;
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        int levels = 0;
        while (!q.isEmpty()) {
            levels++;
            for (int k = q.size(); k > 0; k--) { TreeNode n = q.poll(); if (n.left != null) q.add(n.left); if (n.right != null) q.add(n.right); }
        }
        return levels;
    }

    static int maxDepth(TreeNode root) {
        if (root == null) return 0;
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    static int maxDepthStack(TreeNode root) {
        if (root == null) return 0;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, 1});
        int best = 0;
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0]; int d = (int) top[1];
            best = Math.max(best, d);
            if (n.left != null) st.push(new Object[]{n.left, d + 1});
            if (n.right != null) st.push(new Object[]{n.right, d + 1});
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, maxDepth(tree(3, 9, 20, null, null, 15, 7)));
        check("example 2", 2, maxDepth(tree(1, null, 2)));
        check("empty", 0, maxDepth(null));
        Random r = new Random(40);
        for (int t = 0; t < 300; t++) {
            TreeNode root = randTree(r, r.nextInt(30), 0, 9);
            int want = maxDepthBFS(root);
            same("rec", want, maxDepth(root));
            same("stack", want, maxDepthStack(root));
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
