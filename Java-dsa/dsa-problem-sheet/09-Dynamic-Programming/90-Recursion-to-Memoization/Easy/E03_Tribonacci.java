/*
 * ============================================================================
 *  EASY 03 : N-TH TRIBONACCI NUMBER                           LeetCode #1137
 *  https://leetcode.com/problems/n-th-tribonacci-number/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java E03_Tribonacci.java
 * ============================================================================
 *
 *  PROBLEM
 *    T0 = 0, T1 = 1, T2 = 1, T(n+3) = T(n) + T(n+1) + T(n+2). Return Tn (0 <= n <= 37).
 *      n 4 -> 4        n 25 -> 1389537
 *
 *  HOW TO THINK ABOUT IT
 *    The definition IS the recursion; three branches per call makes the plain version blow up even faster
 *    (≈ 1.84^n). Memoize by n, or roll three variables forward.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(1.84^n)
 *  APPROACH 2 · MEMOIZATION                              Time O(n)  Space O(n)
 *  APPROACH 3 · THREE ROLLING VARIABLES                  Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Straight recursion from the definition, then a memo array because T(k) repeats, then since each
 *     term needs only the last three, three variables."
 *
 *  EDGE CASES   n = 0, 1, 2 base cases; n = 37 fits in int.
 * ============================================================================
 */

import java.util.*;

public class E03_Tribonacci {

    static int plain(int n) { return n == 0 ? 0 : n <= 2 ? 1 : plain(n - 1) + plain(n - 2) + plain(n - 3); }

    static int tribonacci(int n) { return memo(n, new Integer[n + 1]); }
    private static int memo(int n, Integer[] m) {
        if (n == 0) return 0;
        if (n <= 2) return 1;
        if (m[n] != null) return m[n];
        return m[n] = memo(n - 1, m) + memo(n - 2, m) + memo(n - 3, m);
    }

    static int rolling(int n) { if (n == 0) return 0; int a = 0, b = 1, c = 1; for (int i = 3; i <= n; i++) { int d = a + b + c; a = b; b = c; c = d; } return n <= 2 ? 1 : c; }

    public static void main(String[] args) {
        check("example 1", 4, tribonacci(4));
        check("example 2", 1389537, tribonacci(25));
        check("n = 37", 2082876103, tribonacci(37));
        for (int n = 0; n <= 25; n++) { int want = plain(n); same("memo", want, tribonacci(n)); same("rolling", want, rolling(n)); }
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
