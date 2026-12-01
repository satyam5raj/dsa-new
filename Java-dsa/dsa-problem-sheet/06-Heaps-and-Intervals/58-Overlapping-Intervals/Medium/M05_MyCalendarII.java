/*
 * ============================================================================
 *  MEDIUM 05 : MY CALENDAR II                                 LeetCode #731
 *  https://leetcode.com/problems/my-calendar-ii/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java M05_MyCalendarII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Like My Calendar I, but double bookings are allowed; reject a booking that would cause
 *    a TRIPLE booking (some time covered by 3 events). ≤ 1000 calls.
 *      book(10,20) T, (50,60) T, (10,40) T, (5,15) F, (5,10) T, (25,55) T
 *
 *  HOW TO THINK ABOUT IT
 *    Two lists: all bookings, and the OVERLAPS (regions already double-booked). A new
 *    booking is rejected iff it intersects an existing overlap region. Otherwise add its
 *    intersections with every booking to the overlaps list, then add it. O(n) per call.
 *
 *    Sweep line: TreeMap time -> delta (+1 at start, -1 at end). Add the booking, run the
 *    prefix sum; if it ever reaches 3, undo and reject. O(n) per call but generalises to any
 *    k (My Calendar III uses it to report the max).
 *
 *  APPROACH 1 · BOOKINGS + OVERLAPS LISTS (best for k = 2)   book O(n)
 *  APPROACH 2 · SWEEP-LINE TREEMAP                           book O(n), works for any k
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Lists: "Keep double-booked regions separately. A new event can't touch any of them; if it
 *            doesn't, each overlap it creates with an existing booking becomes a new double region."
 *    Sweep: "Add +1 at start and −1 at end in a sorted map; walk the running total; if it hits 3,
 *            remove the event again and say no."
 *
 *  EDGE CASES   half-open: [5,10) and [10,15) don't overlap.
 * ============================================================================
 */

import java.util.*;

public class M05_MyCalendarII {

    static class Lists {
        final List<int[]> booked = new ArrayList<>(), overlaps = new ArrayList<>();
        boolean book(int s, int e) {
            for (int[] o : overlaps) if (s < o[1] && o[0] < e) return false;
            for (int[] b : booked) if (s < b[1] && b[0] < e) overlaps.add(new int[]{Math.max(s, b[0]), Math.min(e, b[1])});
            booked.add(new int[]{s, e});
            return true;
        }
    }

    static class MyCalendarTwo {
        private final TreeMap<Integer, Integer> delta = new TreeMap<>();
        boolean book(int start, int end) {
            delta.merge(start, 1, Integer::sum);
            delta.merge(end, -1, Integer::sum);
            int active = 0;
            for (int d : delta.values()) {
                active += d;
                if (active >= 3) {                                     // undo
                    delta.merge(start, -1, Integer::sum);
                    delta.merge(end, 1, Integer::sum);
                    return false;
                }
            }
            return true;
        }
    }

    public static void main(String[] args) {
        MyCalendarTwo c = new MyCalendarTwo();
        check("example", List.of(true, true, true, false, true, true),
              List.of(c.book(10, 20), c.book(50, 60), c.book(10, 40), c.book(5, 15), c.book(5, 10), c.book(25, 55)));
        Random r = new Random(189);
        for (int t = 0; t < 100; t++) {
            Lists a = new Lists(); MyCalendarTwo b = new MyCalendarTwo();
            for (int op = 0; op < 40; op++) { int s = r.nextInt(60), e = s + 1 + r.nextInt(15); same("book", a.book(s, e), b.book(s, e)); }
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
