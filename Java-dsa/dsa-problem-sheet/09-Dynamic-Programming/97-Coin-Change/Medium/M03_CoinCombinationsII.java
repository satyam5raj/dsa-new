/*
 * ============================================================================
 *  MEDIUM 03 : COIN COMBINATIONS II                           CSES 1636
 *  https://cses.fi/problemset/task/1636
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java M03_CoinCombinationsII.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Count the UNORDERED ways (multisets) to produce sum x from coin values, mod 1e9+7. n <= 100, x <= 10^6.
 *      coins [2,3,5], x 9 -> 3   (2+2+5, 3+3+3, 2+2+2+3)
 *
 *  HOW TO THINK ABOUT IT
 *    Same as Coin Combinations I except order doesn't matter -> coins in the OUTER loop. Contrast the two
 *    CSES problems side by side: identical recurrence, swapped loops, 8 vs 3 on the same sample.
 *
 *  APPROACH 1 · RECURSION WITH A NON-DECREASING COIN INDEX   Time exponential
 *  APPROACH 2 · COINS-OUTER dp (best)                        Time O(n · x)  Space O(x)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "To count each multiset once I add coin types one at a time; after a type is processed, dp holds
 *     the counts using only types so far. That fixes the order inside every combination."
 *
 *  EDGE CASES   x = 0 -> 1.
 * ============================================================================
 */

import java.util.*;

public class M03_CoinCombinationsII {

    static final int MOD = 1_000_000_007;

    static long plain(int[] c, int i, int a) { if (a == 0) return 1; long w = 0; for (int j = i; j < c.length; j++) if (c[j] <= a) w += plain(c, j, a - c[j]); return w; }

    static int unorderedWays(int[] coins, int x) {
        int[] ways = new int[x + 1]; ways[0] = 1;
        for (int c : coins)
            for (int a = c; a <= x; a++) ways[a] = (ways[a] + ways[a - c]) % MOD;
        return ways[x];
    }

    public static void main(String[] args) {
        check("CSES sample", 3, unorderedWays(new int[]{2, 3, 5}, 9));
        Random r = new Random(467);
        for (int t = 0; t < 300; t++) { int[] c = r.ints(1 + r.nextInt(4), 1, 9).distinct().toArray(); int x = r.nextInt(30); same("random", (int) (plain(c, 0, x) % MOD), unorderedWays(c, x)); }
        int[] many = new int[100]; for (int i = 0; i < 100; i++) many[i] = i + 1;
        check("n 100, x 10^6 (fast)", true, unorderedWays(many, 1_000_000) >= 0);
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
