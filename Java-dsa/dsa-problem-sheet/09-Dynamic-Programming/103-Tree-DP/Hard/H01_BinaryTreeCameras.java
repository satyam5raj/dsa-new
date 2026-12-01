/*
 * ============================================================================
 *  HARD 01 : BINARY TREE CAMERAS  (revisited as tree DP)      LeetCode #968
 *  https://leetcode.com/problems/binary-tree-cameras/
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java H01_BinaryTreeCameras.java
 *  Full write-up (greedy states): 05-Trees-and-BST/43-Postorder-Traversal/Hard/H02_BinaryTreeCameras.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    A camera covers its node, parent and children. Minimum cameras to cover every node.
 *    Tree DP with three states per node (costs for its subtree):
 *        a = node HAS a camera                         = 1 + Σ min(a_c, b_c, c_c)
 *        b = node has NO camera but IS covered (by a child) = Σ min(a_c, b_c) with at least one child = a
 *        c = node NOT covered yet (parent must cover it)    = Σ b_c   (children covered, no camera)
 *    Answer = min(a_root, b_root). (The greedy in the original file is equivalent and O(n) too.)
 *      [0,0,null,0,0] -> 1      [0,0,null,0,null,0,null,null,0] -> 2
 *
 *  APPROACH 1 · TRY ALL CAMERA SUBSETS                   Time O(2^n · n)
 *  APPROACH 2 · 3-STATE TREE DP                          Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each node is in one of three situations: it has a camera, it's watched by a child, or it relies on
 *     its parent. I compute the cheapest cost of each for every subtree bottom-up."
 * ============================================================================
 */

import java.util.*;

public class H01_BinaryTreeCameras {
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

    static int brute(TreeNode root) {
        List<TreeNode> nodes = new ArrayList<>(); Map<TreeNode, TreeNode> par = new HashMap<>(); Deque<TreeNode> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) { TreeNode x = st.pop(); nodes.add(x); for (TreeNode c : new TreeNode[]{x.left, x.right}) if (c != null) { par.put(c, x); st.push(c); } }
        int n = nodes.size(), best = n;
        for (int m = 0; m < 1 << n; m++) {
            if (Integer.bitCount(m) >= best) continue;
            Set<TreeNode> cam = new HashSet<>(); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) cam.add(nodes.get(i));
            boolean ok = true;
            for (TreeNode x : nodes) if (!(cam.contains(x) || cam.contains(par.get(x)) || cam.contains(x.left) || cam.contains(x.right))) { ok = false; break; }
            if (ok) best = Integer.bitCount(m);
        }
        return best;
    }

    static final int INF = 1 << 20;
    static int minCameraCover(TreeNode root) { int[] s = dfs(root); return Math.min(s[0], s[1]); }
    private static int[] dfs(TreeNode t) {                          // {hasCamera, coveredNoCamera, notCovered}
        if (t == null) return new int[]{INF, 0, INF};               // null: "covered", never needs or offers a camera
        int[] l = dfs(t.left), r = dfs(t.right);
        int a = 1 + min3(l) + min3(r);
        int b = Math.min(l[0] + Math.min(r[0], r[1]), r[0] + Math.min(l[0], l[1]));
        int c = l[1] + r[1];
        return new int[]{a, Math.min(b, INF), Math.min(c, INF)};
    }
    private static int min3(int[] s) { return Math.min(s[0], Math.min(s[1], s[2])); }

    public static void main(String[] args) {
        check("example 1", 1, minCameraCover(tree(0, 0, null, 0, 0)));
        check("example 2", 2, minCameraCover(tree(0, 0, null, 0, null, 0, null, null, 0)));
        check("single", 1, minCameraCover(tree(0)));
        Random r = new Random(513);
        for (int t = 0; t < 300; t++) { TreeNode root = randTree(r, 1 + r.nextInt(12), 0, 0); same("random", brute(root), minCameraCover(root)); }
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
