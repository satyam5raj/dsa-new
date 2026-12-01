/*
 * ============================================================================
 *  HARD 01 : BEST TIME TO BUY AND SELL STOCK III              LeetCode #123
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java H01_StockIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    At most TWO transactions (one share at a time). Max profit. n <= 10^5.
 *      [3,3,5,0,0,3,1,4] -> 6      [1,2,3,4,5] -> 4      [7,6,4,3,1] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Four states in sequence: buy1 -> sell1 -> buy2 -> sell2.
 *        buy1  = max(buy1, −p)
 *        sell1 = max(sell1, buy1 + p)
 *        buy2  = max(buy2, sell1 − p)
 *        sell2 = max(sell2, buy2 + p)
 *    Updating in this order within a day is safe: using today's buy1 in sell1 means "buy and sell the same
 *    day" (profit 0) — harmless.
 *    Alternative: best single trade in prefix [0..i] + best single trade in suffix [i..n−1].
 *
 *  APPROACH 1 · EVERY SPLIT POINT × TWO O(n) PASSES      Time O(n^2)
 *  APPROACH 2 · PREFIX BEST + SUFFIX BEST                Time O(n)  Space O(n)
 *  APPROACH 3 · FOUR-STATE MACHINE (best)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two transactions means the machine has four stages: after first buy, after first sell, after second
 *     buy, after second sell. Each takes the best of staying or advancing from the previous stage."
 *
 *  EDGE CASES   one profitable trade only; no profit.
 * ============================================================================
 */

import java.util.*;

public class H01_StockIII {

    static int one(int[] p, int lo, int hi) { int mn = Integer.MAX_VALUE, best = 0; for (int i = lo; i <= hi; i++) { mn = Math.min(mn, p[i]); best = Math.max(best, p[i] - mn); } return best; }
    static int splits(int[] p) { int best = 0; for (int i = 0; i < p.length; i++) best = Math.max(best, one(p, 0, i) + one(p, i, p.length - 1)); return best; }

    static int prefixSuffix(int[] p) {
        int n = p.length; int[] left = new int[n], right = new int[n];
        int mn = p[0]; for (int i = 1; i < n; i++) { mn = Math.min(mn, p[i]); left[i] = Math.max(left[i - 1], p[i] - mn); }
        int mx = p[n - 1]; for (int i = n - 2; i >= 0; i--) { mx = Math.max(mx, p[i]); right[i] = Math.max(right[i + 1], mx - p[i]); }
        int best = 0; for (int i = 0; i < n; i++) best = Math.max(best, left[i] + right[i]); return best;
    }

    static int maxProfit(int[] prices) {
        int buy1 = Integer.MIN_VALUE, sell1 = 0, buy2 = Integer.MIN_VALUE, sell2 = 0;
        for (int p : prices) {
            buy1 = Math.max(buy1, -p);
            sell1 = Math.max(sell1, buy1 + p);
            buy2 = Math.max(buy2, sell1 - p);
            sell2 = Math.max(sell2, buy2 + p);
        }
        return sell2;
    }

    public static void main(String[] args) {
        check("example 1", 6, maxProfit(new int[]{3, 3, 5, 0, 0, 3, 1, 4}));
        check("example 2", 4, maxProfit(new int[]{1, 2, 3, 4, 5}));
        check("example 3", 0, maxProfit(new int[]{7, 6, 4, 3, 1}));
        Random r = new Random(520);
        for (int t = 0; t < 400; t++) { int[] p = randArray(r, 1 + r.nextInt(15), 0, 20); int want = splits(p); same("prefix/suffix", want, prefixSuffix(p)); same("machine", want, maxProfit(p)); }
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
