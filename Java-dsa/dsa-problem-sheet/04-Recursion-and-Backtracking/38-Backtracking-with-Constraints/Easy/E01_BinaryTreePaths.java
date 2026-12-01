/*
 * ============================================================================
 *  EASY 01 : BINARY TREE PATHS                                LeetCode #257
 *  https://leetcode.com/problems/binary-tree-paths/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java E01_BinaryTreePaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return every root-to-LEAF path as "1->2->5".
 *          1
 *        /   \          -> ["1->2->5", "1->3"]
 *       2     3
 *        \
 *         5
 *
 *  HOW TO THINK ABOUT IT
 *    DFS carrying the current path. The "constraint" is simple: only record at a
 *    LEAF (no children). Backtracking: append the node, recurse into children, then
 *    remove what you appended so the builder is clean for the sibling.
 *
 *      path "1" -> "1->2" -> "1->2->5" (leaf ✓) -> back to "1->2" -> back to "1"
 *               -> "1->3" (leaf ✓)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Pass a new String down (path + "->" + val): simple, but every call copies the
 *       whole path -> O(n · h) characters copied.
 *    2. One StringBuilder, append + setLength to undo -> O(n + output).
 *    3. Iterative DFS with an explicit stack of (node, path).
 *
 *  APPROACH 1 · STRING CONCATENATION PER CALL             Time O(n · h)  Space O(h · h)
 *  APPROACH 2 · STRINGBUILDER BACKTRACKING (best)         Time O(n + output)  Space O(h)
 *  APPROACH 3 · ITERATIVE STACK                           Time O(n · h)  Space O(n · h)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The shared builder is extended and shrunk in place; copies happen only when a
 *    complete path is recorded.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Concat:  "Pass the path string down; at a leaf add it. Each level copies the path."
 *    Builder: "Append the node to a shared StringBuilder, record at leaves, and reset the
 *              length when returning — classic choose/explore/un-choose."
 *    Stack:   "Push (node, pathSoFar); pop, record leaves, push children with extended paths."
 *
 *  EDGE CASES   single node -> ["1"]; negative values ("-1->2").
 * ============================================================================
 */

import java.util.*;

public class E01_BinaryTreePaths {

    static class TreeNode { int val; TreeNode left, right; TreeNode(int v) { val = v; } }
    static TreeNode tree(Integer... v) {                           // level-order with nulls
        if (v.length == 0 || v[0] == null) return null;
        TreeNode root = new TreeNode(v[0]);
        Deque<TreeNode> q = new ArrayDeque<>(List.of(root));
        for (int i = 1; i < v.length && !q.isEmpty(); ) {         // stop when no open slots remain
            TreeNode cur = q.poll();
            if (i < v.length && v[i] != null) q.add(cur.left = new TreeNode(v[i])); i++;
            if (i < v.length && v[i] != null) q.add(cur.right = new TreeNode(v[i])); i++;
        }
        return root;
    }

    static List<String> pathsConcat(TreeNode root) { List<String> res = new ArrayList<>(); concat(root, "", res); Collections.sort(res); return res; }
    private static void concat(TreeNode n, String path, List<String> res) {
        if (n == null) return;
        String p = path.isEmpty() ? "" + n.val : path + "->" + n.val;   // new String every call
        if (n.left == null && n.right == null) { res.add(p); return; }
        concat(n.left, p, res);
        concat(n.right, p, res);
    }

    static List<String> binaryTreePaths(TreeNode root) { List<String> res = new ArrayList<>(); dfs(root, new StringBuilder(), res); Collections.sort(res); return res; }
    private static void dfs(TreeNode n, StringBuilder sb, List<String> res) {
        if (n == null) return;
        int len = sb.length();
        if (len > 0) sb.append("->");
        sb.append(n.val);                                           // choose
        if (n.left == null && n.right == null) res.add(sb.toString());
        else { dfs(n.left, sb, res); dfs(n.right, sb, res); }       // explore
        sb.setLength(len);                                          // un-choose
    }

    static List<String> pathsStack(TreeNode root) {
        List<String> res = new ArrayList<>();
        if (root == null) return res;
        Deque<Object[]> st = new ArrayDeque<>();
        st.push(new Object[]{root, "" + root.val});
        while (!st.isEmpty()) {
            Object[] top = st.pop();
            TreeNode n = (TreeNode) top[0];
            String p = (String) top[1];
            if (n.left == null && n.right == null) res.add(p);
            if (n.right != null) st.push(new Object[]{n.right, p + "->" + n.right.val});
            if (n.left != null) st.push(new Object[]{n.left, p + "->" + n.left.val});
        }
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("1->2->5", "1->3"), binaryTreePaths(tree(1, 2, 3, null, 5)));
        check("single", List.of("1"), binaryTreePaths(tree(1)));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            Integer[] v = new Integer[1 + r.nextInt(12)];
            v[0] = r.nextInt(10);
            for (int i = 1; i < v.length; i++) v[i] = r.nextInt(3) == 0 ? null : r.nextInt(21) - 10;
            TreeNode root = tree(v);
            List<String> want = pathsConcat(root);
            same("builder", want, binaryTreePaths(root));
            same("stack", want, pathsStack(root));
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
