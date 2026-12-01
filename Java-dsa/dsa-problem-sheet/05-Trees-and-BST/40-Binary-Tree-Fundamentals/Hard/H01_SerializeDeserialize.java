/*
 * ============================================================================
 *  HARD 01 : SERIALIZE AND DESERIALIZE BINARY TREE            LeetCode #297
 *  https://leetcode.com/problems/serialize-and-deserialize-binary-tree/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java H01_SerializeDeserialize.java
 * ============================================================================
 *
 *  PROBLEM
 *    Design serialize(tree) -> String and deserialize(String) -> tree such that
 *    deserialize(serialize(t)) reproduces t exactly. Values can be negative.
 *
 *  HOW TO THINK ABOUT IT
 *    One traversal alone (preorder or inorder) doesn't determine a tree — UNLESS you
 *    also write the nulls. Preorder with null markers is enough:
 *
 *        1                 "1,2,#,#,3,4,#,#,5,#,#"
 *       / \
 *      2   3               read 1 -> build left from the stream (2, then # #),
 *         / \              then build right (3, 4 # #, 5 # #)
 *        4   5
 *
 *    Deserialize with ONE shared index into the token list: build(): token '#' -> null;
 *    else node(token), node.left = build(), node.right = build().
 *
 *    Level-order with nulls (LeetCode's own format) also works: queue of parents, read
 *    two tokens per parent.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Level-order with nulls (BFS both ways).
 *    2. Preorder DFS with null markers — shorter code, same O(n).
 *    Mention: use a delimiter (values can be multi-digit / negative); recursion depth is
 *    the tree height (switch to the BFS version for very deep trees).
 *
 *  APPROACH 1 · LEVEL ORDER WITH NULLS                   Time O(n)  Space O(n)
 *  APPROACH 2 · PREORDER WITH NULL MARKERS (best)        Time O(n)  Space O(n)
 *
 *  WHY THE SECOND IS USUALLY PREFERRED
 *    Same complexity, half the code; the recursive structure mirrors the tree. (No
 *    asymptotic gap here — pick the one you can write bug-free.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Write nodes level by level including nulls; to read, keep a queue of parents and attach
 *          the next two tokens as their children."
 *    DFS: "Preorder with '#' for null. Reading: a recursive function consumes the next token —
 *          '#' is null, otherwise make the node, then read its left subtree, then its right."
 *
 *  EDGE CASES   empty tree -> "#" / ""; negative and multi-digit values; skewed trees.
 * ============================================================================
 */

import java.util.*;

public class H01_SerializeDeserialize {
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

    // APPROACH 1: level order
    static String serializeBFS(TreeNode root) {
        if (root == null) return "";
        StringBuilder sb = new StringBuilder();
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        sb.append(root.val);
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            for (TreeNode c : new TreeNode[]{n.left, n.right}) {
                if (c == null) sb.append(",#");
                else { sb.append(',').append(c.val); q.add(c); }
            }
        }
        return sb.toString();
    }
    static TreeNode deserializeBFS(String data) {
        if (data.isEmpty()) return null;
        String[] tok = data.split(",");
        TreeNode root = new TreeNode(Integer.parseInt(tok[0]));
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        int i = 1;
        while (!q.isEmpty()) {
            TreeNode n = q.poll();
            if (!tok[i].equals("#")) q.add(n.left = new TreeNode(Integer.parseInt(tok[i]))); i++;
            if (!tok[i].equals("#")) q.add(n.right = new TreeNode(Integer.parseInt(tok[i]))); i++;
        }
        return root;
    }

    // APPROACH 2: preorder with null markers
    static String serialize(TreeNode root) { StringBuilder sb = new StringBuilder(); write(root, sb); return sb.toString(); }
    private static void write(TreeNode n, StringBuilder sb) {
        if (sb.length() > 0) sb.append(',');
        if (n == null) { sb.append('#'); return; }
        sb.append(n.val);
        write(n.left, sb);
        write(n.right, sb);
    }
    static int pos;
    static TreeNode deserialize(String data) { pos = 0; return read(data.split(",")); }
    private static TreeNode read(String[] tok) {
        String t = tok[pos++];
        if (t.equals("#")) return null;
        TreeNode n = new TreeNode(Integer.parseInt(t));
        n.left = read(tok);
        n.right = read(tok);
        return n;
    }

    public static void main(String[] args) {
        TreeNode ex = tree(1, 2, 3, null, null, 4, 5);
        check("preorder string", "1,2,#,#,3,4,#,#,5,#,#", serialize(ex));
        check("round trip example", Arrays.asList(1, 2, 3, null, null, 4, 5), level(deserialize(serialize(ex))));
        check("round trip empty", List.of(), level(deserialize(serialize(null))));
        check("bfs round trip example", Arrays.asList(1, 2, 3, null, null, 4, 5), level(deserializeBFS(serializeBFS(ex))));
        Random r = new Random(46);
        for (int t = 0; t < 300; t++) {
            TreeNode x = randTree(r, r.nextInt(40), -1000, 1000);
            List<Integer> want = level(x);
            same("dfs", want, level(deserialize(serialize(x))));
            same("bfs", want, level(deserializeBFS(serializeBFS(x))));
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
