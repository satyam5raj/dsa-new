/*
 * ============================================================================
 *  MEDIUM 01 : POW(X, N)  (shrinking faster)                  LeetCode #50
 *  https://leetcode.com/problems/powx-n/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java M01_PowXN.java
 *  Full write-up: 01-Foundations/01-Time-and-Space-Complexity/Medium/M01_PowXN.java
 * ============================================================================
 *
 *  TWO RECURSIONS, SAME ANSWER, VERY DIFFERENT COST
 *    pow(x, n) = x · pow(x, n - 1)           depth n      -> StackOverflowError for n = 10^6
 *    pow(x, n) = pow(x, n / 2)^2 (· x)       depth log n  -> 31 frames for n = 2^31
 *
 *    The lesson of this pattern: a recursion is only as good as how fast it shrinks
 *    the input. Reduce by HALF whenever the structure allows it.
 *
 *  APPROACH 1 · RECURSE ON n - 1                          Time O(n)      Space O(n) stack (overflows)
 *  APPROACH 2 · RECURSE ON n / 2 (best)                   Time O(log n)  Space O(log n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "x^n = x · x^(n−1) is correct but n frames deep. Using x^n = (x^(n/2))², with one extra x
 *     for odd n, the exponent halves every call, so only log n frames. I use a long for n so
 *     −2^31 can be negated."
 * ============================================================================
 */

import java.util.*;

public class M01_PowXN {

    static double powLinear(double x, long n) { return n == 0 ? 1 : x * powLinear(x, n - 1); }

    static double myPow(double x, int n) {
        long N = n;
        if (N < 0) { x = 1 / x; N = -N; }
        return half(x, N);
    }
    private static double half(double x, long n) {
        if (n == 0) return 1;
        double h = half(x, n / 2);
        return n % 2 == 0 ? h * h : h * h * x;
    }

    public static void main(String[] args) {
        check("2^10", 1024.0, myPow(2, 10));
        check("2^-2", 0.25, myPow(2, -2));
        boolean overflow = false;
        try { powLinear(1.0000001, 1_000_000); } catch (StackOverflowError e) { overflow = true; }
        check("n-1 recursion overflows the stack for n = 10^6", true, overflow);
        check("n/2 recursion handles n = 2^31 - 1", 1.0, myPow(1.0, Integer.MAX_VALUE));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            double x = (r.nextInt(9) - 4) / 2.0; if (x == 0) x = 1.5;
            int n = r.nextInt(21);
            same("x=" + x + " n=" + n, powLinear(x, n), myPow(x, n));
        }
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
