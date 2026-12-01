/*
 * ============================================================================
 *  EASY 03 : MAXIMUM DEPTH OF N-ARY TREE                      LeetCode #559
 *  https://leetcode.com/problems/maximum-depth-of-n-ary-tree/
 *  Stage 5 · Pattern 45 · Tree Height and Depth
 *  Run:  java E03_NaryMaxDepth.java
 * ============================================================================
 *
 *  PROBLEM
 *    Max depth of a tree whose nodes have any number of children.
 *      1 -> [3 -> [5, 6], 2, 4]  -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    height(node) = 1 + max over children of height(child)   (0 children -> 1)
 *    Or BFS and count levels.
 *
 *  APPROACH 1 · RECURSIVE HEIGHT                         Time O(n)  Space O(h)
 *  APPROACH 2 · BFS LEVEL COUNT                          Time O(n)  Space O(width)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Rec: "One plus the tallest child's height; a leaf is 1."
 *    BFS: "Count how many rounds the level-order loop runs."
 *
 *  EDGE CASES   empty -> 0; star-shaped tree (depth 2).
 * ============================================================================
 */

import java.util.*;

public class E03_NaryMaxDepth {

    static class Node { int val; List<Node> children = new ArrayList<>(); Node(int v) { val = v; } }

    static int maxDepth(Node root) {
        if (root == null) return 0;
        int best = 0;
        for (Node c : root.children) best = Math.max(best, maxDepth(c));
        return 1 + best;
    }

    static int maxDepthBFS(Node root) {
        if (root == null) return 0;
        Deque<Node> q = new ArrayDeque<>(List.of(root));
        int levels = 0;
        while (!q.isEmpty()) { levels++; for (int s = q.size(); s > 0; s--) q.addAll(q.poll().children); }
        return levels;
    }

    static Node random(Random r, int n) {
        if (n == 0) return null;
        List<Node> nodes = new ArrayList<>(); Node root = new Node(0); nodes.add(root);
        for (int i = 1; i < n; i++) { Node c = new Node(i); nodes.get(r.nextInt(nodes.size())).children.add(c); nodes.add(c); }
        return root;
    }

    public static void main(String[] args) {
        Node a = new Node(1), b = new Node(3);
        a.children.addAll(List.of(b, new Node(2), new Node(4)));
        b.children.addAll(List.of(new Node(5), new Node(6)));
        check("example 1", 3, maxDepth(a));
        check("empty", 0, maxDepth(null));
        Random r = new Random(82);
        for (int t = 0; t < 300; t++) { Node x = random(r, r.nextInt(40)); same("random", maxDepthBFS(x), maxDepth(x)); }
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
