/*
 * ============================================================================
 *  MIXED 11 : PAINTING THE WALLS                              LeetCode #2742
 *  https://leetcode.com/problems/painting-the-walls/
 *  Stage 9 · Mixed Test   ->  PATTERN: 0/1 knapsack in disguise
 *  Run:  java X11_PaintingWalls.java
 * ============================================================================
 *
 *  PROBLEM
 *    n walls (<= 500). The paid painter paints wall i in time[i] units for cost[i]. The free painter paints
 *    any wall in 1 unit for free, but only while the paid painter is busy. Minimum total cost to paint all.
 *      cost [1,2,3,2], time [1,2,3,2] -> 3        cost [2,3,4,2], time [1,1,1,1] -> 4
 *
 *  SIGNAL YOU SHOULD SPOT
 *    If the paid painter takes a set P, he's busy Σ_{i∈P} time[i] units, during which the free painter can
 *    do that many other walls. Feasible iff |P| + Σ time[i] >= n, i.e. Σ_{i∈P} (time[i] + 1) >= n.
 *    So each paid wall "covers" time[i] + 1 walls at cost[i]: 0/1 knapsack minimising cost to cover >= n
 *    (cap coverage at n):
 *        dp[c] = min cost to cover c walls;  dp[min(n, c + time[i] + 1)] = min(dp[c] + cost[i])   (c downward)
 *
 *  APPROACH 1 · TRY ALL SUBSETS FOR THE PAID PAINTER     Time O(2^n · n)
 *  APPROACH 2 · 0/1 KNAPSACK ON CAPPED COVERAGE (pattern)   Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Hiring the paid painter for wall i buys that wall plus time[i] free walls. So I need a subset whose
 *     coverage reaches n with minimum cost — a knapsack where the capacity is 'walls covered', capped at n."
 *
 *  EDGE CASES   one wall -> its cost; huge times (cap at n).
 * ============================================================================
 */

import java.util.*;

public class X11_PaintingWalls {

    static int brute(int[] cost, int[] time) {
        int n = cost.length, best = Integer.MAX_VALUE;
        for (int m = 1; m < 1 << n; m++) { int c = 0, cover = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) { c += cost[i]; cover += time[i] + 1; } if (cover >= n) best = Math.min(best, c); }
        return best;
    }

    static int paintWalls(int[] cost, int[] time) {
        int n = cost.length, INF = Integer.MAX_VALUE / 2; int[] dp = new int[n + 1];
        Arrays.fill(dp, INF); dp[0] = 0;
        for (int i = 0; i < n; i++)
            for (int c = n; c >= 0; c--) {
                if (dp[c] == INF) continue;
                int nc = Math.min(n, c + time[i] + 1);
                dp[nc] = Math.min(dp[nc], dp[c] + cost[i]);
            }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 3, paintWalls(new int[]{1, 2, 3, 2}, new int[]{1, 2, 3, 2}));
        check("example 2", 4, paintWalls(new int[]{2, 3, 4, 2}, new int[]{1, 1, 1, 1}));
        Random r = new Random(557);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(10); int[] c = randArray(r, n, 1, 20), tm = randArray(r, n, 1, 4); same("random", brute(c, tm), paintWalls(c, tm)); }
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
