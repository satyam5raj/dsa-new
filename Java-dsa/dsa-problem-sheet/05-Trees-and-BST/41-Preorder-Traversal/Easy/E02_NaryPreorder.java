/*
 * ============================================================================
 *  EASY 02 : N-ARY TREE PREORDER TRAVERSAL                    LeetCode #589
 *  https://leetcode.com/problems/n-ary-tree-preorder-traversal/
 *  Stage 5 · Pattern 41 · Preorder Traversal
 *  Run:  java E02_NaryPreorder.java
 * ============================================================================
 *
 *  PROBLEM
 *    Preorder of a tree where each node has a list of children.
 *          1
 *       /  |  \          -> [1,3,5,6,2,4]
 *      3   2   4
 *     / \
 *    5   6
 *
 *  HOW TO THINK ABOUT IT
 *    Same as binary preorder with "for each child" instead of "left, right".
 *    Iterative: pop a node, record it, push its children in REVERSE so the first child
 *    is on top.
 *
 *  APPROACH 1 · RECURSION                               Time O(n)  Space O(h)
 *  APPROACH 2 · STACK, CHILDREN PUSHED IN REVERSE        Time O(n)  Space O(n) worst
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec:   "Record the node, then recurse into each child in order."
 *    Stack: "Pop, record, push children last-to-first so the first child is processed next."
 *
 *  EDGE CASES   empty tree; a node with many children; deep chain.
 * ============================================================================
 */

import java.util.*;

public class E02_NaryPreorder {

    static class Node { int val; List<Node> children = new ArrayList<>(); Node(int v) { val = v; } }

    static List<Integer> preorderRec(Node root) { List<Integer> out = new ArrayList<>(); rec(root, out); return out; }
    private static void rec(Node n, List<Integer> out) { if (n == null) return; out.add(n.val); for (Node c : n.children) rec(c, out); }

    static List<Integer> preorder(Node root) {
        List<Integer> out = new ArrayList<>();
        Deque<Node> st = new ArrayDeque<>();
        if (root != null) st.push(root);
        while (!st.isEmpty()) {
            Node n = st.pop();
            out.add(n.val);
            for (int i = n.children.size() - 1; i >= 0; i--) st.push(n.children.get(i));
        }
        return out;
    }

    static Node random(Random r, int n) {                        // random tree with n nodes
        if (n == 0) return null;
        List<Node> nodes = new ArrayList<>();
        Node root = new Node(0); nodes.add(root);
        for (int i = 1; i < n; i++) { Node c = new Node(i); nodes.get(r.nextInt(nodes.size())).children.add(c); nodes.add(c); }
        return root;
    }

    public static void main(String[] args) {
        Node a = new Node(1), b = new Node(3), c = new Node(2), d = new Node(4);
        a.children.addAll(List.of(b, c, d));
        b.children.addAll(List.of(new Node(5), new Node(6)));
        check("example 1", List.of(1, 3, 5, 6, 2, 4), preorder(a));
        check("empty", List.of(), preorder(null));
        Random r = new Random(49);
        for (int t = 0; t < 300; t++) { Node x = random(r, r.nextInt(40)); same("random", preorderRec(x), preorder(x)); }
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
