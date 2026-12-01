/*
 * ============================================================================
 *  MEDIUM 01 : DELETE NODES AND RETURN FOREST                 LeetCode #1110
 *  https://leetcode.com/problems/delete-nodes-and-return-forest/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java M01_DeleteNodesReturnForest.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct values. Delete every node whose value is in to_delete; return the roots
 *    of the remaining forest (any order).
 *      root [1,2,3,4,5,6,7], to_delete [3,5] -> [[1,2,null,4],[6],[7]]
 *
 *  HOW TO THINK ABOUT IT
 *    Postorder: fix the children first, then decide about the node.
 *      process(node) returns what the PARENT should link to: null if node is deleted,
 *      else node.
 *      After the children are processed: if node is deleted, its (surviving) children
 *      become new roots.
 *    The original root is a root if it isn't deleted.
 *
 *            1               5 deleted -> 2.right = null
 *          /   \             3 deleted -> its children 6, 7 become roots; 1.right = null
 *         2     3            roots: 1 (not deleted), 6, 7
 *        / \   / \
 *       4   5 6   7
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each value to delete, search the current forest for it, cut it out,
 *       add its children as roots -> O(d · n).
 *    2. One postorder pass with a HashSet -> O(n).
 *
 *  APPROACH 1 · DELETE ONE VALUE AT A TIME               Time O(d · n)  Space O(n)
 *  APPROACH 2 · SINGLE POSTORDER PASS (best)             Time O(n + d)  Space O(h + d)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every node is decided exactly once; the parent learns via the return value whether
 *    to keep its link.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep a list of roots; for each value, find the node in some tree, unlink it from its
 *            parent, and add its children as new roots."
 *    Post:  "Recurse into children first and assign node.left/right from the returned values. If
 *            this node is deleted, add its remaining children to the result and return null;
 *            otherwise return the node. Add the root if it survives."
 *
 *  EDGE CASES   delete the root; delete everything; delete nothing.
 * ============================================================================
 */

import java.util.*;

public class M01_DeleteNodesReturnForest {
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

    static List<TreeNode> brute(TreeNode root, int[] toDelete) {
        List<TreeNode> roots = new ArrayList<>(List.of(root));
        for (int v : toDelete) {
            for (int i = 0; i < roots.size(); i++) {
                TreeNode r = roots.get(i);
                if (r.val == v) {
                    roots.remove(i);
                    if (r.left != null) roots.add(r.left);
                    if (r.right != null) roots.add(r.right);
                    break;
                }
                TreeNode[] found = findParent(r, v);
                if (found != null) {
                    TreeNode parent = found[0], node = found[1];
                    if (parent.left == node) parent.left = null; else parent.right = null;
                    if (node.left != null) roots.add(node.left);
                    if (node.right != null) roots.add(node.right);
                    break;
                }
            }
        }
        return roots;
    }
    static TreeNode[] findParent(TreeNode t, int v) {
        if (t == null) return null;
        if (t.left != null && t.left.val == v) return new TreeNode[]{t, t.left};
        if (t.right != null && t.right.val == v) return new TreeNode[]{t, t.right};
        TreeNode[] l = findParent(t.left, v);
        return l != null ? l : findParent(t.right, v);
    }

    static List<TreeNode> delNodes(TreeNode root, int[] toDelete) {
        Set<Integer> del = new HashSet<>();
        for (int v : toDelete) del.add(v);
        List<TreeNode> res = new ArrayList<>();
        if (process(root, del, res) != null) res.add(root);
        return res;
    }
    private static TreeNode process(TreeNode n, Set<Integer> del, List<TreeNode> res) {
        if (n == null) return null;
        n.left = process(n.left, del, res);
        n.right = process(n.right, del, res);
        if (!del.contains(n.val)) return n;
        if (n.left != null) res.add(n.left);                      // children become roots
        if (n.right != null) res.add(n.right);
        return null;
    }

    static List<String> canon(List<TreeNode> forest) { List<String> c = new ArrayList<>(); for (TreeNode t : forest) c.add(level(t).toString()); Collections.sort(c); return c; }

    public static void main(String[] args) {
        check("example 1", List.of("[1, 2, null, 4]", "[6]", "[7]"), canon(delNodes(tree(1, 2, 3, 4, 5, 6, 7), new int[]{3, 5})));
        check("example 2", List.of("[1, 2, 4]"), canon(delNodes(tree(1, 2, 4, null, 3), new int[]{3})));
        Random r = new Random(66);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20);
            TreeNode x = randBST(r, n, 1, n);                         // distinct values 1..n
            List<Integer> vals = new ArrayList<>(); for (int v = 1; v <= n; v++) vals.add(v);
            Collections.shuffle(vals, r);
            int[] del = vals.subList(0, r.nextInt(n + 1)).stream().mapToInt(Integer::intValue).toArray();
            same("random", canon(brute(copyTree(x), del)), canon(delNodes(copyTree(x), del)));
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
