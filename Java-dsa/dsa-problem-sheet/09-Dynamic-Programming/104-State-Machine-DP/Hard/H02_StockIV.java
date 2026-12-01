/*
 * ============================================================================
 *  HARD 02 : BEST TIME TO BUY AND SELL STOCK IV               LeetCode #188
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iv/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java H02_StockIV.java
 * ============================================================================
 *
 *  PROBLEM
 *    At most k transactions. k <= 100, n <= 1000.
 *      k 2, [2,4,1] -> 2        k 2, [3,2,6,5,0,3] -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Generalise Stock III to arrays: buy[t], sell[t] for t = 1..k.
 *        buy[t]  = max(buy[t], sell[t−1] − p)
 *        sell[t] = max(sell[t], buy[t] + p)
 *    Shortcut: a profitable transaction needs at least 2 days, so if k >= n/2 the limit never binds —
 *    answer = Stock II (sum of rises).
 *
 *  APPROACH 1 · RECURSION OVER (day, holding, transactions left)   Time exponential
 *  APPROACH 2 · buy[t]/sell[t] MACHINE                             Time O(n · k)  Space O(k)
 *  APPROACH 3 · + "k >= n/2 -> unlimited" SHORTCUT                 Time O(n · min(k, n/2))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The machine for k transactions is a chain of 2k states; I keep two arrays indexed by transaction
 *     number. If k is at least half the days, the cap is irrelevant and I just add every price rise."
 *
 *  EDGE CASES   k = 0 -> 0; n <= 1 -> 0.
 * ============================================================================
 */

import java.util.*;

public class H02_StockIV {

    static int plain(int[] p, int i, boolean holding, int left) {
        if (i == p.length || (left == 0 && !holding)) return 0;
        int wait = plain(p, i + 1, holding, left);
        if (holding) return Math.max(wait, p[i] + plain(p, i + 1, false, left - 1));
        return Math.max(wait, -p[i] + plain(p, i + 1, true, left));
    }

    static int maxProfit(int k, int[] prices) {
        int n = prices.length;
        if (k >= n / 2) { int s = 0; for (int i = 1; i < n; i++) s += Math.max(0, prices[i] - prices[i - 1]); return s; }
        int[] buy = new int[k + 1], sell = new int[k + 1];
        Arrays.fill(buy, Integer.MIN_VALUE / 2);
        for (int p : prices)
            for (int t = 1; t <= k; t++) {
                buy[t] = Math.max(buy[t], sell[t - 1] - p);
                sell[t] = Math.max(sell[t], buy[t] + p);
            }
        return sell[k];
    }

    public static void main(String[] args) {
        check("example 1", 2, maxProfit(2, new int[]{2, 4, 1}));
        check("example 2", 7, maxProfit(2, new int[]{3, 2, 6, 5, 0, 3}));
        Random r = new Random(521);
        for (int t = 0; t < 300; t++) { int[] p = randArray(r, 1 + r.nextInt(11), 0, 20); int k = r.nextInt(5); same("random", plain(p, 0, false, k), maxProfit(k, p)); }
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
