/*
 * ============================================================================
 *  MEDIUM 03 : SUM ROOT TO LEAF NUMBERS                       LeetCode #129
 *  https://leetcode.com/problems/sum-root-to-leaf-numbers/
 *  Stage 5 · Pattern 47 · Path Sum Problems
 *  Run:  java M03_SumRootToLeafNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Digits 0-9 in the nodes; each root-to-leaf path is a decimal number. Sum them.
 *      [1,2,3] -> 25 (12 + 13)        [4,9,0,5,1] -> 1026 (495 + 491 + 40)
 *
 *  HOW TO THINK ABOUT IT
 *    Same as the binary version with base 10: number = number * 10 + digit, carried down.
 *
 *    (Follow-up talk: Morris traversal can reach O(1) extra space by undoing the digits of
 *    a threaded path with division by powers of 10 — mention it, rarely required.)
 *
 *  APPROACH 1 · PATH STRINGS, PARSE AT LEAVES            Time O(n · h)  Space O(n · h)
 *  APPROACH 2 · CARRY number*10 + digit (best)           Time O(n)      Space O(h)
 *  APPROACH 3 · ITERATIVE STACK OF (node, number)        Time O(n)      Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Str:   "Build the digit string for each path and parse at the leaf."
 *    Carry: "Pass the number down: times ten plus the digit; leaves return it; parents add the
 *            children's results."
 *    Stack: "Push (child, number*10 + child.val); add the number when popping a leaf."
 *
 *  EDGE CASES   zeros in the middle ("40"); single node.
 * ============================================================================
 */

import java.util.*;

public class M03_SumRootToLeafNumbers {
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

    static int viaStrings(TreeNode t) { return str(t, ""); }
    private static int str(TreeNode t, String s) {
        if (t == null) return 0;
        String p = s + t.val;
        if (t.left == null && t.right == null) return Integer.parseInt(p);
        return str(t.left, p) + str(t.right, p);
    }

    static int sumNumbers(TreeNode root) { return go(root, 0); }
    private static int go(TreeNode t, int num) {
        if (t == null) return 0;
        num = num * 10 + t.val;
        if (t.left == null && t.right == null) return num;
        return go(t.left, num) + go(t.right, num);
    }

    static int viaStack(TreeNode root) {
        int total = 0;
        Deque<int[]> nums = new ArrayDeque<>();
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root); nums.push(new int[]{root.val});
        while (!st.isEmpty()) {
            TreeNode n = st.pop(); int v = nums.pop()[0];
            if (n.left == null && n.right == null) total += v;
            if (n.right != null) { st.push(n.right); nums.push(new int[]{v * 10 + n.right.val}); }
            if (n.left != null) { st.push(n.left); nums.push(new int[]{v * 10 + n.left.val}); }
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 25, sumNumbers(tree(1, 2, 3)));
        check("example 2", 1026, sumNumbers(tree(4, 9, 0, 5, 1)));
        Random r = new Random(96);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, 1 + r.nextInt(12), 0, 9);
            while (true) { int h = height(x); if (h <= 9) break; x = randTree(r, 1 + r.nextInt(12), 0, 9); }   // keep numbers in int
            int want = viaStrings(x);
            same("carry", want, sumNumbers(x));
            same("stack", want, viaStack(x));
        }
        summary();
    }
    static int height(TreeNode t) { return t == null ? 0 : 1 + Math.max(height(t.left), height(t.right)); }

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
