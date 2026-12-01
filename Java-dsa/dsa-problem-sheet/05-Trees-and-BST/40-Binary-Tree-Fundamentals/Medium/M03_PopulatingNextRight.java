/*
 * ============================================================================
 *  MEDIUM 03 : POPULATING NEXT RIGHT POINTERS IN EACH NODE    LeetCode #116
 *  https://leetcode.com/problems/populating-next-right-pointers-in-each-node/
 *  Stage 5 · Pattern 40 · Binary Tree Fundamentals
 *  Run:  java M03_PopulatingNextRight.java
 * ============================================================================
 *
 *  PROBLEM
 *    PERFECT binary tree; set each node's `next` to the node on its right in the same
 *    level (null at the end of a level). Follow-up: O(1) extra space.
 *           1 -> null
 *         /   \
 *        2  ->  3 -> null
 *       / \    / \
 *      4->5 ->6-> 7 -> null
 *
 *  HOW TO THINK ABOUT IT
 *    BFS links each popped node to the next one in its level -> O(n) queue.
 *
 *    O(1) space: once level L is linked, it IS a linked list you can walk. While walking
 *    level L, wire level L+1:
 *        node.left.next  = node.right                 (same parent)
 *        node.right.next = node.next.left             (across parents, via the next pointer)
 *    Then move down to the leftmost node of the next level.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Level-order with a queue.
 *    2. Use the already-built next pointers of the level above (constant space).
 *
 *  APPROACH 1 · BFS WITH A QUEUE                         Time O(n)  Space O(n)
 *  APPROACH 2 · WALK THE LEVEL ABOVE (best)              Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The `next` pointers replace the queue: the level above acts as the iterator for the
 *    level below.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:  "Process a level at a time; link each node to the next popped node of the same level."
 *    O(1): "Start at the leftmost node of a level. For each node in that level (via next), link
 *           its left child to its right child, and its right child to next's left child. Then
 *           descend to leftmost.left."
 *
 *  EDGE CASES   empty tree; single node.
 * ============================================================================
 */

import java.util.*;

public class M03_PopulatingNextRight {

    static class Node { int val; Node left, right, next; Node(int v) { val = v; } }

    static Node perfect(int levels) {                            // values 1..2^levels - 1 in level order
        if (levels == 0) return null;
        int n = (1 << levels) - 1;
        Node[] a = new Node[n + 1];
        for (int i = 1; i <= n; i++) a[i] = new Node(i);
        for (int i = 1; 2 * i + 1 <= n; i++) { a[i].left = a[2 * i]; a[i].right = a[2 * i + 1]; }
        return a[1];
    }
    // LeetCode output format: each level left to right, then '#'
    static String output(Node root) {
        StringBuilder sb = new StringBuilder();
        for (Node lvl = root; lvl != null; lvl = lvl.left) {
            for (Node n = lvl; n != null; n = n.next) sb.append(n.val).append(',');
            sb.append("#,");
        }
        return sb.toString();
    }

    static Node connectBFS(Node root) {
        if (root == null) return null;
        Deque<Node> q = new ArrayDeque<>(List.of(root));
        while (!q.isEmpty()) {
            Node prev = null;
            for (int k = q.size(); k > 0; k--) {
                Node n = q.poll();
                if (prev != null) prev.next = n;
                prev = n;
                if (n.left != null) { q.add(n.left); q.add(n.right); }
            }
        }
        return root;
    }

    static Node connect(Node root) {
        for (Node leftmost = root; leftmost != null && leftmost.left != null; leftmost = leftmost.left)
            for (Node n = leftmost; n != null; n = n.next) {
                n.left.next = n.right;                                 // same parent
                if (n.next != null) n.right.next = n.next.left;        // across parents
            }
        return root;
    }

    public static void main(String[] args) {
        check("example 1", "1,#,2,3,#,4,5,6,7,#,", output(connect(perfect(3))));
        check("empty", "", output(connect(null)));
        for (int lv = 0; lv <= 10; lv++) same("levels=" + lv, output(connectBFS(perfect(lv))), output(connect(perfect(lv))));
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
