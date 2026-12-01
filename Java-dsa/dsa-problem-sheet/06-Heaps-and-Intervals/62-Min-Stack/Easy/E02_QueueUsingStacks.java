/*
 * ============================================================================
 *  EASY 02 : IMPLEMENT QUEUE USING STACKS  (revisited)        LeetCode #232
 *  https://leetcode.com/problems/implement-queue-using-stacks/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java E02_QueueUsingStacks.java
 *  Full write-up: 02-Core-Data-Structures/18-Queue-and-Deque/Easy/E02_QueueUsingStacks.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Stack-based designs: an `in` stack receives pushes; an `out` stack serves pops in FIFO
 *    order. Transfer only when `out` is empty -> each element moves once -> amortised O(1).
 *    Combined with the Min Stack trick (store the min in each entry of BOTH stacks), you get a
 *    queue with O(1) getMin — the "min queue" used for sliding-window minimums. Shown here.
 *
 *  APPROACH 1 · TRANSFER ON EVERY PUSH                   push O(n)
 *  APPROACH 2 · LAZY TRANSFER (in / out stacks)          amortised O(1)
 *  APPROACH 3 · + MIN PER ENTRY -> MIN QUEUE             amortised O(1) getMin
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Push to `in`; pop from `out`, refilling `out` from `in` only when it's empty. If each entry also
 *     stores the min of its stack below it, the queue's min is the smaller of the two stacks' tops."
 * ============================================================================
 */

import java.util.*;

public class E02_QueueUsingStacks {

    static class MinQueue {
        private final Deque<int[]> in = new ArrayDeque<>(), out = new ArrayDeque<>();   // {value, min of this stack}
        private static void pushTo(Deque<int[]> s, int v) { s.push(new int[]{v, s.isEmpty() ? v : Math.min(v, s.peek()[1])}); }
        void push(int x) { pushTo(in, x); }
        private void shift() { if (out.isEmpty()) while (!in.isEmpty()) pushTo(out, in.pop()[0]); }
        int pop() { shift(); return out.pop()[0]; }
        int peek() { shift(); return out.peek()[0]; }
        boolean empty() { return in.isEmpty() && out.isEmpty(); }
        int getMin() { return Math.min(in.isEmpty() ? Integer.MAX_VALUE : in.peek()[1], out.isEmpty() ? Integer.MAX_VALUE : out.peek()[1]); }
    }

    public static void main(String[] args) {
        MinQueue q = new MinQueue();
        q.push(1); q.push(2);
        int p = q.peek(), po = q.pop();
        check("example", List.of(1, 1, false), List.of(p, po, q.empty()));
        Random r = new Random(211);
        for (int t = 0; t < 100; t++) {
            ArrayDeque<Integer> ref = new ArrayDeque<>(); MinQueue mq = new MinQueue();
            for (int op = 0; op < 60; op++) {
                if (ref.isEmpty() || r.nextBoolean()) { int v = r.nextInt(20); ref.addLast(v); mq.push(v); }
                else same("pop", ref.pollFirst(), mq.pop());
                if (!ref.isEmpty()) { same("peek", ref.peekFirst(), mq.peek()); same("min", Collections.min(ref), mq.getMin()); }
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
