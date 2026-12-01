/*
 * ============================================================================
 *  MEDIUM 04 : INTEGER BREAK                                  LeetCode #343
 *  https://leetcode.com/problems/integer-break/
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java M04_IntegerBreak.java
 * ============================================================================
 *
 *  PROBLEM
 *    Break n (2 <= n <= 58) into at least two positive integers; maximise their product.
 *      2 -> 1 (1·1)        10 -> 36 (3·3·4)
 *
 *  HOW TO THINK ABOUT IT
 *    Pieces are reusable "items" (any length), product instead of sum:
 *        best[x] = max over first piece j of j · max(x − j, best[x − j])
 *    The inner max handles "stop here" (x − j left unbroken) vs "keep breaking" — needed because the
 *    problem forces at least two pieces only at the top level.
 *    Math: pieces of 3 are optimal (3·3 > 2·2·2, and any piece >= 5 is improved by splitting off a 3);
 *    avoid a leftover 1 by turning 3+1 into 2+2.
 *
 *  APPROACH 1 · RECURSION OVER THE FIRST PIECE           Time exponential
 *  APPROACH 2 · DP OVER x                                Time O(n^2)
 *  APPROACH 3 · AS MANY 3s AS POSSIBLE                   Time O(log n) with fast power / O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:   "For each x, choose the first piece j; the rest is either kept whole or broken further."
 *    Math: "Splitting any part >= 5 into 3 and the rest increases the product, and 3s beat 2s, so use 3s,
 *           fixing a remainder of 1 by using 2·2 instead of 3·1."
 *
 *  EDGE CASES   n = 2 -> 1, n = 3 -> 2 (must split even though 3 alone is larger).
 * ============================================================================
 */

import java.util.*;

public class M04_IntegerBreak {

    static int plain(int x, boolean mustSplit) { int best = mustSplit ? 0 : x; for (int j = 1; j < x; j++) best = Math.max(best, j * plain(x - j, false)); return best; }

    static int integerBreak(int n) {
        int[] best = new int[n + 1];
        for (int x = 2; x <= n; x++)
            for (int j = 1; j < x; j++)
                best[x] = Math.max(best[x], j * Math.max(x - j, best[x - j]));
        return best[n];
    }

    static int threes(int n) {
        if (n <= 3) return n - 1;
        int product = 1;
        while (n > 4) { product *= 3; n -= 3; }
        return product * n;                                  // n is 2, 3 or 4 here
    }

    public static void main(String[] args) {
        check("example 1", 1, integerBreak(2));
        check("example 2", 36, integerBreak(10));
        for (int n = 2; n <= 22; n++) { int want = plain(n, true); same("dp", want, integerBreak(n)); same("threes", want, threes(n)); }
        for (int n = 23; n <= 58; n++) same("dp vs threes", integerBreak(n), threes(n));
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
