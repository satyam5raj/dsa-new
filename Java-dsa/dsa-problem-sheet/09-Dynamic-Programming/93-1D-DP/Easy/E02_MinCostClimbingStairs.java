/*
 * ============================================================================
 *  EASY 02 : MIN COST CLIMBING STAIRS  (revisited as 1D DP)   LeetCode #746
 *  https://leetcode.com/problems/min-cost-climbing-stairs/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java E02_MinCostClimbingStairs.java
 *  Full write-up (recursion, memo, table, two vars): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Easy/E01_MinCostClimbingStairs.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Same 1D shape as Climbing Stairs, but optimising instead of counting. A SUFFIX formulation this
 *    time (the other file used prefixes) — both are standard; pick whichever makes base cases easiest:
 *        out[i] = cost[i] + min(out[i+1], out[i+2]),   out[n] = out[n+1] = 0,   answer min(out[0], out[1])
 *      [10,15,20] -> 15      [1,100,1,1,1,100,1,1,100,1] -> 6
 *
 *  APPROACH 1 · RECURSION                                Time O(φ^n)
 *  APPROACH 2 · SUFFIX dp                                Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "out[i] is the cheapest way to finish if I'm standing on i: pay cost[i], then jump 1 or 2."
 * ============================================================================
 */

import java.util.*;

public class E02_MinCostClimbingStairs {

    static int plain(int[] c, int i) { return i >= c.length ? 0 : c[i] + Math.min(plain(c, i + 1), plain(c, i + 2)); }

    static int minCostClimbingStairs(int[] cost) {
        int n = cost.length; int[] out = new int[n + 2];
        for (int i = n - 1; i >= 0; i--) out[i] = cost[i] + Math.min(out[i + 1], out[i + 2]);
        return Math.min(out[0], out[1]);
    }

    public static void main(String[] args) {
        check("example 1", 15, minCostClimbingStairs(new int[]{10, 15, 20}));
        check("example 2", 6, minCostClimbingStairs(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}));
        Random r = new Random(437);
        for (int t = 0; t < 300; t++) { int[] c = randArray(r, 2 + r.nextInt(14), 0, 30); same("random", Math.min(plain(c, 0), plain(c, 1)), minCostClimbingStairs(c)); }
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
