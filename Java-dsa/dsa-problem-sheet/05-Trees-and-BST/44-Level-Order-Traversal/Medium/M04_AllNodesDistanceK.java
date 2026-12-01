/*
 * ============================================================================
 *  MEDIUM 04 : ALL NODES DISTANCE K IN BINARY TREE            LeetCode #863
 *  https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/
 *  Stage 5 · Pattern 44 · Level Order Traversal
 *  Run:  java M04_AllNodesDistanceK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unique values. Return all values exactly k edges away from the target node (paths
 *    may go UP through parents).
 *      [3,5,1,6,2,0,8,null,null,7,4], target 5, k 2 -> [7,4,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Trees only point down, but distance can go up. Record each node's PARENT (one DFS),
 *    and the tree becomes an undirected graph. BFS from the target for k levels; the k-th
 *    level is the answer (visited set to avoid walking back).
 *
 *                 3                 from 5: level 1 = {6, 2, 3}
 *               /   \               level 2 = {7, 4} (children of 2) + {1} (other child of 3)
 *              5     1
 *             / \   / \
 *            6   2 0   8
 *               / \
 *              7   4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for every node, compute its distance to the target through their LCA
 *       (depth(a) + depth(b) - 2·depth(lca)) -> O(n · h).
 *    2. Parent map + BFS k levels -> O(n).
 *    (Also possible: one DFS that returns the distance to the target up the tree and
 *     collects nodes in the "other" subtree — O(n) without a map.)
 *
 *  APPROACH 1 · DISTANCE VIA LCA FOR EVERY NODE          Time O(n · h)  Space O(n)
 *  APPROACH 2 · PARENT MAP + BFS (best)                  Time O(n)      Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    LCA:  "Distance(a, b) = depth(a) + depth(b) − 2·depth(LCA). Check every node."
 *    BFS:  "Add parent pointers with a DFS, then BFS from the target over left/right/parent edges,
 *           level by level; after k levels, the queue holds the answer."
 *
 *  EDGE CASES   k = 0 -> [target]; k larger than any distance -> [].
 * ============================================================================
 */

import java.util.*;

public class M04_AllNodesDistanceK {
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

    static List<Integer> brute(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        Map<TreeNode, Integer> depth = new HashMap<>();
        annotate(root, null, 0, parent, depth);
        List<Integer> res = new ArrayList<>();
        for (TreeNode n : depth.keySet()) {
            Set<TreeNode> anc = new HashSet<>();                  // ancestors of n (incl. itself)
            for (TreeNode a = n; a != null; a = parent.get(a)) anc.add(a);
            TreeNode lca = target;
            while (!anc.contains(lca)) lca = parent.get(lca);
            if (depth.get(n) + depth.get(target) - 2 * depth.get(lca) == k) res.add(n.val);
        }
        Collections.sort(res);
        return res;
    }
    static void annotate(TreeNode t, TreeNode p, int d, Map<TreeNode, TreeNode> parent, Map<TreeNode, Integer> depth) {
        if (t == null) return; parent.put(t, p); depth.put(t, d);
        annotate(t.left, t, d + 1, parent, depth); annotate(t.right, t, d + 1, parent, depth);
    }

    static List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        Map<TreeNode, TreeNode> parent = new HashMap<>();
        annotate(root, null, 0, parent, new HashMap<>());
        Deque<TreeNode> q = new ArrayDeque<>(List.of(target));
        Set<TreeNode> seen = new HashSet<>(List.of(target));
        for (int d = 0; d < k && !q.isEmpty(); d++)
            for (int s = q.size(); s > 0; s--) {
                TreeNode n = q.poll();
                for (TreeNode nb : new TreeNode[]{n.left, n.right, parent.get(n)})
                    if (nb != null && seen.add(nb)) q.add(nb);
            }
        List<Integer> res = new ArrayList<>();
        for (TreeNode n : q) res.add(n.val);
        Collections.sort(res);
        return res;
    }

    static TreeNode find(TreeNode t, int v) { if (t == null) return null; if (t.val == v) return t; TreeNode l = find(t.left, v); return l != null ? l : find(t.right, v); }

    public static void main(String[] args) {
        TreeNode root = tree(3, 5, 1, 6, 2, 0, 8, null, null, 7, 4);
        check("example 1", List.of(1, 4, 7), distanceK(root, find(root, 5), 2));
        check("example 2", List.of(), distanceK(tree(1), tree(1), 3));
        check("k=0", List.of(5), distanceK(root, find(root, 5), 0));
        Random r = new Random(77);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(25);
            TreeNode x = randBST(r, n, 0, n - 1);
            TreeNode target = find(x, r.nextInt(n));
            int k = r.nextInt(7);
            same("random", brute(x, target, k), distanceK(x, target, k));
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
