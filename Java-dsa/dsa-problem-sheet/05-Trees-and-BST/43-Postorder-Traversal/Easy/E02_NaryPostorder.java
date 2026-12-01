/*
 * ============================================================================
 *  EASY 02 : N-ARY TREE POSTORDER TRAVERSAL                   LeetCode #590
 *  https://leetcode.com/problems/n-ary-tree-postorder-traversal/
 *  Stage 5 · Pattern 43 · Postorder Traversal
 *  Run:  java E02_NaryPostorder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Postorder (all children, then the node) of an N-ary tree.
 *          1
 *       /  |  \          -> [5,6,3,2,4,1]
 *      3   2   4
 *     / \
 *    5   6
 *
 *  HOW TO THINK ABOUT IT
 *    Recursive: visit each child, then the node.
 *    Iterative: node-then-children-in-REVERSE-order is exactly the reverse of postorder.
 *    So: pop, prepend to output, push children in normal order.
 *
 *  APPROACH 1 · RECURSION                               Time O(n)  Space O(h)
 *  APPROACH 2 · STACK + PREPEND (reverse trick)         Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec:   "Recurse into every child, then add the node."
 *    Stack: "Pop a node, put it at the front of the answer, push its children left to right; the
 *            last child is popped first, so the reversed result is children-before-parent."
 *
 *  EDGE CASES   empty tree; a single node with many children.
 * ============================================================================
 */

import java.util.*;

public class E02_NaryPostorder {

    static class Node { int val; List<Node> children = new ArrayList<>(); Node(int v) { val = v; } }

    static List<Integer> postRec(Node root) { List<Integer> out = new ArrayList<>(); rec(root, out); return out; }
    private static void rec(Node n, List<Integer> out) { if (n == null) return; for (Node c : n.children) rec(c, out); out.add(n.val); }

    static List<Integer> postorder(Node root) {
        LinkedList<Integer> out = new LinkedList<>();
        Deque<Node> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) {
            Node n = st.pop();
            out.addFirst(n.val);
            for (Node c : n.children) st.push(c);
        }
        return out;
    }

    static Node random(Random r, int n) {
        if (n == 0) return null;
        List<Node> nodes = new ArrayList<>();
        Node root = new Node(0); nodes.add(root);
        for (int i = 1; i < n; i++) { Node c = new Node(i); nodes.get(r.nextInt(nodes.size())).children.add(c); nodes.add(c); }
        return root;
    }

    public static void main(String[] args) {
        Node a = new Node(1), b = new Node(3);
        a.children.addAll(List.of(b, new Node(2), new Node(4)));
        b.children.addAll(List.of(new Node(5), new Node(6)));
        check("example 1", List.of(5, 6, 3, 2, 4, 1), postorder(a));
        check("empty", List.of(), postorder(null));
        Random r = new Random(64);
        for (int t = 0; t < 300; t++) { Node x = random(r, r.nextInt(40)); same("random", postRec(x), postorder(x)); }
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
