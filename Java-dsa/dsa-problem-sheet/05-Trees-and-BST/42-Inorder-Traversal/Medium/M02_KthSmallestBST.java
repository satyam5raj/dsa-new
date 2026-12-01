/*
 * ============================================================================
 *  MEDIUM 02 : KTH SMALLEST ELEMENT IN A BST                  LeetCode #230
 *  https://leetcode.com/problems/kth-smallest-element-in-a-bst/
 *  Stage 5 · Pattern 42 · Inorder Traversal
 *  Run:  java M02_KthSmallestBST.java
 * ============================================================================
 *
 *  PROBLEM
 *    k-th smallest value (1-indexed) in a BST. Follow-up: the BST is modified often and
 *    you need kthSmallest often.
 *      [3,1,4,null,2], k=1 -> 1        [5,3,6,2,4,null,null,1], k=3 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Inorder = sorted -> the k-th visited node is the answer. Stop there.
 *
 *    Follow-up: store size(subtree) in each node. At a node with L = size(left):
 *        k <= L      -> go left
 *        k == L + 1  -> this node
 *        else        -> go right with k - L - 1
 *    O(h) per query, and insert/delete just update sizes along the path.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Full inorder into a list, return list[k-1] — O(n).
 *    2. Iterative inorder that stops at the k-th pop — O(h + k).
 *    3. Augmented sizes for many queries — O(h) each.
 *
 *  APPROACH 1 · FULL INORDER LIST                        Time O(n)      Space O(n)
 *  APPROACH 2 · EARLY-STOP ITERATIVE INORDER (best once) Time O(h + k)  Space O(h)
 *  APPROACH 3 · SUBTREE SIZES (best for many queries)    Time O(h) per query after O(n) setup
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:  "Inorder is sorted, so take index k − 1."
 *    Stop:  "Same walk with a stack; decrement k on each pop and return when it hits zero."
 *    Sizes: "With subtree sizes I can binary-search down the tree: compare k to the left size."
 *
 *  EDGE CASES   k = 1 (leftmost); k = n (rightmost).
 * ============================================================================
 */

import java.util.*;

public class M02_KthSmallestBST {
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

    static int byList(TreeNode root, int k) { List<Integer> v = new ArrayList<>(); in(root, v); return v.get(k - 1); }
    static void in(TreeNode t, List<Integer> out) { if (t == null) return; in(t.left, out); out.add(t.val); in(t.right, out); }

    static int kthSmallest(TreeNode root, int k) {
        Deque<TreeNode> st = new ArrayDeque<>();
        TreeNode cur = root;
        while (true) {
            while (cur != null) { st.push(cur); cur = cur.left; }
            cur = st.pop();
            if (--k == 0) return cur.val;
            cur = cur.right;
        }
    }

    // follow-up: size-augmented lookup (sizes cached in a map for the demo)
    static Map<TreeNode, Integer> sizes = new HashMap<>();
    static int computeSizes(TreeNode t) { if (t == null) return 0; int s = 1 + computeSizes(t.left) + computeSizes(t.right); sizes.put(t, s); return s; }
    static int kthBySize(TreeNode root, int k) {
        TreeNode cur = root;
        while (true) {
            int L = cur.left == null ? 0 : sizes.get(cur.left);
            if (k <= L) cur = cur.left;
            else if (k == L + 1) return cur.val;
            else { k -= L + 1; cur = cur.right; }
        }
    }

    public static void main(String[] args) {
        check("example 1", 1, kthSmallest(tree(3, 1, 4, null, 2), 1));
        check("example 2", 3, kthSmallest(tree(5, 3, 6, 2, 4, null, null, 1), 3));
        Random r = new Random(60);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(30);
            TreeNode x = randBST(r, n, 0, 100);
            sizes.clear(); computeSizes(x);
            for (int k = 1; k <= n; k++) {
                int want = byList(x, k);
                same("stop k=" + k, want, kthSmallest(x, k));
                same("size k=" + k, want, kthBySize(x, k));
            }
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
