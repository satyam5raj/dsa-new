/*
 * ============================================================================
 *  EASY 02 : FIND CONSECUTIVE INTEGERS FROM A DATA STREAM     LeetCode #2526
 *  https://leetcode.com/problems/find-consecutive-integers-from-a-data-stream/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java E02_DataStream.java
 * ============================================================================
 *
 *  PROBLEM
 *    DataStream(value, k); consec(num) adds num and returns true iff the LAST k numbers are
 *    all equal to value (false while fewer than k numbers have arrived).
 *      value 4, k 3: consec 4 F, 4 F, 4 T, 3 F
 *
 *  HOW TO THINK ABOUT IT
 *    Window of the last k items -> a queue + count of items equal to value: O(1) per call but
 *    O(k) memory. Simpler: the last k all equal value  <=>  the CURRENT RUN of value at the
 *    end of the stream has length >= k. One counter: num == value ? run++ : run = 0.
 *
 *  APPROACH 1 · QUEUE OF THE LAST k + MATCH COUNT        O(1) time, O(k) memory
 *  APPROACH 2 · RUN-LENGTH COUNTER (best)                O(1) time, O(1) memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Queue:   "Keep the last k numbers and how many of them equal value."
 *    Counter: "Count how many values in a row at the end equal the target; any other number resets
 *              it. Answer is run ≥ k."
 *
 *  EDGE CASES   k = 1; long streams (counter can be capped at k).
 * ============================================================================
 */

import java.util.*;

public class E02_DataStream {

    static class QueueDS {
        final int value, k; final Deque<Integer> q = new ArrayDeque<>(); int match = 0;
        QueueDS(int value, int k) { this.value = value; this.k = k; }
        boolean consec(int num) {
            q.addLast(num); if (num == value) match++;
            if (q.size() > k && q.pollFirst() == value) match--;
            return q.size() == k && match == k;
        }
    }

    static class DataStream {
        private final int value, k;
        private int run = 0;
        DataStream(int value, int k) { this.value = value; this.k = k; }
        boolean consec(int num) {
            run = num == value ? Math.min(run + 1, k) : 0;              // capped: never overflows
            return run >= k;
        }
    }

    public static void main(String[] args) {
        DataStream d = new DataStream(4, 3);
        check("example", List.of(false, false, true, false), List.of(d.consec(4), d.consec(4), d.consec(4), d.consec(3)));
        Random r = new Random(217);
        for (int t = 0; t < 100; t++) {
            int v = r.nextInt(3), k = 1 + r.nextInt(4);
            QueueDS a = new QueueDS(v, k); DataStream b = new DataStream(v, k);
            for (int i = 0; i < 50; i++) { int num = r.nextInt(3); same("consec", a.consec(num), b.consec(num)); }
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
