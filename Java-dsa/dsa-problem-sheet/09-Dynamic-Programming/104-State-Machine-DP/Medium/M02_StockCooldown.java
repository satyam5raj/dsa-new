/*
 * ============================================================================
 *  MEDIUM 02 : BEST TIME TO BUY AND SELL STOCK WITH COOLDOWN  LeetCode #309
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java M02_StockCooldown.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unlimited transactions, one share at a time, and after you SELL you can't buy on the next day.
 *      [1,2,3,0,2] -> 3 (buy, sell, cooldown, buy, sell)        [1] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Three states at the end of each day:
 *        hold = holding a share                 = max(hold, rest − p)    (can only buy from REST)
 *        sold = just sold today (cooling down)  = hold + p
 *        rest = no share, free to buy tomorrow  = max(rest, sold)
 *              ┌──── buy ───► hold ── sell ──► sold
 *            rest ◄──────────────── (cooldown) ──┘
 *    Answer max(sold, rest). All updates use YESTERDAY's values.
 *
 *  APPROACH 1 · RECURSION OVER (day, holding, justSold)   Time O(2^n)
 *  APPROACH 2 · THREE-STATE MACHINE (best)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The cooldown just means you can't go from 'sold' straight to 'hold'. So I keep three states —
 *     holding, just sold, resting — and buys only come from resting."
 *
 *  EDGE CASES   single day; strictly decreasing prices -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_StockCooldown {

    static int plain(int[] p, int i, boolean holding) {
        if (i >= p.length) return 0;
        int wait = plain(p, i + 1, holding);
        if (holding) return Math.max(wait, p[i] + plain(p, i + 2, false));      // sell, skip the cooldown day
        return Math.max(wait, -p[i] + plain(p, i + 1, true));
    }

    static int maxProfit(int[] prices) {
        int hold = Integer.MIN_VALUE / 2, sold = Integer.MIN_VALUE / 2, rest = 0;
        for (int p : prices) {
            int h = hold, s = sold, r = rest;
            hold = Math.max(h, r - p);
            sold = h + p;
            rest = Math.max(r, s);
        }
        return Math.max(sold, rest);
    }

    public static void main(String[] args) {
        check("example 1", 3, maxProfit(new int[]{1, 2, 3, 0, 2}));
        check("example 2", 0, maxProfit(new int[]{1}));
        Random r = new Random(517);
        for (int t = 0; t < 300; t++) { int[] p = randArray(r, 1 + r.nextInt(12), 0, 20); same("random", plain(p, 0, false), maxProfit(p)); }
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
