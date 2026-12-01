/*
 * ============================================================================
 *  EASY 02 : COIN COMBINATIONS I                              CSES 1635
 *  https://cses.fi/problemset/task/1635
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java E02_CoinCombinationsI.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Count the ORDERED ways (sequences) to produce sum x from coin values, mod 1e9+7.
 *      coins [2,3,5], x 9 -> 8   (2+2+5, 2+5+2, 5+2+2, 3+3+3, 2+2+2+3, 2+2+3+2, 2+3+2+2, 3+2+2+2)
 *
 *  HOW TO THINK ABOUT IT
 *    The LAST coin of the sequence can be any c: ways[a] = Σ ways[a − c], ways[0] = 1.
 *    Amount in the OUTER loop — at every amount every coin is allowed to be last, so all orders count.
 *
 *  APPROACH 1 · RECURSION OVER THE NEXT COIN             Time exponential
 *  APPROACH 2 · AMOUNT-OUTER dp (best)                   Time O(n · x)  Space O(x)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A sequence summing to a ends with some coin c, preceded by any sequence summing to a − c. Summing
 *     over c counts every order — exactly what's asked."
 *
 *  EDGE CASES   x smaller than every coin -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_CoinCombinationsI {

    static final int MOD = 1_000_000_007;

    static long plain(int[] c, int a) { if (a == 0) return 1; long w = 0; for (int v : c) if (v <= a) w += plain(c, a - v); return w; }

    static int orderedWays(int[] coins, int x) {
        int[] ways = new int[x + 1]; ways[0] = 1;
        for (int a = 1; a <= x; a++)
            for (int c : coins) if (c <= a) ways[a] = (ways[a] + ways[a - c]) % MOD;
        return ways[x];
    }

    public static void main(String[] args) {
        check("CSES sample", 8, orderedWays(new int[]{2, 3, 5}, 9));
        Random r = new Random(464);
        for (int t = 0; t < 300; t++) { int[] c = r.ints(1 + r.nextInt(3), 1, 7).distinct().toArray(); int x = r.nextInt(18); same("random", (int) (plain(c, x) % MOD), orderedWays(c, x)); }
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
