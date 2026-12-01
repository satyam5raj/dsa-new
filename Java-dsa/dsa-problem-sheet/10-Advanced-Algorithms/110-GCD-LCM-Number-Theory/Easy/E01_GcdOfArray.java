/*
 * ============================================================================
 *  EASY 01 : FIND GREATEST COMMON DIVISOR OF ARRAY            LeetCode #1979
 *  https://leetcode.com/problems/find-greatest-common-divisor-of-array/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java E01_GcdOfArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return gcd(min(nums), max(nums)).
 *      [2,5,6,9,10] -> 2      [7,5,6,8,3] -> 1      [3,3] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Euclid: gcd(a, b) = gcd(b, a mod b), gcd(a, 0) = a. Each two steps at least halve the larger number,
 *    so it's O(log min(a, b)).
 *
 *  APPROACH 1 · TRY DIVISORS FROM min DOWN               Time O(min)
 *  APPROACH 2 · EUCLID (best)                            Time O(log min)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Any common divisor of a and b also divides a mod b, so the gcd is preserved while the numbers shrink
 *     quickly."
 *
 *  EDGE CASES   min == max.
 * ============================================================================
 */

import java.util.*;

public class E01_GcdOfArray {

    static int tryDivisors(int a, int b) { for (int d = Math.min(a, b); d >= 1; d--) if (a % d == 0 && b % d == 0) return d; return 1; }
    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    static int findGCD(int[] nums) {
        int mn = Integer.MAX_VALUE, mx = Integer.MIN_VALUE;
        for (int x : nums) { mn = Math.min(mn, x); mx = Math.max(mx, x); }
        return gcd(mx, mn);
    }

    public static void main(String[] args) {
        check("example 1", 2, findGCD(new int[]{2, 5, 6, 9, 10}));
        check("example 2", 1, findGCD(new int[]{7, 5, 6, 8, 3}));
        check("example 3", 3, findGCD(new int[]{3, 3}));
        Random r = new Random(569);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 2 + r.nextInt(8), 1, 1000); int mn = Arrays.stream(a).min().getAsInt(), mx = Arrays.stream(a).max().getAsInt(); same("random", tryDivisors(mn, mx), findGCD(a)); }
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
