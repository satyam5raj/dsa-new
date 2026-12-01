/*
 * ============================================================================
 *  MEDIUM 01 : LOWEST COMMON ANCESTOR OF A BINARY TREE        LeetCode #236
 *  https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/
 *  Stage 5 · Pattern 48 · Lowest Common Ancestor
 *  Run:  java M01_LcaBinaryTree.java
 * ============================================================================
 *
 *  PROBLEM
 *    Any binary tree (no ordering), p and q exist. Return their LCA.
 *      [3,5,1,6,2,0,8,null,null,7,4], p=5, q=1 -> 3       p=5, q=4 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Postorder "report what you found": lca(node) returns
 *        node            if node is p or q (no need to look below: if the other one is
 *                        below, node is the LCA anyway; if not, an ancestor will see it)
 *        node            if p is found in one subtree and q in the other
 *        the non-null child result otherwise (or null)
 *
 *            3        lca(5) returns 5 immediately; lca(1) returns 1
 *          /   \      at 3: both non-null -> 3
 *         5     1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Find root->p and root->q paths with DFS, compare -> O(n), 2 passes + lists.
 *    2. Parent map (BFS), then ancestors of p in a set, climb from q -> O(n).
 *    3. Single postorder -> O(n), no extra structures.
 *
 *  APPROACH 1 · TWO ROOT PATHS                           Time O(n)  Space O(n)
 *  APPROACH 2 · PARENT MAP + ANCESTOR SET                Time O(n)  Space O(n)  (iterative)
 *  APPROACH 3 · SINGLE POSTORDER (best)                  Time O(n)  Space O(h)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Paths:  "DFS to collect the path to each node; the last shared node is the LCA."
 *    Parent: "Record parents until p and q are both seen; put p's ancestors in a set; walk up from q
 *             to the first node in the set."
 *    Post:   "Return p or q when I hit it. If a node gets non-null from both children, it's the LCA;
 *             otherwise pass up whichever side found something."
 *
 *  EDGE CASES   p is the ancestor of q; p == root.
 * ============================================================================
 */

import java.util.*;

public class M01_LcaBinaryTree {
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

    static boolean pathTo(TreeNode t, TreeNode target, List<TreeNode> path) {
        if (t == null) return false;
        path.add(t);
        if (t == target || pathTo(t.left, target, path) || pathTo(t.right, target, path)) return true;
        path.remove(path.size() - 1);
        return false;
    }
    static TreeNode viaPaths(TreeNode root, TreeNode p, TreeNode q) {
        List<TreeNode> a = new ArrayList<>(), b = new ArrayList<>();
        pathTo(root, p, a); pathTo(root, q, b);
        TreeNode res = null;
        for (int i = 0; i < Math.min(a.size(), b.size()) && a.get(i) == b.get(i); i++) res = a.get(i);
        return res;
    }

    static TreeNode viaParents(TreeNode root, TreeNode p, TreeNode q) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        parent.put(root, null);
        Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!parent.containsKey(p) || !parent.containsKey(q)) {
            TreeNode n = st.pop();
            if (n.left != null) { parent.put(n.left, n); st.push(n.left); }
            if (n.right != null) { parent.put(n.right, n); st.push(n.right); }
        }
        Set<TreeNode> anc = new HashSet<>();
        for (TreeNode a = p; a != null; a = parent.get(a)) anc.add(a);
        TreeNode b = q;
        while (!anc.contains(b)) b = parent.get(b);
        return b;
    }

    static TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null || root == p || root == q) return root;
        TreeNode L = lowestCommonAncestor(root.left, p, q), R = lowestCommonAncestor(root.right, p, q);
        if (L != null && R != null) return root;
        return L != null ? L : R;
    }

    static TreeNode find(TreeNode t, int v) { if (t == null) return null; if (t.val == v) return t; TreeNode l = find(t.left, v); return l != null ? l : find(t.right, v); }

    public static void main(String[] args) {
        TreeNode root = tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        check("example 1", 3, lowestCommonAncestor(root, find(root, 5), find(root, 1)).val);
        check("example 2", 5, lowestCommonAncestor(root, find(root, 5), find(root, 4)).val);
        TreeNode two = tree(1, 2);
        check("example 3", 1, lowestCommonAncestor(two, find(two, 1), find(two, 2)).val);
        Random r = new Random(101);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(30);
            TreeNode x = randTree(r, n, 0, 0);
            List<TreeNode> all = new ArrayList<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(x));
            while (!st.isEmpty()) { TreeNode c = st.pop(); c.val = all.size(); all.add(c); if (c.left != null) st.push(c.left); if (c.right != null) st.push(c.right); }
            TreeNode p = all.get(r.nextInt(n)), q = all.get(r.nextInt(n));
            TreeNode want = viaPaths(x, p, q);
            same("parents", want, viaParents(x, p, q));
            same("postorder", want, lowestCommonAncestor(x, p, q));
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
