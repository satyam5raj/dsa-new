/*
 * ============================================================================
 *  HARD 01 : MY CALENDAR III                                  LeetCode #732
 *  https://leetcode.com/problems/my-calendar-iii/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java H01_MyCalendarIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Every booking is accepted. After each book(start, end), return the maximum k such that
 *    some moment is covered by k bookings (k-booking). ≤ 400 calls, times up to 10^9.
 *      book(10,20) 1, (50,60) 1, (10,40) 2, (5,15) 3, (5,10) 3, (25,55) 3
 *
 *  HOW TO THINK ABOUT IT
 *    Max overlap depth = maximum prefix sum of +1/-1 events in time order (sweep line).
 *    TreeMap time -> delta; after each insertion, walk the map: O(n) per call.
 *    For many more calls: a dynamic (sparse) segment tree with range add + global max gives
 *    O(log C) per call — mention it; with ≤ 400 calls the sweep is ideal.
 *
 *  APPROACH 1 · FOR EACH BOOKING START, COUNT COVERING BOOKINGS   book O(n^2)
 *  APPROACH 2 · SWEEP-LINE TREEMAP (best here)                   book O(n)
 *  APPROACH 3 · LAZY SEGMENT TREE ON [0, 1e9]                    book O(log C)  (mention)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "The maximum overlap is reached at some booking's start; count bookings covering each
 *            start."
 *    Sweep: "+1 at start, −1 at end in a sorted map; the largest running total is the answer."
 *    Tree:  "Range-add 1 on [start, end) and keep the maximum in the root of a lazily created
 *            segment tree."
 *
 *  EDGE CASES   back-to-back intervals don't overlap (half-open).
 * ============================================================================
 */

import java.util.*;

public class H01_MyCalendarIII {

    static class Brute {
        final List<int[]> b = new ArrayList<>();
        int book(int s, int e) {
            b.add(new int[]{s, e});
            int best = 0;
            for (int[] x : b) { int c = 0; for (int[] y : b) if (y[0] <= x[0] && x[0] < y[1]) c++; best = Math.max(best, c); }
            return best;
        }
    }

    static class MyCalendarThree {
        private final TreeMap<Integer, Integer> delta = new TreeMap<>();
        int book(int startTime, int endTime) {
            delta.merge(startTime, 1, Integer::sum);
            delta.merge(endTime, -1, Integer::sum);
            int active = 0, best = 0;
            for (int d : delta.values()) { active += d; best = Math.max(best, active); }
            return best;
        }
    }

    public static void main(String[] args) {
        MyCalendarThree c = new MyCalendarThree();
        check("example", List.of(1, 1, 2, 3, 3, 3), List.of(c.book(10, 20), c.book(50, 60), c.book(10, 40), c.book(5, 15), c.book(5, 10), c.book(25, 55)));
        Random r = new Random(190);
        for (int t = 0; t < 100; t++) {
            Brute a = new Brute(); MyCalendarThree b = new MyCalendarThree();
            for (int op = 0; op < 30; op++) { int s = r.nextInt(60), e = s + 1 + r.nextInt(15); same("book", a.book(s, e), b.book(s, e)); }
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
