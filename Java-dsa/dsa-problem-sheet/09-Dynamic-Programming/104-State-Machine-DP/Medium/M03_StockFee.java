/*
 * ============================================================================
 *  MEDIUM 03 : BEST TIME TO BUY AND SELL STOCK WITH TRANSACTION FEE   LeetCode #714
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java M03_StockFee.java
 * ============================================================================
 *
 *  PROBLEM
 *    Unlimited transactions, one share at a time, each completed transaction pays fee.
 *      [1,3,2,8,4,9], fee 2 -> 8 ((8−1−2) + (9−4−2))        [1,3,7,5,10,3], fee 3 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Stock II's machine with the fee charged on one of the arrows (here: on sell):
 *        hold = max(hold, free − p)       free = max(free, hold + p − fee)
 *    The greedy "sum the rises" no longer works — the fee makes small rises not worth a trade, and
 *    merging adjacent rises into one trade saves fees. The state machine handles it automatically.
 *
 *  APPROACH 1 · RECURSION                                Time O(2^n)
 *  APPROACH 2 · HOLD/FREE WITH FEE (best)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Same two states as unlimited trading; the sell arrow costs the fee. Because each state is the best
 *     so far, the machine decides on its own whether to hold through a dip instead of paying two fees."
 *
 *  EDGE CASES   fee larger than any rise -> 0.
 * ============================================================================
 */

import java.util.*;

public class M03_StockFee {

    static int plain(int[] p, int fee, int i, boolean holding) {
        if (i == p.length) return 0;
        int wait = plain(p, fee, i + 1, holding);
        return Math.max(wait, holding ? p[i] - fee + plain(p, fee, i + 1, false) : -p[i] + plain(p, fee, i + 1, true));
    }

    static int maxProfit(int[] prices, int fee) {
        int hold = Integer.MIN_VALUE / 2, free = 0;
        for (int p : prices) { int h = hold; hold = Math.max(hold, free - p); free = Math.max(free, h + p - fee); }
        return free;
    }

    public static void main(String[] args) {
        check("example 1", 8, maxProfit(new int[]{1, 3, 2, 8, 4, 9}, 2));
        check("example 2", 6, maxProfit(new int[]{1, 3, 7, 5, 10, 3}, 3));
        Random r = new Random(518);
        for (int t = 0; t < 300; t++) { int[] p = randArray(r, 1 + r.nextInt(12), 0, 20); int fee = r.nextInt(5); same("random", plain(p, fee, 0, false), maxProfit(p, fee)); }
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
