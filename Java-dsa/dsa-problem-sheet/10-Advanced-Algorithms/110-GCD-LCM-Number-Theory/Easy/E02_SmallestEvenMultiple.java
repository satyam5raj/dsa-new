/*
 * ============================================================================
 *  EASY 02 : SMALLEST EVEN MULTIPLE                           LeetCode #2413
 *  https://leetcode.com/problems/smallest-even-multiple/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java E02_SmallestEvenMultiple.java
 * ============================================================================
 *
 *  PROBLEM
 *    Smallest positive integer that is a multiple of both 2 and n.
 *      5 -> 10        6 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    That's lcm(n, 2) = n / gcd(n, 2) · 2 -> n if n is even, 2n otherwise.
 *
 *  APPROACH 1 · SCAN MULTIPLES OF n UNTIL EVEN           Time O(1) here (at most 2 steps), O(k) in general
 *  APPROACH 2 · lcm VIA gcd (best, general)              Time O(log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Smallest common multiple = lcm. lcm(a, b) = a / gcd(a, b) · b — divide first so it can't overflow."
 *
 *  EDGE CASES   n = 1 -> 2.
 * ============================================================================
 */

import java.util.*;

public class E02_SmallestEvenMultiple {

    static int scan(int n) { for (int m = n; ; m += n) if (m % 2 == 0) return m; }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static int smallestEvenMultiple(int n) { return n / gcd(n, 2) * 2; }

    public static void main(String[] args) {
        check("example 1", 10, smallestEvenMultiple(5));
        check("example 2", 6, smallestEvenMultiple(6));
        for (int n = 1; n <= 150; n++) same("n=" + n, scan(n), smallestEvenMultiple(n));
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
