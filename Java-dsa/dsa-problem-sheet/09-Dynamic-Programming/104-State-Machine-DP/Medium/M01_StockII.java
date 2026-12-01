/*
 * ============================================================================
 *  MEDIUM 01 : BEST TIME TO BUY AND SELL STOCK II  (revisited as a state machine)   LeetCode #122
 *  https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java M01_StockII.java
 *  Full write-up (recursion, greedy sum of rises): 08-Greedy/82-Greedy-Fundamentals/Medium/M01_StockII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Unlimited transactions, at most one share at a time:
 *        hold = max(hold, free − p)     free = max(free, hold + p)
 *    The greedy "sum every positive day-to-day rise" gives the same answer; the state machine is the
 *    version that GENERALISES (cooldown, fee, k transactions just add states).
 *      [7,1,5,3,6,4] -> 7      [1,2,3,4,5] -> 4      [7,6,4,3,1] -> 0
 *
 *  APPROACH 1 · RECURSION: buy/sell/wait EACH DAY        Time O(2^n)
 *  APPROACH 2 · HOLD/FREE MACHINE                        Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Holding today = held yesterday or bought today from cash. Cash today = had cash or sold today.
 *     Both use yesterday's values; I save hold before overwriting."
 * ============================================================================
 */

import java.util.*;

public class M01_StockII {

    static int plain(int[] p, int i, boolean holding) {
        if (i == p.length) return 0;
        int wait = plain(p, i + 1, holding);
        return Math.max(wait, holding ? p[i] + plain(p, i + 1, false) : -p[i] + plain(p, i + 1, true));
    }

    static int maxProfit(int[] prices) {
        int hold = Integer.MIN_VALUE / 2, free = 0;
        for (int p : prices) { int h = hold; hold = Math.max(hold, free - p); free = Math.max(free, h + p); }
        return free;
    }

    public static void main(String[] args) {
        check("example 1", 7, maxProfit(new int[]{7, 1, 5, 3, 6, 4}));
        check("example 2", 4, maxProfit(new int[]{1, 2, 3, 4, 5}));
        check("example 3", 0, maxProfit(new int[]{7, 6, 4, 3, 1}));
        Random r = new Random(516);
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
