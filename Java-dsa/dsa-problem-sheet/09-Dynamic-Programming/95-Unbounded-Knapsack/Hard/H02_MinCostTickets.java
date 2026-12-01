/*
 * ============================================================================
 *  HARD 02 : MINIMUM COST FOR TICKETS                         LeetCode #983
 *  https://leetcode.com/problems/minimum-cost-for-tickets/
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java H02_MinCostTickets.java
 * ============================================================================
 *
 *  PROBLEM
 *    Travel days (strictly increasing, within 1..365). Passes: 1-day costs[0], 7-day costs[1], 30-day
 *    costs[2]; any number of each. Minimum total cost to cover every travel day.
 *      days [1,4,6,7,8,20], costs [2,7,15] -> 11
 *      days [1,2,3,4,5,6,7,8,9,10,30,31], costs [2,7,15] -> 17
 *
 *  HOW TO THINK ABOUT IT
 *    Three reusable "items" (pass lengths) covering a calendar. dp[d] = min cost to cover all travel days
 *    up to day d:
 *        d not a travel day -> dp[d] = dp[d − 1]
 *        else dp[d] = min(dp[d−1] + c1, dp[max(0, d−7)] + c7, dp[max(0, d−30)] + c30)
 *    (The last pass bought ends on day d and started 1, 7 or 30 days earlier.)
 *
 *  APPROACH 1 · RECURSION: AT EACH UNCOVERED TRAVEL DAY, BUY ONE OF THREE PASSES   Time O(3^n)
 *  APPROACH 2 · DP OVER CALENDAR DAYS (best)            Time O(365)  Space O(365)
 *  APPROACH 3 · DP OVER TRAVEL DAYS + TWO POINTERS      Time O(n) — independent of the calendar length
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Look at the last pass covering day d: it's a 1-, 7- or 30-day pass, so the cost is that pass plus
 *     the best cost up to the day before it started. Non-travel days just inherit yesterday's cost."
 *
 *  EDGE CASES   one travel day; the 7-day pass cheaper than the 1-day pass.
 * ============================================================================
 */

import java.util.*;

public class H02_MinCostTickets {

    static int plain(int[] days, int[] costs, int i) {
        if (i == days.length) return 0;
        int best = Integer.MAX_VALUE; int[] len = {1, 7, 30};
        for (int k = 0; k < 3; k++) { int j = i; while (j < days.length && days[j] < days[i] + len[k]) j++; best = Math.min(best, costs[k] + plain(days, costs, j)); }
        return best;
    }

    static int mincostTickets(int[] days, int[] costs) {
        int last = days[days.length - 1];
        boolean[] travel = new boolean[last + 1];
        for (int d : days) travel[d] = true;
        int[] dp = new int[last + 1];
        for (int d = 1; d <= last; d++) {
            if (!travel[d]) { dp[d] = dp[d - 1]; continue; }
            dp[d] = Math.min(dp[d - 1] + costs[0], Math.min(dp[Math.max(0, d - 7)] + costs[1], dp[Math.max(0, d - 30)] + costs[2]));
        }
        return dp[last];
    }

    static int overTravelDays(int[] days, int[] costs) {
        int n = days.length; int[] dp = new int[n + 1];                     // dp[i] = cost to cover days[0..i)
        int p7 = 0, p30 = 0;
        for (int i = 1; i <= n; i++) {
            int d = days[i - 1];
            while (days[p7] <= d - 7) p7++;                                  // first day a 7-day pass ending at d covers
            while (days[p30] <= d - 30) p30++;
            dp[i] = Math.min(dp[i - 1] + costs[0], Math.min(dp[p7] + costs[1], dp[p30] + costs[2]));
        }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 11, mincostTickets(new int[]{1, 4, 6, 7, 8, 20}, new int[]{2, 7, 15}));
        check("example 2", 17, mincostTickets(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 30, 31}, new int[]{2, 7, 15}));
        Random r = new Random(457);
        for (int t = 0; t < 300; t++) {
            int[] days = r.ints(1 + r.nextInt(10), 1, 80).distinct().sorted().toArray(); int[] c = {1 + r.nextInt(5), 1 + r.nextInt(20), 1 + r.nextInt(60)};
            int want = plain(days, c, 0);
            same("calendar", want, mincostTickets(days, c)); same("travel days", want, overTravelDays(days, c));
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
