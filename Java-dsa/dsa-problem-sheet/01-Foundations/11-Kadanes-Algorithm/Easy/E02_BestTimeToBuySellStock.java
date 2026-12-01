/*
 * ============================================================================
 *  EASY 02 : BEST TIME TO BUY AND SELL STOCK                  LeetCode #121
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java E02_BestTimeToBuySellStock.java
 * ============================================================================
 *
 *  PROBLEM
 *    prices[i] = price on day i. Buy once, sell once later. Max profit (0 if none).
 *      [7,1,5,3,6,4] -> 5   (buy at 1, sell at 6)
 *
 *  HOW TO THINK ABOUT IT
 *    Selling on day i, the best buy is the CHEAPEST day before i:
 *
 *      price    7   1   5   3   6   4
 *      minSoFar 7   1   1   1   1   1
 *      profit   0   0   4   2   5   3     -> 5
 *
 *    Kadane view: profit(buy b, sell s) = sum of daily changes b+1..s. So the
 *    answer is the maximum subarray of the CHANGES (or 0).
 *      changes   -6  4  -2  3  -2    max subarray = 4 - 2 + 3 = 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all (buy, sell) pairs -> O(n^2).
 *    2. One pass with the minimum price so far -> O(n).
 *    3. Mention it's Kadane on price differences — shows you see the pattern.
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)  Space O(1)
 *  APPROACH 2 · MIN PRICE SO FAR (best)                   Time O(n)    Space O(1)
 *  APPROACH 3 · KADANE ON DAILY DIFFERENCES               Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For each sell day, all earlier buy days collapse to one number: the minimum.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try every buy day with every later sell day: O(n^2)."
 *    MinSoFar:"Walk once, keeping the cheapest price seen; today's best profit is today's
 *             price minus that. O(n), O(1)."
 *    Kadane: "Profit equals the sum of daily changes between buy and sell, so it's the
 *             maximum subarray of the differences, floored at 0."
 *
 *  EDGE CASES   prices only fall -> 0; single day -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_BestTimeToBuySellStock {

    static int maxProfitBrute(int[] p) {
        int best = 0;
        for (int b = 0; b < p.length; b++)
            for (int s = b + 1; s < p.length; s++) best = Math.max(best, p[s] - p[b]);
        return best;
    }

    static int maxProfit(int[] p) {
        int minPrice = Integer.MAX_VALUE, best = 0;
        for (int x : p) {
            minPrice = Math.min(minPrice, x);
            best = Math.max(best, x - minPrice);
        }
        return best;
    }

    static int maxProfitKadane(int[] p) {
        int cur = 0, best = 0;
        for (int i = 1; i < p.length; i++) {
            cur = Math.max(0, cur + p[i] - p[i - 1]);   // restart at 0 = "buy today"
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[7,1,5,3,6,4]", 5, maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
        check("[7,6,4,3,1]", 0, maxProfit(new int[]{7, 6, 4, 3, 1}));
        check("[5] single day", 0, maxProfit(new int[]{5}));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 10);
            int want = maxProfitBrute(a);
            same("min so far", want, maxProfit(a));
            same("kadane " + Arrays.toString(a), want, maxProfitKadane(a));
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
