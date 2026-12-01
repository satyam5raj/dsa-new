/*
 * ============================================================================
 *  MEDIUM 03 : MAXIMUM EARNINGS FROM TAXI                     LeetCode #2008
 *  https://leetcode.com/problems/maximum-earnings-from-taxi/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java M03_TaxiEarnings.java
 * ============================================================================
 *
 *  PROBLEM
 *    Points 1..n on a road, drive only forward. rides[i] = [start, end, tip]; earning = end - start +
 *    tip. At most one passenger at a time (drop-off and pick-up at the same point allowed). Maximum
 *    earnings.  n ≤ 10^5, rides ≤ 3·10^4.
 *      n 5, [[2,5,4],[1,5,1]] -> 7       n 20, [[1,6,1],[3,10,2],[10,12,3],[11,12,2],[12,15,2],[13,18,1]] -> 20
 *
 *  HOW TO THINK ABOUT IT
 *    WEIGHTED interval scheduling (values differ) -> DP, not a greedy pick.
 *    dp[p] = best earnings having driven up to point p. dp[p] = dp[p-1] (no ride ends at p), or for each
 *    ride ending at p: dp[start] + (end - start + tip). Group rides by end point. O(n + rides).
 *
 *  APPROACH 1 · ALL SUBSETS OF RIDES (tiny)              Time O(2^m · m log m)
 *  APPROACH 2 · DP OVER ROAD POINTS (best)               Time O(n + m)
 *  (Alternative: sort rides by end + binary search, like LC 1235.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Rides have different values, so I can't just take the earliest finisher. dp over road positions:
 *     either I arrive at p without finishing a ride there, or I finish some ride at p, adding its value
 *     to the best earnings at its start."
 *
 *  EDGE CASES   overlapping rides; rides that touch at endpoints; long sums.
 * ============================================================================
 */

import java.util.*;

public class M03_TaxiEarnings {

    static long brute(int n, int[][] rides) {
        int m = rides.length; long best = 0;
        for (int mask = 0; mask < (1 << m); mask++) {
            List<int[]> l = new ArrayList<>(); for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) l.add(rides[i]);
            l.sort((a, b) -> a[0] - b[0]);
            boolean ok = true; long s = 0;
            for (int i = 0; i < l.size(); i++) { if (i > 0 && l.get(i)[0] < l.get(i - 1)[1]) { ok = false; break; } s += l.get(i)[1] - l.get(i)[0] + l.get(i)[2]; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }

    static long maxTaxiEarnings(int n, int[][] rides) {
        List<List<int[]>> endingAt = new ArrayList<>();
        for (int i = 0; i <= n; i++) endingAt.add(new ArrayList<>());
        for (int[] r : rides) endingAt.get(r[1]).add(r);
        long[] dp = new long[n + 1];
        for (int p = 1; p <= n; p++) {
            dp[p] = dp[p - 1];
            for (int[] r : endingAt.get(p)) dp[p] = Math.max(dp[p], dp[r[0]] + r[1] - r[0] + r[2]);
        }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 7L, maxTaxiEarnings(5, new int[][]{{2, 5, 4}, {1, 5, 1}}));
        check("example 2", 20L, maxTaxiEarnings(20, new int[][]{{1, 6, 1}, {3, 10, 2}, {10, 12, 3}, {11, 12, 2}, {12, 15, 2}, {13, 18, 1}}));
        Random r = new Random(378);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(15), m = r.nextInt(9); int[][] rides = new int[m][];
            for (int i = 0; i < m; i++) { int a = 1 + r.nextInt(n - 1), b = a + 1 + r.nextInt(n - a); rides[i] = new int[]{a, b, r.nextInt(5)}; }
            same("random", brute(n, rides), maxTaxiEarnings(n, rides));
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
