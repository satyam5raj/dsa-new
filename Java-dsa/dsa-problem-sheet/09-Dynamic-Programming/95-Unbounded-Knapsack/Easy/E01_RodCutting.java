/*
 * ============================================================================
 *  EASY 01 : ROD CUTTING                                      GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/rod-cutting0840/1
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java E01_RodCutting.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    A rod of length n; price[i] = price of a piece of length i+1. Cut it into pieces (any lengths, any
 *    number of times — or not at all) to maximise total price.
 *      price [1,5,8,9,10,17,17,20] (n 8) -> 22  (2 + 6: 5 + 17)
 *      price [3,5,8,9,10,17,17,20]       -> 24  (eight pieces of length 1)
 *      price [3] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    The first piece has some length L, then the rest (n − L) is the same problem:
 *        best(len) = max over L = 1..len of price[L−1] + best(len − L),   best(0) = 0
 *    Piece lengths are reusable items -> unbounded knapsack with capacity = rod length.
 *
 *  APPROACH 1 · TRY EVERY FIRST CUT RECURSIVELY          Time O(2^n)
 *  APPROACH 2 · dp OVER LENGTH (best)                    Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Pick the length of the first piece; the remainder is a smaller rod. dp[len] = best over the first
 *     piece. Pieces can repeat, so it's an unbounded knapsack where capacity is the rod length."
 *
 *  EDGE CASES   n = 1; not cutting at all may be best.
 * ============================================================================
 */

import java.util.*;

public class E01_RodCutting {

    static int plain(int[] price, int len) { int best = 0; for (int L = 1; L <= len; L++) best = Math.max(best, price[L - 1] + plain(price, len - L)); return best; }

    static int cutRod(int[] price) {
        int n = price.length; int[] dp = new int[n + 1];
        for (int len = 1; len <= n; len++)
            for (int L = 1; L <= len; L++)
                dp[len] = Math.max(dp[len], price[L - 1] + dp[len - L]);
        return dp[n];
    }

    public static void main(String[] args) {
        check("GFG example 1", 22, cutRod(new int[]{1, 5, 8, 9, 10, 17, 17, 20}));
        check("GFG example 2", 24, cutRod(new int[]{3, 5, 8, 9, 10, 17, 17, 20}));
        check("GFG example 3", 3, cutRod(new int[]{3}));
        Random r = new Random(453);
        for (int t = 0; t < 300; t++) { int[] p = randArray(r, 1 + r.nextInt(14), 1, 30); same("random", plain(p, p.length), cutRod(p)); }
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
