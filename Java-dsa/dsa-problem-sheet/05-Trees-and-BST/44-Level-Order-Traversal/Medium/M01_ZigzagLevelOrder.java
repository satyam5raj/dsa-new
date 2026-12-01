/*
 * ============================================================================
 *  MEDIUM 01 : BINARY TREE ZIGZAG LEVEL ORDER TRAVERSAL       LeetCode #103
 *  https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java M01_ZigzagLevelOrder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Level order, but alternate direction: left->right, right->left, ...
 *      [3,9,20,null,null,15,7] -> [[3],[20,9],[15,7]]
 *
 *  HOW TO THINK ABOUT IT
 *    Keep the BFS exactly as usual (children always enqueued left then right) and only
 *    change how values are WRITTEN: on reversed levels, insert at the front of the level
 *    list (a LinkedList / deque) instead of the back.
 *
 *  APPROACH 1 · LEVEL ORDER, THEN REVERSE ODD LEVELS     Time O(n)  Space O(n)  (two passes)
 *  APPROACH 2 · addFirst / addLast PER LEVEL (best)      Time O(n)  Space O(width)
 *  APPROACH 3 · TWO STACKS (alternate push order)        Time O(n)  Space O(width)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Reverse: "Normal level order; reverse every other level at the end."
 *    Deque:   "Same BFS; a flag decides whether each value goes to the front or back of the level."
 *    Stacks:  "Pop from one stack and push children onto the other — left-then-right on even
 *              levels, right-then-left on odd — so the next level comes out reversed."
 *
 *  EDGE CASES   empty tree; single node.
 * ============================================================================
 */

import java.util.*;

public class M01_ZigzagLevelOrder {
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

    static List<List<Integer>> viaReverse(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        while (!q.isEmpty()) {
            List<Integer> lvl = new ArrayList<>();
            for (int s = q.size(); s > 0; s--) { TreeNode n = q.poll(); lvl.add(n.val); if (n.left != null) q.add(n.left); if (n.right != null) q.add(n.right); }
            res.add(lvl);
        }
        for (int i = 1; i < res.size(); i += 2) Collections.reverse(res.get(i));
        return res;
    }

    static List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        if (root != null) q.add(root);
        boolean leftToRight = true;
        while (!q.isEmpty()) {
            LinkedList<Integer> lvl = new LinkedList<>();
            for (int s = q.size(); s > 0; s--) {
                TreeNode n = q.poll();
                if (leftToRight) lvl.addLast(n.val); else lvl.addFirst(n.val);
                if (n.left != null) q.add(n.left);
                if (n.right != null) q.add(n.right);
            }
            res.add(lvl);
            leftToRight = !leftToRight;
        }
        return res;
    }

    static List<List<Integer>> twoStacks(TreeNode root) {
        List<List<Integer>> res = new ArrayList<>();
        if (root == null) return res;
        Deque<TreeNode> cur = new ArrayDeque<>(), next = new ArrayDeque<>();
        cur.push(root);
        boolean ltr = true;
        while (!cur.isEmpty()) {
            List<Integer> lvl = new ArrayList<>();
            while (!cur.isEmpty()) {
                TreeNode n = cur.pop();
                lvl.add(n.val);
                TreeNode first = ltr ? n.left : n.right, second = ltr ? n.right : n.left;
                if (first != null) next.push(first);
                if (second != null) next.push(second);
            }
            res.add(lvl);
            Deque<TreeNode> t = cur; cur = next; next = t;
            ltr = !ltr;
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(3), List.of(20, 9), List.of(15, 7)), zigzagLevelOrder(tree(3, 9, 20, null, null, 15, 7)));
        check("empty", List.of(), zigzagLevelOrder(null));
        Random r = new Random(74);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(30), 0, 99);
            List<List<Integer>> want = viaReverse(x);
            same("deque", want, zigzagLevelOrder(x));
            same("two stacks", want, twoStacks(x));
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
