/*
 * ============================================================================
 *  MEDIUM 01 : DESIGN A STACK WITH INCREMENT OPERATION        LeetCode #1381
 *  https://leetcode.com/problems/design-a-stack-with-increment-operation/
 *  Stage 6 · Pattern 62 · Min Stack
 *  Run:  java M01_CustomStack.java
 * ============================================================================
 *
 *  PROBLEM
 *    CustomStack(maxSize); push(x) ignored when full; pop() returns top or -1;
 *    increment(k, val) adds val to the BOTTOM k elements (all if fewer).
 *
 *  HOW TO THINK ABOUT IT
 *    Doing the increment immediately costs O(k). Lazy version: inc[i] = amount still owed to
 *    elements 0..i. increment(k, val): inc[min(k, size) - 1] += val. On pop of index i:
 *        result = stack[i] + inc[i]; pass the debt down: inc[i-1] += inc[i]; inc[i] = 0.
 *    Every element below i also received the increment, so it inherits the debt.
 *
 *        push 1,2,3; increment(2, 100): inc[1] = 100
 *        pop -> 3 + inc[2] (0) = 3;  pop -> 2 + inc[1] (100) = 102, inc[0] += 100;  pop -> 101
 *
 *  APPROACH 1 · APPLY INCREMENT TO k ELEMENTS             increment O(k)
 *  APPROACH 2 · LAZY INCREMENT ARRAY (best)               all O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Eager: "Loop over the bottom k and add."
 *    Lazy:  "Record the increment at the topmost affected index; when that element is popped, add
 *            it and hand the same increment down to the element below."
 *
 *  EDGE CASES   k larger than the size; pop on empty -> -1; push when full.
 * ============================================================================
 */

import java.util.*;

public class M01_CustomStack {

    interface CS { void push(int x); int pop(); void increment(int k, int val); }

    static class Eager implements CS {
        final int[] a; int size = 0;
        Eager(int max) { a = new int[max]; }
        public void push(int x) { if (size < a.length) a[size++] = x; }
        public int pop() { return size == 0 ? -1 : a[--size]; }
        public void increment(int k, int val) { for (int i = 0; i < Math.min(k, size); i++) a[i] += val; }
    }

    static class CustomStack implements CS {
        private final int[] st, inc;
        private int size = 0;
        CustomStack(int maxSize) { st = new int[maxSize]; inc = new int[maxSize]; }
        public void push(int x) { if (size < st.length) st[size++] = x; }
        public int pop() {
            if (size == 0) return -1;
            int i = --size;
            int res = st[i] + inc[i];
            if (i > 0) inc[i - 1] += inc[i];                           // pass the debt down
            inc[i] = 0;
            return res;
        }
        public void increment(int k, int val) { int i = Math.min(k, size) - 1; if (i >= 0) inc[i] += val; }
    }

    public static void main(String[] args) {
        CustomStack s = new CustomStack(3);
        s.push(1); s.push(2);
        List<Integer> got = new ArrayList<>(List.of(s.pop()));
        s.push(2); s.push(3); s.push(4); s.increment(5, 100); s.increment(2, 100);
        got.addAll(List.of(s.pop(), s.pop(), s.pop(), s.pop()));
        check("example", List.of(2, 103, 202, 201, -1), got);
        Random r = new Random(212);
        for (int t = 0; t < 100; t++) {
            int max = 1 + r.nextInt(6);
            CS a = new Eager(max), b = new CustomStack(max);
            for (int op = 0; op < 60; op++) {
                switch (r.nextInt(3)) {
                    case 0 -> { int x = r.nextInt(50); a.push(x); b.push(x); }
                    case 1 -> same("pop", a.pop(), b.pop());
                    default -> { int k = 1 + r.nextInt(8), v = r.nextInt(10); a.increment(k, v); b.increment(k, v); }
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
