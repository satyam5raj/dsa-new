/*
 * ============================================================================
 *  EASY 01 : MIN STACK                                        LeetCode #155
 *  https://leetcode.com/problems/min-stack/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java E01_MinStack.java
 * ============================================================================
 *
 *  PROBLEM
 *    push, pop, top, getMin — all O(1).
 *      push -2, 0, -3; getMin -3; pop; top 0; getMin -2
 *
 *  HOW TO THINK ABOUT IT
 *    The min of the stack below a given element is fixed while that element is in the stack.
 *    Store it alongside: entry = (value, minSoFar).
 *    Space-saver: a SECOND stack holding only new minimums (push when x <= current min; pop
 *    when the popped value equals the current min). Use <= so duplicates of the min work.
 *
 *  APPROACH 1 · SCAN THE STACK ON getMin                 getMin O(n)
 *  APPROACH 2 · (value, minSoFar) PAIRS (best simple)    all O(1), 2n ints
 *  APPROACH 3 · AUXILIARY STACK OF MINIMUMS              all O(1), fewer entries
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "getMin walks the whole stack."
 *    Pairs: "Each element remembers the minimum at the moment it was pushed; getMin reads the top."
 *    Aux:   "A second stack holds the running minimums; push to it when the new value is ≤ its top,
 *            pop from it when the popped value equals its top."
 *
 *  EDGE CASES   duplicate minimums; negative values; Integer.MIN_VALUE.
 * ============================================================================
 */

import java.util.*;

public class E01_MinStack {

    interface MS { void push(int v); void pop(); int top(); int getMin(); }

    static class Scan implements MS {
        final Deque<Integer> st = new ArrayDeque<>();
        public void push(int v) { st.push(v); } public void pop() { st.pop(); } public int top() { return st.peek(); }
        public int getMin() { int m = Integer.MAX_VALUE; for (int x : st) m = Math.min(m, x); return m; }
    }

    static class MinStack implements MS {
        private final Deque<int[]> st = new ArrayDeque<>();
        public void push(int val) { st.push(new int[]{val, st.isEmpty() ? val : Math.min(val, st.peek()[1])}); }
        public void pop() { st.pop(); }
        public int top() { return st.peek()[0]; }
        public int getMin() { return st.peek()[1]; }
    }

    static class AuxStack implements MS {
        final Deque<Integer> st = new ArrayDeque<>(), mins = new ArrayDeque<>();
        public void push(int v) { st.push(v); if (mins.isEmpty() || v <= mins.peek()) mins.push(v); }
        public void pop() { if (st.pop().equals(mins.peek())) mins.pop(); }
        public int top() { return st.peek(); }
        public int getMin() { return mins.peek(); }
    }

    public static void main(String[] args) {
        MinStack m = new MinStack();
        m.push(-2); m.push(0); m.push(-3);
        int a = m.getMin(); m.pop();
        check("example", List.of(-3, 0, -2), List.of(a, m.top(), m.getMin()));
        Random r = new Random(210);
        for (int t = 0; t < 100; t++) {
            MS x = new Scan(), y = new MinStack(), z = new AuxStack();
            int size = 0;
            for (int op = 0; op < 60; op++) {
                if (size == 0 || r.nextInt(3) > 0) { int v = r.nextInt(11) - 5; x.push(v); y.push(v); z.push(v); size++; }
                else { x.pop(); y.pop(); z.pop(); size--; }
                if (size > 0) { same("pair min", x.getMin(), y.getMin()); same("aux min", x.getMin(), z.getMin()); same("top", x.top(), y.top()); }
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
