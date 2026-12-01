/*
 * ============================================================================
 *  MEDIUM 01 : BEST TIME TO BUY AND SELL STOCK II             LeetCode #122
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java M01_StockII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unlimited transactions, hold at most one share at a time (may buy and sell on the same day).
 *    Maximum profit.
 *      [7,1,5,3,6,4] -> 7   (buy 1 sell 5, buy 3 sell 6)        [1,2,3,4,5] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Any profitable holding period [i, j] equals the sum of daily differences inside it, and taking
 *    every POSITIVE daily difference captures every rise without ever losing on a fall. So:
 *        profit = Σ max(0, p[i] - p[i-1])
 *    DP view: hold / free states per day.
 *
 *  APPROACH 1 · DFS OVER BUY / SELL / SKIP DECISIONS     Time O(2^n)
 *  APPROACH 2 · DP WITH HOLD / FREE STATES               Time O(n)  Space O(1)
 *  APPROACH 3 · SUM OF POSITIVE DIFFERENCES (best)       Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "free = max(free, hold + price), hold = max(hold, free − price) each day."
 *    Greedy: "A long climb from a to b is the sum of its daily climbs, so collecting every upward day
 *             gives at least as much as any set of trades."
 *
 *  EDGE CASES   strictly decreasing -> 0; one day.
 * ============================================================================
 */

import java.util.*;

public class M01_StockII {

    static int brute(int[] p) { return dfs(p, 0, false); }
    private static int dfs(int[] p, int i, boolean holding) {
        if (i == p.length) return 0;
        int best = dfs(p, i + 1, holding);
        best = Math.max(best, holding ? p[i] + dfs(p, i + 1, false) : -p[i] + dfs(p, i + 1, true));
        return best;
    }

    static int viaDP(int[] p) { long free = 0, hold = Long.MIN_VALUE / 2; for (int x : p) { long nf = Math.max(free, hold + x); hold = Math.max(hold, free - x); free = nf; } return (int) free; }

    static int maxProfit(int[] prices) {
        int profit = 0;
        for (int i = 1; i < prices.length; i++) profit += Math.max(0, prices[i] - prices[i - 1]);
        return profit;
    }

    public static void main(String[] args) {
        check("example 1", 7, maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
        check("example 2", 4, maxProfit(new int[]{1, 2, 3, 4, 5}));
        check("example 3", 0, maxProfit(new int[]{7, 6, 4, 3, 1}));
        Random r = new Random(364);
        for (int t = 0; t < 300; t++) {
            int[] p = randArray(r, 1 + r.nextInt(12), 0, 20);
            int want = brute(p);
            same("dp", want, viaDP(p));
            same("greedy", want, maxProfit(p));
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
