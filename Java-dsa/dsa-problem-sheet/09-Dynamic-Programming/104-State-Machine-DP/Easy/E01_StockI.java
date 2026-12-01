/*
 * ============================================================================
 *  EASY 01 : BEST TIME TO BUY AND SELL STOCK  (revisited as a state machine)   LeetCode #121
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java E01_StockI.java
 *  Full write-up (brute pairs, min-so-far, Kadane on differences): 01-Foundations/11-Kadanes-Algorithm/Easy/E02_BestTimeToBuySellStock.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The smallest stock machine: ONE transaction, so once you sell you're done.
 *        hold = max(hold, −p)        (buy today, from a zero balance — only one buy allowed)
 *        done = max(done, hold + p)  (sell today)
 *    Reading "−p" instead of "free − p" is exactly what enforces a single transaction — compare with
 *    Stock II (M01), where the buy comes from the free state.
 *      [7,1,5,3,6,4] -> 5      [7,6,4,3,1] -> 0
 *
 *  APPROACH 1 · ALL (buy, sell) PAIRS                    Time O(n^2)
 *  APPROACH 2 · TWO-STATE MACHINE                        Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Two states: holding (best is the cheapest buy so far, as a negative) and sold (best profit so far).
 *     The buy starts from zero because only one transaction is allowed."
 * ============================================================================
 */

import java.util.*;

public class E01_StockI {

    static int brute(int[] p) { int best = 0; for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) best = Math.max(best, p[j] - p[i]); return best; }

    static int maxProfit(int[] prices) {
        int hold = Integer.MIN_VALUE, done = 0;
        for (int p : prices) { hold = Math.max(hold, -p); done = Math.max(done, hold + p); }
        return done;
    }

    public static void main(String[] args) {
        check("example 1", 5, maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
        check("example 2", 0, maxProfit(new int[]{7, 6, 4, 3, 1}));
        Random r = new Random(515);
        for (int t = 0; t < 400; t++) { int[] p = randArray(r, 1 + r.nextInt(15), 0, 20); same("random", brute(p), maxProfit(p)); }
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
