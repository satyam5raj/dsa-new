/*
 * ============================================================================
 *  EASY 01 : DETERMINE IF TWO EVENTS HAVE CONFLICT            LeetCode #2446
 *  https://leetcode.com/problems/determine-if-two-events-have-conflict/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java E01_EventsConflict.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two inclusive events as "HH:MM" start/end on the same day. Do they intersect (share at
 *    least one minute, endpoints included)?
 *      ["01:15","02:00"], ["02:00","03:00"] -> true      ["10:00","11:00"], ["14:00","15:00"] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Two closed intervals [a1, a2] and [b1, b2] overlap  <=>  a1 <= b2 AND b1 <= a2.
 *    (They DON'T overlap iff one ends before the other starts.)
 *    "HH:MM" strings with leading zeros compare correctly as strings, or convert to minutes.
 *
 *  APPROACH 1 · MARK EVERY MINUTE OF EVENT 1, CHECK EVENT 2    Time O(1440)
 *  APPROACH 2 · OVERLAP FORMULA (best)                         Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Mark:    "Flag every minute of the first event and look for any flagged minute in the second."
 *    Formula: "They intersect unless one finishes before the other starts: start1 ≤ end2 and
 *              start2 ≤ end1."
 *
 *  EDGE CASES   touching endpoints count as a conflict (inclusive); identical events.
 * ============================================================================
 */

import java.util.*;

public class E01_EventsConflict {

    static int min(String t) { return Integer.parseInt(t.substring(0, 2)) * 60 + Integer.parseInt(t.substring(3)); }

    static boolean viaMinutes(String[] e1, String[] e2) {
        boolean[] busy = new boolean[1440];
        for (int m = min(e1[0]); m <= min(e1[1]); m++) busy[m] = true;
        for (int m = min(e2[0]); m <= min(e2[1]); m++) if (busy[m]) return true;
        return false;
    }

    static boolean haveConflict(String[] event1, String[] event2) {
        return event1[0].compareTo(event2[1]) <= 0 && event2[0].compareTo(event1[1]) <= 0;
    }

    static String hhmm(int m) { return String.format("%02d:%02d", m / 60, m % 60); }

    public static void main(String[] args) {
        check("example 1", true, haveConflict(new String[]{"01:15", "02:00"}, new String[]{"02:00", "03:00"}));
        check("example 2", true, haveConflict(new String[]{"01:00", "02:00"}, new String[]{"01:20", "03:00"}));
        check("example 3", false, haveConflict(new String[]{"10:00", "11:00"}, new String[]{"14:00", "15:00"}));
        Random r = new Random(183);
        for (int t = 0; t < 400; t++) {
            int a = r.nextInt(1440), b = a + r.nextInt(1440 - a), c = r.nextInt(1440), d = c + r.nextInt(1440 - c);
            String[] e1 = {hhmm(a), hhmm(b)}, e2 = {hhmm(c), hhmm(d)};
            same("random", viaMinutes(e1, e2), haveConflict(e1, e2));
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
