/*
 * ============================================================================
 *  MEDIUM 03 : MAX STACK                                      LeetCode #716 (premium)
 *  https://leetcode.com/problems/max-stack/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java M03_MaxStack.java
 * ============================================================================
 *
 *  PROBLEM
 *    push, pop, top, peekMax, popMax (removes the max; if several, the TOP-most one).
 *    Follow-up: O(1) top, O(log n) for the others.
 *      push 5,1,5; top 5; popMax 5; top 1; peekMax 5; pop 1; top 5
 *
 *  HOW TO THINK ABOUT IT
 *    (a) Min-Stack trick: entries (value, maxSoFar). peekMax O(1). popMax: pop into a buffer
 *        until the top's value equals the max, drop it, push the buffer back -> O(n).
 *    (b) Doubly linked list (the stack order) + TreeMap value -> list of nodes (in push
 *        order). popMax: last node of the largest key, unlink it from the DLL in O(1).
 *        pop: unlink the DLL tail and remove it from its TreeMap list. O(log n).
 *
 *  APPROACH 1 · PLAIN LIST, SCAN FOR MAX                 peekMax/popMax O(n)
 *  APPROACH 2 · (value, max) STACK + BUFFER              peekMax O(1), popMax O(n)
 *  APPROACH 3 · DLL + TreeMap<value, nodes> (best)       O(log n) each, top O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Store the running max with each entry; popMax temporarily pops elements above the max
 *            and pushes them back (their stored maxes are recomputed)."
 *    Tree:  "The stack is a doubly linked list; a TreeMap maps each value to its nodes in push
 *            order. popMax takes the last node of the largest value and unlinks it in O(1); pop
 *            removes the list tail from its TreeMap entry."
 *
 *  EDGE CASES   duplicate maxima (remove the top-most); popMax of the top element.
 * ============================================================================
 */

import java.util.*;

public class M03_MaxStack {

    interface MS { void push(int x); int pop(); int top(); int peekMax(); int popMax(); }

    static class ListMS implements MS {
        final List<Integer> l = new ArrayList<>();
        public void push(int x) { l.add(x); } public int pop() { return l.remove(l.size() - 1); } public int top() { return l.get(l.size() - 1); }
        public int peekMax() { return Collections.max(l); }
        public int popMax() { int m = peekMax(); for (int i = l.size() - 1; ; i--) if (l.get(i) == m) return l.remove(i); }
    }

    static class PairMS implements MS {
        final Deque<int[]> st = new ArrayDeque<>();
        public void push(int x) { st.push(new int[]{x, st.isEmpty() ? x : Math.max(x, st.peek()[1])}); }
        public int pop() { return st.pop()[0]; } public int top() { return st.peek()[0]; } public int peekMax() { return st.peek()[1]; }
        public int popMax() {
            int m = peekMax();
            Deque<Integer> buf = new ArrayDeque<>();
            while (st.peek()[0] != m) buf.push(st.pop()[0]);
            st.pop();
            while (!buf.isEmpty()) push(buf.pop());
            return m;
        }
    }

    static class MaxStack implements MS {
        static class Node { int val; Node prev, next; Node(int v) { val = v; } }
        private final Node head = new Node(0), tail = new Node(0);
        private final TreeMap<Integer, Deque<Node>> byVal = new TreeMap<>();
        MaxStack() { head.next = tail; tail.prev = head; }
        private void unlink(Node n) { n.prev.next = n.next; n.next.prev = n.prev; }
        public void push(int x) {
            Node n = new Node(x);
            n.prev = tail.prev; n.next = tail; tail.prev.next = n; tail.prev = n;
            byVal.computeIfAbsent(x, k -> new ArrayDeque<>()).push(n);   // newest first
        }
        private void dropFromTree(int v) { Deque<Node> d = byVal.get(v); d.pop(); if (d.isEmpty()) byVal.remove(v); }
        public int pop() { Node n = tail.prev; unlink(n); byVal.get(n.val).remove(n); if (byVal.get(n.val).isEmpty()) byVal.remove(n.val); return n.val; }
        public int top() { return tail.prev.val; }
        public int peekMax() { return byVal.lastKey(); }
        public int popMax() {
            int m = byVal.lastKey();
            Node n = byVal.get(m).peek();                              // top-most occurrence of the max
            dropFromTree(m);
            unlink(n);
            return m;
        }
    }

    public static void main(String[] args) {
        MaxStack s = new MaxStack();
        s.push(5); s.push(1); s.push(5);
        List<Integer> got = new ArrayList<>(List.of(s.top(), s.popMax(), s.top(), s.peekMax(), s.pop(), s.top()));
        check("example", List.of(5, 5, 1, 5, 1, 5), got);
        Random r = new Random(214);
        for (int t = 0; t < 100; t++) {
            MS a = new ListMS(), b = new PairMS(), c = new MaxStack();
            int size = 0;
            for (int op = 0; op < 60; op++) {
                int k = size == 0 ? 0 : r.nextInt(5);
                switch (k) {
                    case 0 -> { int x = r.nextInt(6); a.push(x); b.push(x); c.push(x); size++; }
                    case 1 -> { int w = a.pop(); same("pop pair", w, b.pop()); same("pop tree", w, c.pop()); size--; }
                    case 2 -> { int w = a.popMax(); same("popMax pair", w, b.popMax()); same("popMax tree", w, c.popMax()); size--; }
                    case 3 -> { int w = a.peekMax(); same("peekMax pair", w, b.peekMax()); same("peekMax tree", w, c.peekMax()); }
                    default -> { int w = a.top(); same("top pair", w, b.top()); same("top tree", w, c.top()); }
                }
            }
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
