/*
 * ============================================================================
 *  MEDIUM 05 : MINIMUM TIME TO COMPLETE TRIPS                 LeetCode #2187
 *  https://leetcode.com/problems/minimum-time-to-complete-trips/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java M05_MinTimeCompleteTrips.java
 * ============================================================================
 *
 *  PROBLEM
 *    Bus i completes a trip every time[i] units, running independently. Minimum
 *    time so that the total number of trips is >= totalTrips.
 *      time [1,2,3], totalTrips 5 -> 3   (at t=3: 3 + 1 + 1 = 5)
 *
 *  HOW TO THINK ABOUT IT
 *    trips(T) = Σ floor(T / time[i]) never decreases as T grows -> monotone.
 *    Range: [1, min(time) · totalTrips] (the fastest bus alone could do it all).
 *
 *      T        1  2  3  4
 *      trips    1  3  5  7     need 5 -> T = 3
 *
 *    Overflow: the upper bound can be 10^7 · 10^7 = 10^14 -> long everywhere.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: simulate T = 1, 2, 3, ... -> O(answer · n), answer up to 10^14.
 *    2. Binary search T in [1, min·totalTrips] -> O(n log(min·totalTrips)).
 *    3. Early exit inside trips(T) once the count reaches totalTrips.
 *
 *  APPROACH 1 · BRUTE FORCE — step time forward           Time O(answer · n)
 *  APPROACH 2 · BINARY SEARCH ON TIME (best)              Time O(n log(min · totalTrips))
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The answer space is 10^14 wide; binary search needs ~47 checks.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Advance time one unit at a time counting trips: far too slow for 10^14."
 *    Binary: "Trips completed by time T is Σ T / time[i], which only grows with T. I binary
 *             search the smallest T with at least totalTrips, between 1 and the fastest bus
 *             time × totalTrips, using long and stopping the sum early when it's enough."
 *
 *  EDGE CASES   one bus; huge totalTrips (long); identical buses.
 * ============================================================================
 */

import java.util.*;

public class M05_MinTimeCompleteTrips {

    static boolean enough(int[] time, long T, long totalTrips) {
        long trips = 0;
        for (int t : time) if ((trips += T / t) >= totalTrips) return true;   // early exit avoids overflow too
        return false;
    }

    static long minimumTimeBrute(int[] time, int totalTrips) {
        for (long T = 1; ; T++) if (enough(time, T, totalTrips)) return T;
    }

    static long minimumTime(int[] time, int totalTrips) {
        long lo = 1, hi = (long) Arrays.stream(time).min().getAsInt() * totalTrips;
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (enough(time, mid, totalTrips)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[1,2,3] trips=5", 3L, minimumTime(new int[]{1, 2, 3}, 5));
        check("[2] trips=1", 2L, minimumTime(new int[]{2}, 1));
        check("huge (long)", 100000000000000L, minimumTime(new int[]{10000000}, 10000000));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] time = randArray(r, 1 + r.nextInt(5), 1, 10);
            int trips = 1 + r.nextInt(30);
            same(Arrays.toString(time) + " trips=" + trips, minimumTimeBrute(time, trips), minimumTime(time, trips));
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
