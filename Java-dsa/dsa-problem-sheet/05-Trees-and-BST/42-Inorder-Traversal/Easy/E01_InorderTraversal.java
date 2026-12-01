/*
 * ============================================================================
 *  EASY 01 : BINARY TREE INORDER TRAVERSAL                    LeetCode #94
 *  https://leetcode.com/problems/binary-tree-inorder-traversal/
 *  Stage 5 · Pattern 42 · Inorder Traversal
 *  Run:  java E01_InorderTraversal.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the inorder (left, node, right) values.   [1,null,2,3] -> [1,3,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Iterative: "go left as far as possible, pushing nodes; pop one, visit it, then move
 *    to its right child and repeat."
 *
 *        1              push 1 (no left) -> pop 1 visit -> go right to 2
 *         \             push 2, push 3 (2's left) -> pop 3 visit -> pop 2 visit
 *          2
 *         /             result 1 3 2
 *        3
 *
 *    Morris: if cur has a left subtree, find its predecessor (rightmost of left).
 *      pred.right == null -> thread it to cur, go left (we'll come back via the thread)
 *      pred.right == cur  -> came back: unthread, VISIT cur, go right
 *    No left subtree -> visit, go right.
 *    (Preorder visits on threading; inorder visits on returning.)
 *
 *  APPROACH 1 · RECURSION                               Time O(n)  Space O(h)
 *  APPROACH 2 · EXPLICIT STACK (pattern)                Time O(n)  Space O(h)
 *  APPROACH 3 · MORRIS (best space)                     Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec:    "Left, node, right."
 *    Stack:  "Push the whole left spine; pop, record, then handle the popped node's right subtree
 *             the same way."
 *    Morris: "Thread each node's predecessor back to it; following the thread means the left side
 *             is done, so I record the node, remove the thread and go right."
 *
 *  EDGE CASES   empty tree; single node; skewed trees.
 * ============================================================================
 */

import java.util.*;

public class E01_InorderTraversal {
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

    static List<Integer> inorderRec(TreeNode root) { List<Integer> out = new ArrayList<>(); rec(root, out); return out; }
    private static void rec(TreeNode t, List<Integer> out) { if (t == null) return; rec(t.left, out); out.add(t.val); rec(t.right, out); }

    static List<Integer> inorderTraversal(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !st.isEmpty()) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            out.add(cur.val);
            cur = cur.right;
        }
        return out;
    }

    static List<Integer> inorderMorris(TreeNode root) {
        List<Integer> out = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            if (cur.left == null) { out.add(cur.val); cur = cur.right; continue; }
            TreeNode pred = cur.left;
            while (pred.right != null && pred.right != cur) pred = pred.right;
            if (pred.right == null) { pred.right = cur; cur = cur.left; }          // thread, go left
            else { pred.right = null; out.add(cur.val); cur = cur.right; }       // back: visit, go right
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 3, 2), inorderTraversal(tree(1, null, 2, 3)));
        check("empty", List.of(), inorderTraversal(null));
        check("example 3", List.of(4, 2, 6, 5, 7, 1, 3, 9, 8), inorderTraversal(tree(1, 2, 3, 4, 5, null, 8, null, null, 6, 7, 9)));
        Random r = new Random(56);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(30), 0, 99);
            List<Integer> want = inorderRec(x), shape = level(x);
            same("stack", want, inorderTraversal(x));
            same("morris", want, inorderMorris(x));
            same("morris restores", shape, level(x));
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
