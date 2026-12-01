/*
 * ============================================================================
 *  MEDIUM 04 : MY CALENDAR I                                  LeetCode #729
 *  https://leetcode.com/problems/my-calendar-i/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java M04_MyCalendarI.java
 * ============================================================================
 *
 *  PROBLEM
 *    book(start, end) on half-open [start, end): accept (true) and store it unless it would
 *    overlap an existing booking.
 *      book(10,20) true, book(15,25) false, book(20,30) true
 *
 *  HOW TO THINK ABOUT IT
 *    Accepted bookings never overlap, so they form a sorted chain. A new [s, e) only needs to
 *    be checked against its two NEIGHBOURS in that order:
 *      prev = booking with the largest start <= s  -> must end <= s
 *      next = booking with the smallest start >= s -> must start >= e
 *    TreeMap.floorEntry / ceilingEntry find them in O(log n).
 *
 *  APPROACH 1 · LIST, CHECK EVERY BOOKING                book O(n)
 *  APPROACH 2 · TREEMAP NEIGHBOURS (best)                book O(log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "Half-open intervals overlap iff s < otherEnd and otherStart < e; check all."
 *    Tree: "Keep bookings by start. Only the booking just before s and the one just after can
 *           conflict, so I look up floor and ceiling."
 *
 *  EDGE CASES   back-to-back bookings ([10,20) then [20,30)) are fine.
 * ============================================================================
 */

import java.util.*;

public class M04_MyCalendarI {

    static class ListCal {
        final List<int[]> b = new ArrayList<>();
        boolean book(int s, int e) { for (int[] x : b) if (s < x[1] && x[0] < e) return false; b.add(new int[]{s, e}); return true; }
    }

    static class MyCalendar {
        private final TreeMap<Integer, Integer> cal = new TreeMap<>();
        boolean book(int start, int end) {
            Map.Entry<Integer, Integer> prev = cal.floorEntry(start), next = cal.ceilingEntry(start);
            if (prev != null && prev.getValue() > start) return false;
            if (next != null && next.getKey() < end) return false;
            cal.put(start, end);
            return true;
        }
    }

    public static void main(String[] args) {
        MyCalendar c = new MyCalendar();
        check("example", List.of(true, false, true), List.of(c.book(10, 20), c.book(15, 25), c.book(20, 30)));
        Random r = new Random(188);
        for (int t = 0; t < 100; t++) {
            ListCal a = new ListCal(); MyCalendar b = new MyCalendar();
            for (int op = 0; op < 40; op++) { int s = r.nextInt(100), e = s + 1 + r.nextInt(10); same("book", a.book(s, e), b.book(s, e)); }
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
