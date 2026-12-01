/*
 * ============================================================================
 *  HARD 03 : CHECK IF IT IS A GOOD ARRAY                      LeetCode #1250
 *  https://leetcode.com/problems/check-if-it-is-a-good-array/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java H03_GoodArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Good if you can pick a subset and integer multipliers (any sign) so that Σ multiplier · element = 1.
 *      [12,5,7,23] -> true (5·3 + 7·(−2))      [29,6,10] -> true      [3,6] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Bézout generalised: integer combinations of a set are exactly the multiples of gcd(set). Choosing the
 *    whole array gives the smallest gcd, so the array is good iff gcd(all) == 1. (Stop early once it hits 1.)
 *
 *  APPROACH 1 · SEARCH SMALL COEFFICIENTS                Time exponential (only tiny inputs; shown as a check)
 *  APPROACH 2 · gcd OF ALL == 1 (best)                   Time O(n log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Any combination is a multiple of the gcd, and Bézout says the gcd itself is reachable. So 1 is
 *     reachable exactly when the gcd of the array is 1."
 *
 *  EDGE CASES   contains 1 -> true; single element > 1 -> false.
 * ============================================================================
 */

import java.util.*;

public class H03_GoodArray {

    static boolean search(int[] a, int i, int sum, int R) {
        if (i == a.length) return sum == 1;
        for (int c = -R; c <= R; c++) if (search(a, i + 1, sum + c * a[i], R)) return true;
        return false;
    }

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static boolean isGoodArray(int[] nums) { int g = 0; for (int x : nums) { g = gcd(g, x); if (g == 1) return true; } return g == 1; }

    public static void main(String[] args) {
        check("example 1", true, isGoodArray(new int[]{12, 5, 7, 23}));
        check("example 2", true, isGoodArray(new int[]{29, 6, 10}));
        check("example 3", false, isGoodArray(new int[]{3, 6}));
        Random r = new Random(576);
        for (int t = 0; t < 200; t++) { int[] a = randArray(r, 1 + r.nextInt(3), 1, 12); same("random", search(a, 0, 0, 12), isGoodArray(a)); }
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
