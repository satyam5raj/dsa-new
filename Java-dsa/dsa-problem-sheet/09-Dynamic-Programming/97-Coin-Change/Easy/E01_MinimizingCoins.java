/*
 * ============================================================================
 *  EASY 01 : MINIMIZING COINS                                 CSES 1634
 *  https://cses.fi/problemset/task/1634
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java E01_MinimizingCoins.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n coin values (<= 100), target x (<= 10^6). Fewest coins (unlimited supply) summing to x, or -1.
 *      coins [1,5,7], x 11 -> 3   (5+5+1)
 *
 *  HOW TO THINK ABOUT IT
 *    The last coin is one of the n values: dp[a] = 1 + min dp[a − c], dp[0] = 0. Note greedy 7+1+1+1+1
 *    would use 5 coins — the DP is required.
 *
 *  APPROACH 1 · RECURSION OVER THE LAST COIN             Time exponential
 *  APPROACH 2 · dp[amount] (best)                        Time O(n · x)  Space O(x)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every way to make a ends with some coin c, after making a − c optimally. I fill dp from 1 to x;
 *     unreachable amounts stay infinite."
 *
 *  EDGE CASES   x unreachable -> -1; x = 0 -> 0.
 * ============================================================================
 */

import java.util.*;

public class E01_MinimizingCoins {

    static int plain(int[] c, int a) { if (a == 0) return 0; int best = -1; for (int v : c) if (v <= a) { int s = plain(c, a - v); if (s >= 0 && (best < 0 || s + 1 < best)) best = s + 1; } return best; }

    static int minCoins(int[] coins, int x) {
        int INF = Integer.MAX_VALUE; int[] dp = new int[x + 1]; Arrays.fill(dp, INF); dp[0] = 0;
        for (int a = 1; a <= x; a++) for (int c : coins) if (c <= a && dp[a - c] != INF) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        return dp[x] == INF ? -1 : dp[x];
    }

    public static void main(String[] args) {
        check("CSES sample", 3, minCoins(new int[]{1, 5, 7}, 11));
        Random r = new Random(463);
        for (int t = 0; t < 300; t++) { int[] c = r.ints(1 + r.nextInt(3), 2, 9).distinct().toArray(); int x = r.nextInt(22); same("random", plain(c, x), minCoins(c, x)); }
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
