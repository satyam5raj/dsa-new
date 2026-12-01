/*
 * ============================================================================
 *  MEDIUM 01 : CORPORATE FLIGHT BOOKINGS                      LeetCode #1109
 *  https://leetcode.com/problems/corporate-flight-bookings/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java M01_CorporateFlightBookings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Flights 1..n. bookings[i] = [first, last, seats] reserves `seats` on every
 *    flight first..last. Return total seats per flight.
 *      bookings = [[1,2,10],[2,3,20],[2,5,25]], n = 5 -> [10,55,45,25,25]
 *
 *  HOW TO THINK ABOUT IT
 *    This is the textbook difference array:
 *
 *      flight     1    2    3    4    5    (6)
 *      [1,2,10]  +10       -10
 *      [2,3,20]       +20       -20
 *      [2,5,25]       +25                 -25
 *      diff      10   45  -10  -20    0
 *      prefix    10   55   45   25   25
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each booking loop first..last adding seats -> O(n · k).
 *    2. Point out the bottleneck: each booking touches up to n flights.
 *    3. Difference array: two writes per booking, one prefix pass.
 *
 *  APPROACH 1 · BRUTE FORCE — fill every range            Time O(n · k)  Space O(n)
 *  APPROACH 2 · DIFFERENCE ARRAY (best)                   Time O(n + k)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = k = 2·10^4: brute up to 4·10^8 additions; difference array 6·10^4.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Add the seats to every flight in each booking's range: O(n·k)."
 *    Diff:  "I record +seats at first and −seats right after last. A single prefix
 *            sum turns those boundaries into totals per flight: O(n + k). I write the
 *            answer in place in the diff array."
 *
 *  EDGE CASES   last == n (index n+1 must exist or be skipped); single flight.
 * ============================================================================
 */

import java.util.*;

public class M01_CorporateFlightBookings {

    static int[] corpFlightBookingsBrute(int[][] bookings, int n) {
        int[] ans = new int[n];
        for (int[] b : bookings) for (int f = b[0]; f <= b[1]; f++) ans[f - 1] += b[2];
        return ans;
    }

    static int[] corpFlightBookings(int[][] bookings, int n) {
        int[] ans = new int[n];
        for (int[] b : bookings) {
            ans[b[0] - 1] += b[2];
            if (b[1] < n) ans[b[1]] -= b[2];       // b[1] is 1-based last -> index last is "last + 1" 0-based
        }
        for (int i = 1; i < n; i++) ans[i] += ans[i - 1];
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{10, 55, 45, 25, 25}, corpFlightBookings(new int[][]{{1, 2, 10}, {2, 3, 20}, {2, 5, 25}}, 5));
        check("example 2", new int[]{10, 25}, corpFlightBookings(new int[][]{{1, 2, 10}, {2, 2, 15}}, 2));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10);
            int[][] b = new int[1 + r.nextInt(6)][];
            for (int i = 0; i < b.length; i++) { int f = 1 + r.nextInt(n); b[i] = new int[]{f, f + r.nextInt(n - f + 1), 1 + r.nextInt(20)}; }
            same("random #" + t, corpFlightBookingsBrute(b, n), corpFlightBookings(b, n));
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
