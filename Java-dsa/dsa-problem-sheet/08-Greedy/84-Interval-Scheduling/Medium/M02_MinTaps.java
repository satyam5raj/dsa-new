/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM NUMBER OF TAPS TO OPEN TO WATER A GARDEN   LeetCode #1326
 *  https://leetcode.com/problems/minimum-number-of-taps-to-open-to-water-a-garden/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java M02_MinTaps.java
 * ============================================================================
 *
 *  PROBLEM
 *    Garden [0, n]; tap i at position i waters [i - ranges[i], i + ranges[i]]. Minimum taps to water the
 *    whole garden, or -1.
 *      n 5, ranges [3,4,1,1,0,0] -> 1        n 3, ranges [0,0,0,0] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Each tap is an interval clipped to [0, n] -> exactly Video Stitching: best[l] = max right end of
 *    taps whose clipped interval starts at l; farthest-reach greedy.
 *
 *  APPROACH 1 · DP OVER POSITIONS                        Time O(n · n)
 *  APPROACH 2 · INTERVALS + FARTHEST-REACH GREEDY (best) Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Turn each tap into the interval it covers; covering [0, n] with the fewest intervals is the
 *     farthest-reach greedy from Jump Game II."
 *
 *  EDGE CASES   taps with range 0 cover only a point (useless for length); gaps.
 * ============================================================================
 */

import java.util.*;

public class M02_MinTaps {

    static int viaDP(int n, int[] ranges) {
        int INF = 1_000_000; int[] dp = new int[n + 1]; Arrays.fill(dp, INF); dp[0] = 0;
        for (int i = 0; i <= n; i++) {
            int l = Math.max(0, i - ranges[i]), rr = Math.min(n, i + ranges[i]);
            for (int j = l + 1; j <= rr; j++) if (dp[l] + 1 < dp[j]) dp[j] = dp[l] + 1;
        }
        return dp[n] >= INF ? -1 : dp[n];
    }

    static int minTaps(int n, int[] ranges) {
        int[] best = new int[n + 1];
        for (int i = 0; i <= n; i++) { int l = Math.max(0, i - ranges[i]); best[l] = Math.max(best[l], Math.min(n, i + ranges[i])); }
        int taps = 0, curEnd = 0, farthest = 0;
        for (int s = 0; s < n; s++) {
            farthest = Math.max(farthest, best[s]);
            if (s == curEnd) {
                if (farthest <= s) return -1;
                taps++; curEnd = farthest;
            }
        }
        return taps;
    }

    public static void main(String[] args) {
        check("example 1", 1, minTaps(5, new int[]{3, 4, 1, 1, 0, 0}));
        check("example 2", -1, minTaps(3, new int[]{0, 0, 0, 0}));
        Random r = new Random(377);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); int[] rg = randArray(r, n + 1, 0, 4);
            same("random", viaDP(n, rg), minTaps(n, rg));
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
