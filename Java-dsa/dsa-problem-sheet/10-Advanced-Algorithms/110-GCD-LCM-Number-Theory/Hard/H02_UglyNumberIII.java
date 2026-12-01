/*
 * ============================================================================
 *  HARD 02 : UGLY NUMBER III                                  LeetCode #1201
 *  https://leetcode.com/problems/ugly-number-iii/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java H02_UglyNumberIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Ugly = positive integer divisible by a, b, or c. Return the n-th ugly number (guaranteed <= 2·10^9).
 *      n 3, (2,3,5) -> 4      n 4, (2,3,4) -> 6      n 5, (2,11,13) -> 10
 *
 *  HOW TO THINK ABOUT IT
 *    Same as Nth Magical Number with three sets. Inclusion–exclusion:
 *        f(X) = X/a + X/b + X/c − X/lcm(a,b) − X/lcm(a,c) − X/lcm(b,c) + X/lcm(a,b,c)
 *    lcms can overflow int -> long. Binary search X in [1, 2·10^9].
 *
 *  APPROACH 1 · ITERATE 1, 2, 3, ... COUNTING UGLY NUMBERS   Time O(answer)
 *  APPROACH 2 · BINARY SEARCH + 3-SET INCLUSION–EXCLUSION (best)   Time O(log 2·10^9)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Count numbers up to X divisible by at least one of a, b, c with inclusion–exclusion over the pairwise
 *     and triple lcms, then binary-search the smallest X whose count is n."
 *
 *  EDGE CASES   duplicates among a, b, c; lcm exceeding the search range (fine in long).
 * ============================================================================
 */

import java.util.*;

public class H02_UglyNumberIII {

    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
    static long lcm(long a, long b) { return a / gcd(a, b) * b; }

    static int iterate(int n, int a, int b, int c) { int cnt = 0; for (int x = 1; ; x++) if ((x % a == 0 || x % b == 0 || x % c == 0) && ++cnt == n) return x; }

    static int nthUglyNumber(int n, int a, int b, int c) {
        long ab = lcm(a, b), ac = lcm(a, c), bc = lcm(b, c), abc = lcm(ab, c);
        long lo = 1, hi = 2_000_000_000L;
        while (lo < hi) {
            long x = lo + (hi - lo) / 2;
            long f = x / a + x / b + x / c - x / ab - x / ac - x / bc + x / abc;
            if (f >= n) hi = x; else lo = x + 1;
        }
        return (int) lo;
    }

    public static void main(String[] args) {
        check("example 1", 4, nthUglyNumber(3, 2, 3, 5));
        check("example 2", 6, nthUglyNumber(4, 2, 3, 4));
        check("example 3", 10, nthUglyNumber(5, 2, 11, 13));
        Random r = new Random(575);
        for (int t = 0; t < 400; t++) { int n = 1 + r.nextInt(300), a = 1 + r.nextInt(20), b = 1 + r.nextInt(20), c = 1 + r.nextInt(20); same("random", iterate(n, a, b, c), nthUglyNumber(n, a, b, c)); }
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
