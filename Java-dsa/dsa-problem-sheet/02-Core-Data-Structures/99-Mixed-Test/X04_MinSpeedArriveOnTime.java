/*
 * ============================================================================
 *  MIXED 04 : MINIMUM SPEED TO ARRIVE ON TIME                 LeetCode #1870
 *  https://leetcode.com/problems/minimum-speed-to-arrive-on-time/
 *  Stage 2 · Mixed Test   ->  PATTERN: Binary Search on Answer
 *  Run:  java X04_MinSpeedArriveOnTime.java
 * ============================================================================
 *
 *  PROBLEM
 *    Ride n trains in order with distances dist[i], all at the same integer speed.
 *    Each train except the last departs only at an integer hour (so you wait: the
 *    time of trains 0..n-2 is rounded UP). Minimum speed to arrive within `hour`
 *    (a decimal with at most 2 digits), or -1. Answer <= 10^7.
 *      dist [1,3,2], hour 6 -> 1      hour 2.7 -> 3      hour 1.9 -> -1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Minimum speed such that we arrive in time", and faster is never slower ->
 *    binary search on speed with a simulation check.
 *
 *  HOW TO THINK ABOUT IT
 *    time(s) = Σ_{i<n-1} ceil(dist[i] / s) + dist[n-1] / s.
 *    Avoid floating point: hour has 2 decimals, so let H = round(hour·100) and test
 *        (wholeHours · s + dist[n-1]) · 100 <= H · s       (multiply both sides by s)
 *    Impossible when hour <= n - 1 (each of the first n-1 trains takes >= 1 hour and
 *    the last takes > 0).
 *
 *  APPROACH 1 · BRUTE FORCE — try speeds 1, 2, 3, ...     Time O(10^7 · n)
 *  APPROACH 2 · BINARY SEARCH ON SPEED (best)             Time O(n log 10^7)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Increase the speed until the simulated time fits: up to 10^7 simulations."
 *    Best:  "Total time decreases as speed increases, so I binary search speed in [1, 10^7].
 *            The check rounds up every leg except the last. I keep it in integers by scaling
 *            the hour by 100 and multiplying through by the speed."
 *
 *  EDGE CASES   hour <= n-1 -> -1; one train; decimals like 2.01.
 * ============================================================================
 */

import java.util.*;

public class X04_MinSpeedArriveOnTime {

    static boolean onTime(int[] dist, long H, long s) {
        long whole = 0;
        for (int i = 0; i < dist.length - 1; i++) whole += (dist[i] + s - 1) / s;     // rounded-up legs
        return (whole * s + dist[dist.length - 1]) * 100 <= H * s;                  // exact compare
    }

    static int minSpeedBrute(int[] dist, double hour) {
        long H = Math.round(hour * 100);
        for (long s = 1; s <= 2000; s++) if (onTime(dist, H, s)) return (int) s;   // tests keep answers small
        return -1;
    }

    static int minSpeedOnTime(int[] dist, double hour) {
        long H = Math.round(hour * 100);
        if (H <= (long) (dist.length - 1) * 100) return -1;
        long lo = 1, hi = 10_000_000;
        if (!onTime(dist, H, hi)) return -1;
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (onTime(dist, H, mid)) hi = mid; else lo = mid + 1;
        }
        return (int) lo;
    }

    public static void main(String[] args) {
        check("[1,3,2] hour 6", 1, minSpeedOnTime(new int[]{1, 3, 2}, 6));
        check("[1,3,2] hour 2.7", 3, minSpeedOnTime(new int[]{1, 3, 2}, 2.7));
        check("[1,3,2] hour 1.9", -1, minSpeedOnTime(new int[]{1, 3, 2}, 1.9));
        check("[1,1,100000] hour 2.01", 10000000, minSpeedOnTime(new int[]{1, 1, 100000}, 2.01));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] d = randArray(r, 1 + r.nextInt(5), 1, 30);
            double hour = (d.length - 1) + 0.01 * (1 + r.nextInt(500));
            int want = minSpeedBrute(d, hour);
            if (want == -1) continue;                       // brute only searches small speeds
            same(Arrays.toString(d) + " hour=" + hour, want, minSpeedOnTime(d, hour));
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
