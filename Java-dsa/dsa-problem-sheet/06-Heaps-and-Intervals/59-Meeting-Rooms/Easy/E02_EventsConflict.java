/*
 * ============================================================================
 *  EASY 02 : DETERMINE IF TWO EVENTS HAVE CONFLICT  (revisited)   LeetCode #2446
 *  https://leetcode.com/problems/determine-if-two-events-have-conflict/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java E02_EventsConflict.java
 *  Full write-up: 06-Heaps-and-Intervals/58-Overlapping-Intervals/Easy/E01_EventsConflict.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    It's Meeting Rooms (LC 252) with exactly two meetings and INCLUSIVE ends. "Sort by start,
 *    compare neighbours" becomes: put the earlier-starting event first; conflict iff the later
 *    one starts at or before the earlier one ends.
 *
 *  APPROACH 1 · OVERLAP FORMULA                          Time O(1)
 *  APPROACH 2 · "SORT" TWO EVENTS + NEIGHBOUR CHECK      Time O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Order the two events by start; they conflict if the second starts no later than the first
 *     ends (inclusive)."
 * ============================================================================
 */

import java.util.*;

public class E02_EventsConflict {

    static boolean formula(String[] a, String[] b) { return a[0].compareTo(b[1]) <= 0 && b[0].compareTo(a[1]) <= 0; }

    static boolean haveConflict(String[] event1, String[] event2) {
        String[] first = event1[0].compareTo(event2[0]) <= 0 ? event1 : event2, second = first == event1 ? event2 : event1;
        return second[0].compareTo(first[1]) <= 0;
    }

    static String hhmm(int m) { return String.format("%02d:%02d", m / 60, m % 60); }

    public static void main(String[] args) {
        check("example 1", true, haveConflict(new String[]{"01:15", "02:00"}, new String[]{"02:00", "03:00"}));
        check("example 3", false, haveConflict(new String[]{"10:00", "11:00"}, new String[]{"14:00", "15:00"}));
        Random r = new Random(193);
        for (int t = 0; t < 400; t++) {
            int a = r.nextInt(1440), b = a + r.nextInt(1440 - a), c = r.nextInt(1440), d = c + r.nextInt(1440 - c);
            String[] e1 = {hhmm(a), hhmm(b)}, e2 = {hhmm(c), hhmm(d)};
            same("random", formula(e1, e2), haveConflict(e1, e2));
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
