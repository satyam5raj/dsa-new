/*
 * ============================================================================
 *  EASY 02 : IMPLEMENT QUEUE USING STACKS                     LeetCode #232
 *  https://leetcode.com/problems/implement-queue-using-stacks/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java E02_QueueUsingStacks.java
 * ============================================================================
 *
 *  PROBLEM
 *    Implement push, pop, peek, empty of a FIFO queue using only stack operations.
 *    Follow-up: amortized O(1) per operation.
 *
 *  HOW TO THINK ABOUT IT
 *    A stack reverses order. Reversing TWICE restores it. Keep:
 *      in  — receives pushes
 *      out — serves pops; when empty, pour everything from `in` into it
 *
 *      push 1, 2, 3:   in [1,2,3]   out []
 *      pop:            out empty -> pour -> in [] out [3,2,1] -> pop 1
 *      push 4:         in [4]       out [3,2]
 *      pop:            out not empty -> pop 2   (4 waits in `in`)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: one stack; for pop/peek, move all elements to a temp stack, take the
 *       bottom, move them back -> O(n) per pop.
 *    2. Two stacks with lazy pouring -> each element moves in->out once -> amortized O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — reverse on every pop        pop O(n), push O(1)
 *  APPROACH 2 · TWO STACKS, LAZY TRANSFER (best)          amortized O(1) for all ops
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute moves the same elements back and forth on every pop. Lazy transfer
 *    moves each element exactly once in its lifetime.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "To pop, I empty the stack into a helper to reach the bottom, then put everything
 *            back: O(n) per pop."
 *    Lazy:  "Pushes go to an input stack. Pops come from an output stack; only when it's empty
 *            do I pour the whole input stack into it, which reverses the order to FIFO. Every
 *            element is pushed and popped twice in total, so it's amortized O(1)."
 *
 *  EDGE CASES   interleaved push/pop; peek on a freshly poured stack.
 * ============================================================================
 */

import java.util.*;

public class E02_QueueUsingStacks {

    interface Q { void push(int x); int pop(); int peek(); boolean empty(); }

    static class MyQueueBrute implements Q {
        final Deque<Integer> st = new ArrayDeque<>();
        public void push(int x) { st.push(x); }
        public int pop() { return bottom(true); }
        public int peek() { return bottom(false); }
        public boolean empty() { return st.isEmpty(); }
        private int bottom(boolean remove) {
            Deque<Integer> tmp = new ArrayDeque<>();
            while (!st.isEmpty()) tmp.push(st.pop());          // reverse
            int v = remove ? tmp.pop() : tmp.peek();
            while (!tmp.isEmpty()) st.push(tmp.pop());          // and back again
            return v;
        }
    }

    static class MyQueue implements Q {
        final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        public void push(int x) { in.push(x); }
        public int pop() { pour(); return out.pop(); }
        public int peek() { pour(); return out.peek(); }
        public boolean empty() { return in.isEmpty() && out.isEmpty(); }
        private void pour() { if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop()); }   // only when out is empty
    }

    public static void main(String[] args) {
        MyQueue q = new MyQueue();
        q.push(1); q.push(2);
        check("peek", 1, q.peek());
        check("pop", 1, q.pop());
        check("empty", false, q.empty());
        Random r = new Random(2);
        for (int run = 0; run < 200; run++) {
            Q b = new MyQueueBrute(), f = new MyQueue();
            ArrayDeque<Integer> ref = new ArrayDeque<>();
            for (int k = 0; k < 30; k++) {
                int op = r.nextInt(3);
                if (op == 0 || ref.isEmpty()) { int x = r.nextInt(100); b.push(x); f.push(x); ref.offer(x); }
                else if (op == 1) { int w = ref.poll(); same("brute pop", w, b.pop()); same("pop", w, f.pop()); }
                else { same("peek", ref.peek(), f.peek()); same("brute peek", ref.peek(), b.peek()); }
                same("empty", ref.isEmpty(), f.empty());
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
