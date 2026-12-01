/*
 * ============================================================================
 *  MEDIUM 01 : POW(X, N)  (divide and conquer view)           LeetCode #50
 *  https://leetcode.com/problems/powx-n/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java M01_PowXN.java
 *  Full write-up: 01-Foundations/01-Time-and-Space-Complexity/Medium/M01_PowXN.java
 * ============================================================================
 *
 *  THE D&C SHAPE
 *    pow(x, n) = pow(x, n/2)^2            (n even)
 *              = pow(x, n/2)^2 * x        (n odd)
 *    Only ONE recursive call (reuse the half!), so T(n) = T(n/2) + O(1) = O(log n).
 *
 *    The classic mistake: calling pow(x, n/2) TWICE -> T(n) = 2T(n/2) + O(1) = O(n),
 *    no better than the loop. Divide and conquer only helps when the halves are
 *    reused or genuinely independent work.
 *
 *  APPROACH 1 · BRUTE FORCE — multiply |n| times          Time O(n)
 *  APPROACH 2 · D&C WITH TWO CALLS (the trap)             Time O(n)
 *  APPROACH 3 · D&C WITH ONE CALL, SQUARE IT (best)       Time O(log n)  Space O(log n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "x^n is (x^(n/2))², times x if n is odd. I compute the half once and square it, so the
 *     exponent halves each call: O(log n). n is converted to long so −2^31 can be negated."
 * ============================================================================
 */

import java.util.*;

public class M01_PowXN {

    static double powLoop(double x, int n) { long N = n; if (N < 0) { x = 1 / x; N = -N; } double r = 1; for (long i = 0; i < N; i++) r *= x; return r; }

    static long calls;
    static double powTwoCalls(double x, long n) {          // T(n) = 2T(n/2): still linear
        calls++;
        if (n == 0) return 1;
        double r = powTwoCalls(x, n / 2) * powTwoCalls(x, n / 2);
        return n % 2 == 0 ? r : r * x;
    }

    static double myPow(double x, int n) {
        long N = n;
        if (N < 0) { x = 1 / x; N = -N; }
        return half(x, N);
    }
    private static double half(double x, long n) {
        calls++;
        if (n == 0) return 1;
        double h = half(x, n / 2);                         // ONE recursive call
        return n % 2 == 0 ? h * h : h * h * x;
    }

    public static void main(String[] args) {
        check("2^10", 1024.0, myPow(2, 10));
        check("2^-2", 0.25, myPow(2, -2));
        check("2^MIN", 0.0, myPow(2, Integer.MIN_VALUE));
        calls = 0; powTwoCalls(1.0001, 1024); long two = calls;
        calls = 0; myPow(1.0001, 1024); long one = calls;
        check("two calls ~ 2n recursions, one call ~ log n", true, two > 1000 && one < 15);
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            double x = (r.nextInt(9) - 4) / 2.0; if (x == 0) x = 1.5;
            int n = r.nextInt(21) - 10;
            same("x=" + x + " n=" + n, powLoop(x, n), myPow(x, n));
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
