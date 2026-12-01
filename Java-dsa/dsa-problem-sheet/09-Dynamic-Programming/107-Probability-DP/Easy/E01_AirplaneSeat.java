/*
 * ============================================================================
 *  EASY 01 : AIRPLANE SEAT ASSIGNMENT PROBABILITY             LeetCode #1227
 *  https://leetcode.com/problems/airplane-seat-assignment-probability/
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java E01_AirplaneSeat.java
 * ============================================================================
 *
 *  PROBLEM
 *    n passengers, n seats. Passenger 1 lost their ticket and sits in a uniformly random seat. Everyone else
 *    takes their own seat if free, otherwise a uniformly random free seat. Probability that passenger n
 *    gets their own seat?
 *      n 1 -> 1.0        n 2 -> 0.5
 *
 *  HOW TO THINK ABOUT IT
 *    f(n) = P(last passenger gets own seat). Passenger 1 picks:
 *      seat 1 (prob 1/n)            -> everyone is fine: 1
 *      seat n (prob 1/n)            -> last passenger loses: 0
 *      seat k, 1 < k < n (prob 1/n) -> passengers 2..k−1 sit normally; passenger k is now "the lost one"
 *                                      among n − k + 1 remaining -> f(n − k + 1)
 *    f(n) = 1/n · (1 + Σ_{m=2..n−1} f(m)). Computing it shows f(n) = 1/2 for every n >= 2.
 *    Intuition: the process ends the moment someone takes seat 1 or seat n, and those two are symmetric.
 *
 *  APPROACH 1 · SIMULATE ALL SEATINGS EXACTLY (recursion over free seats)   Time exponential
 *  APPROACH 2 · RECURRENCE f(n) WITH A RUNNING SUM                          Time O(n)
 *  APPROACH 3 · CLOSED FORM: 1 if n == 1 else 0.5                           Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whenever someone has to choose randomly, seat 1 and seat n are equally likely to be taken first, and
 *     only that decides the outcome. So for n >= 2 it's exactly one half; the recurrence confirms it."
 *
 *  EDGE CASES   n = 1 -> 1.
 * ============================================================================
 */

import java.util.*;

public class E01_AirplaneSeat {

    // Exact probability over all random choices; seats/passengers 0..n−1, `free` = bitmask of free seats.
    static double simulate(int n, int passenger, int free) {
        if (passenger == n - 1) return (free >> (n - 1) & 1) == 1 ? 1.0 : 0.0;
        if (passenger > 0 && (free >> passenger & 1) == 1) return simulate(n, passenger + 1, free & ~(1 << passenger));
        int cnt = Integer.bitCount(free); double p = 0;
        for (int s = 0; s < n; s++) if ((free >> s & 1) == 1) p += simulate(n, passenger + 1, free & ~(1 << s)) / cnt;
        return p;
    }

    static double recurrence(int n) {
        if (n == 1) return 1.0;
        double[] f = new double[n + 1]; double sum = 0;                    // sum of f(2..m−1)
        for (int m = 2; m <= n; m++) { f[m] = (1 + sum) / m; sum += f[m]; }
        return f[n];
    }

    static double nthPersonGetsNthSeat(int n) { return n == 1 ? 1.0 : 0.5; }

    public static void main(String[] args) {
        check("example 1", 1.0, nthPersonGetsNthSeat(1));
        check("example 2", 0.5, nthPersonGetsNthSeat(2));
        for (int n = 1; n <= 9; n++) { double want = simulate(n, 0, (1 << n) - 1); same("recurrence n=" + n, true, Math.abs(want - recurrence(n)) < 1e-9); same("closed n=" + n, true, Math.abs(want - nthPersonGetsNthSeat(n)) < 1e-9); }
        check("recurrence n = 10^5", true, Math.abs(recurrence(100000) - 0.5) < 1e-9);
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
