/*
 * ============================================================================
 *  MEDIUM 03 : BINARY SEARCH TREE ITERATOR                    LeetCode #173
 *  https://leetcode.com/problems/binary-search-tree-iterator/
 *  Stage 5 · Pattern 42 · Inorder Traversal
 *  Run:  java M03_BSTIterator.java
 * ============================================================================
 *
 *  PROBLEM
 *    Iterator over a BST in ascending order: next() and hasNext() in average O(1)
 *    time and O(h) memory.
 *      [7,3,15,null,null,9,20]: next 3, next 7, hasNext true, next 9, next 15, next 20, hasNext false
 *
 *  HOW TO THINK ABOUT IT
 *    Take the iterative inorder loop and PAUSE it after each pop. The stack holds the
 *    "left spine" of what's still unvisited.
 *        constructor: push 7, 3 (left spine)                    stack [7, 3]
 *        next(): pop 3 -> 3 has no right                        returns 3, stack [7]
 *        next(): pop 7 -> push 7.right's left spine: 15, 9      returns 7, stack [15, 9]
 *    Each node is pushed and popped exactly once -> n operations over n calls = O(1)
 *    amortised.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Flatten the whole inorder into a list in the constructor — O(1) next but O(n)
 *       memory.
 *    2. Lazy stack of the left spine — O(h) memory, amortised O(1).
 *
 *  APPROACH 1 · PRECOMPUTED LIST                        next O(1), memory O(n)
 *  APPROACH 2 · LAZY LEFT-SPINE STACK (best)            next O(1) amortised, memory O(h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Memory is the height, not the size; and if the caller stops early, the rest of the
 *    tree is never touched.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "Do a full inorder up front and walk an index."
 *    Lazy: "Keep the stack from the iterative inorder. next() pops the top (the smallest unvisited),
 *           then pushes the left spine of its right child. hasNext() is 'stack not empty'. Every
 *           node is pushed once, so n calls cost O(n) total."
 *
 *  EDGE CASES   single node; right-skewed tree (stack size 1).
 * ============================================================================
 */

import java.util.*;

public class M03_BSTIterator {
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

    static class ListIterator {
        private final List<Integer> vals = new ArrayList<>();
        private int i = 0;
        ListIterator(TreeNode root) { fill(root); }
        private void fill(TreeNode t) { if (t == null) return; fill(t.left); vals.add(t.val); fill(t.right); }
        int next() { return vals.get(i++); }
        boolean hasNext() { return i < vals.size(); }
    }

    static class BSTIterator {
        private final Deque<TreeNode> st = new ArrayDeque<>();
        int maxStack = 0;                                         // for the memory check in the tests
        BSTIterator(TreeNode root) { pushLeft(root); }
        private void pushLeft(TreeNode t) { for (; t != null; t = t.left) st.push(t); maxStack = Math.max(maxStack, st.size()); }
        int next() {
            TreeNode n = st.pop();
            pushLeft(n.right);
            return n.val;
        }
        boolean hasNext() { return !st.isEmpty(); }
    }

    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }

    public static void main(String[] args) {
        BSTIterator it = new BSTIterator(tree(7, 3, 15, null, null, 9, 20));
        List<Object> got = new ArrayList<>();
        got.add(it.next()); got.add(it.next()); got.add(it.hasNext()); got.add(it.next()); got.add(it.hasNext());
        got.add(it.next()); got.add(it.hasNext()); got.add(it.next()); got.add(it.hasNext());
        check("example", List.of(3, 7, true, 9, true, 15, true, 20, false), got);
        Random r = new Random(61);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randBST(r, 1 + r.nextInt(40), 0, 200);
            ListIterator a = new ListIterator(x);
            BSTIterator b = new BSTIterator(x);
            List<Integer> la = new ArrayList<>(), lb = new ArrayList<>();
            while (a.hasNext()) la.add(a.next());
            while (b.hasNext()) lb.add(b.next());
            same("order", la, lb);
            same("stack <= height", true, b.maxStack <= height(x));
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
