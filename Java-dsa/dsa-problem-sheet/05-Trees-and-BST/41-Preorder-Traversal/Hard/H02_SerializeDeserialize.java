/*
 * ============================================================================
 *  HARD 02 : SERIALIZE AND DESERIALIZE  (revisited as preorder)   LeetCode #297
 *  https://leetcode.com/problems/serialize-and-deserialize-binary-tree/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java H02_SerializeDeserialize.java
 *  Full write-up (level order vs preorder):
 *    05-Trees-and-BST/40-Binary-Tree-Fundamentals/Hard/H01_SerializeDeserialize.java
 * ============================================================================
 *
 *  WHY IT'S A PREORDER PROBLEM
 *    Preorder writes a parent before its children, so when READING the stream the parent
 *    already exists when its children arrive. With null markers it's unambiguous.
 *    Here both directions are ITERATIVE (no recursion depth limit on a 10^4-deep chain):
 *
 *      serialize:   preorder stack; a popped null writes '#'.
 *      deserialize: stack of "nodes still waiting for a child" + a flag per node
 *                   (next child goes left or right). Same slot logic as LC 331.
 *
 *  APPROACH 1 · RECURSIVE PREORDER (in the full write-up)   Time O(n)  Space O(h) stack
 *  APPROACH 2 · ITERATIVE PREORDER BOTH WAYS                Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Serialize with an explicit preorder stack, writing '#' for nulls. To deserialize I keep a
 *     stack of nodes whose children aren't all filled yet: each token becomes the next missing
 *     child of the top node (left first); a real node is then pushed because it now waits for
 *     its own children; a node with both children filled is popped."
 * ============================================================================
 */

import java.util.*;

public class H02_SerializeDeserialize {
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

    static String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        Deque<TreeNode> st = new ArrayDeque<>();
        st.push(root == null ? NIL : root);
        while (!st.isEmpty()) {
            TreeNode n = st.pop();
            if (sb.length() > 0) sb.append(',');
            if (n == NIL) { sb.append('#'); continue; }
            sb.append(n.val);
            st.push(n.right == null ? NIL : n.right);
            st.push(n.left == null ? NIL : n.left);
        }
        return sb.toString();
    }

    static TreeNode deserialize(String data) {
        String[] tok = data.split(",");
        if (tok[0].equals("#")) return null;
        TreeNode root = new TreeNode(Integer.parseInt(tok[0]));
        Deque<TreeNode> waiting = new ArrayDeque<>();
        Deque<Boolean> leftDone = new ArrayDeque<>();
        waiting.push(root); leftDone.push(false);
        for (int i = 1; i < tok.length; i++) {
            TreeNode child = tok[i].equals("#") ? null : new TreeNode(Integer.parseInt(tok[i]));
            TreeNode parent = waiting.peek();
            if (!leftDone.peek()) { parent.left = child; leftDone.pop(); leftDone.push(true); }
            else { parent.right = child; waiting.pop(); leftDone.pop(); }   // parent complete
            if (child != null) { waiting.push(child); leftDone.push(false); }
        }
        return root;
    }

    public static void main(String[] args) {
        TreeNode ex = tree(1, 2, 3, null, null, 4, 5);
        check("string", "1,2,#,#,3,4,#,#,5,#,#", serialize(ex));
        check("round trip", Arrays.asList(1, 2, 3, null, null, 4, 5), level(deserialize(serialize(ex))));
        check("empty", List.of(), level(deserialize(serialize(null))));
        TreeNode chain = null;                                   // 10^4-deep chain: no StackOverflow
        for (int i = 0; i < 10_000; i++) chain = new TreeNode(i, chain, null);
        check("deep chain round trip", serialize(chain), serialize(deserialize(serialize(chain))));
        Random r = new Random(55);
        for (int t = 0; t < 300; t++) { TreeNode x = randTree(r, r.nextInt(40), -1000, 1000); same("random", level(x), level(deserialize(serialize(x)))); }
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
