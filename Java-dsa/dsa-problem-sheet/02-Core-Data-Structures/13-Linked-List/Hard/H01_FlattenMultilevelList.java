/*
 * ============================================================================
 *  HARD 01 : FLATTEN A MULTILEVEL DOUBLY LINKED LIST          LeetCode #430
 *  https://leetcode.com/problems/flatten-a-multilevel-doubly-linked-list/
 *  Stage 2 · Pattern 13 · Linked List
 *  Run:  java H01_FlattenMultilevelList.java
 * ============================================================================
 *
 *  PROBLEM
 *    Nodes have prev, next and child. Flatten so each child list is inserted
 *    right after its parent (before the parent's old next), all child = null.
 *
 *      1 - 2 - 3 - 4 - 5 - 6
 *              |
 *              7 - 8 - 9 - 10          ->  1 2 3 7 8 11 12 9 10 4 5 6
 *                  |
 *                  11 - 12
 *
 *  HOW TO THINK ABOUT IT
 *    The output order is a DEPTH-FIRST traversal: visit node, then its child
 *    subtree, then its next. That suggests recursion or a stack.
 *
 *    In-place splice (no stack): walk the top level; at a node with a child,
 *    find the child list's TAIL, then splice:
 *
 *        cur ─ child...tail ─ cur.next(old)
 *
 *    and continue walking — the spliced child list is now part of the main level,
 *    so its own children get handled when the walk reaches them.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: DFS to collect nodes in order into a list, then relink prev/next.
 *       O(n) extra space.
 *    2. Stack: push next before child, pop to link -> O(n) time, O(depth or n) space.
 *    3. In-place splice with tail search -> O(n) time (each node visited <= 2 times),
 *       O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — collect in DFS order, relink   Time O(n)  Space O(n)
 *  APPROACH 2 · EXPLICIT STACK                               Time O(n)  Space O(n)
 *  APPROACH 3 · IN-PLACE SPLICE (best)                       Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The list's own pointers can hold the "come back here later" information:
 *    tail.next = old next stores what a stack would have stored.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Collect: "Preorder DFS (node, child, next) into an array, then rewire prev/next and
 *              clear children."
 *    Stack:   "Start with head on a stack; pop a node, push its next then its child, and
 *              link it after the previously popped node."
 *    Splice:  "Walk the list. When a node has a child, walk to the child list's tail, link
 *              tail to the node's next, link the node to the child, clear child, keep
 *              walking. Each node is passed at most twice: O(n), O(1)."
 *
 *  EDGE CASES   empty list; child at the last node; nested children at the tail.
 * ============================================================================
 */

import java.util.*;

public class H01_FlattenMultilevelList {

    static class Node { int val; Node prev, next, child; Node(int v) { val = v; } }

    // APPROACH 1: collect in DFS order, relink
    static Node flattenCollect(Node head) {
        List<Node> order = new ArrayList<>();
        dfs(head, order);
        for (int i = 0; i < order.size(); i++) {
            Node n = order.get(i);
            n.child = null;
            n.prev = i > 0 ? order.get(i - 1) : null;
            n.next = i + 1 < order.size() ? order.get(i + 1) : null;
        }
        return head;
    }
    private static void dfs(Node n, List<Node> out) {
        for (; n != null; n = n.next) { out.add(n); dfs(n.child, out); }
    }

    // APPROACH 2: explicit stack
    static Node flattenStack(Node head) {
        if (head == null) return null;
        Deque<Node> st = new ArrayDeque<>();
        st.push(head);
        Node prev = null;
        while (!st.isEmpty()) {
            Node cur = st.pop();
            if (cur.next != null) st.push(cur.next);        // visited after the child
            if (cur.child != null) st.push(cur.child);
            cur.child = null;
            if (prev != null) { prev.next = cur; cur.prev = prev; }
            else cur.prev = null;
            prev = cur;
        }
        prev.next = null;
        return head;
    }

    // APPROACH 3: in-place splice
    static Node flatten(Node head) {
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.child == null) continue;
            Node child = cur.child, tail = child;
            while (tail.next != null) tail = tail.next;     // end of the child list
            tail.next = cur.next;                           // child list's tail -> old next
            if (cur.next != null) cur.next.prev = tail;
            cur.next = child;                               // cur -> child list
            child.prev = cur;
            cur.child = null;
        }
        return head;
    }

    // ---- helpers: build from "levels" description; serialise forward and backward ----
    /** spec: list of levels; level i is int[] {attachIndexInParentLevel, values...}; level 0 attach ignored. */
    static Node build(List<int[]> spec) {
        List<List<Node>> levels = new ArrayList<>();
        for (int[] s : spec) {
            List<Node> lvl = new ArrayList<>();
            for (int i = 1; i < s.length; i++) {
                Node n = new Node(s[i]);
                if (!lvl.isEmpty()) { lvl.get(lvl.size() - 1).next = n; n.prev = lvl.get(lvl.size() - 1); }
                lvl.add(n);
            }
            if (!levels.isEmpty() && !lvl.isEmpty()) levels.get(levels.size() - 1).get(s[0]).child = lvl.get(0);
            levels.add(lvl);
        }
        return levels.isEmpty() || levels.get(0).isEmpty() ? null : levels.get(0).get(0);
    }
    static String serialise(Node h) {
        StringBuilder sb = new StringBuilder();
        Node last = null;
        for (Node p = h; p != null; p = p.next) {
            sb.append(p.val).append(p.child == null ? " " : "(child!) ");
            if (p.prev != last) sb.append("[bad prev] ");
            last = p;
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        List<int[]> ex = List.of(new int[]{0, 1, 2, 3, 4, 5, 6}, new int[]{2, 7, 8, 9, 10}, new int[]{1, 11, 12});
        check("LeetCode example", "1 2 3 7 8 11 12 9 10 4 5 6", serialise(flatten(build(ex))));
        check("child at the tail", "1 2 3", serialise(flatten(build(List.of(new int[]{0, 1}, new int[]{0, 2}, new int[]{0, 3})))));
        check("empty", "", serialise(flatten(null)));
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            List<int[]> spec = new ArrayList<>();
            int levels = 1 + r.nextInt(4), prevLen = 0, val = 1;
            for (int l = 0; l < levels; l++) {
                int len = 1 + r.nextInt(4);
                int[] s = new int[len + 1];
                s[0] = l == 0 ? 0 : r.nextInt(prevLen);
                for (int i = 1; i <= len; i++) s[i] = val++;
                spec.add(s);
                prevLen = len;
            }
            String want = serialise(flattenCollect(build(spec)));
            same("stack", want, serialise(flattenStack(build(spec))));
            same("splice", want, serialise(flatten(build(spec))));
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
