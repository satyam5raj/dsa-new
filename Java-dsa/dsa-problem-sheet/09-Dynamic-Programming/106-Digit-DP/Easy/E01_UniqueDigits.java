/*
 * ============================================================================
 *  EASY 01 : COUNT NUMBERS WITH UNIQUE DIGITS                 LeetCode #357
 *  https://leetcode.com/problems/count-numbers-with-unique-digits/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java E01_UniqueDigits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count x with 0 <= x < 10^n whose digits are all distinct. 0 <= n <= 8.
 *      n 2 -> 91 (all of 0..99 except 11,22,...,99)        n 0 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    No upper-bound digits to respect (the bound is 10^n), so no "tight" — count by LENGTH directly:
 *      length 1: 10 (0..9)
 *      length k >= 2: first digit 9 choices (1..9), then 9, 8, 7, ... choices -> 9 · 9 · 8 · ... (k−1 factors)
 *    Sum over k = 1..n. The general digit DP with a used-mask (M02) handles arbitrary bounds.
 *
 *  APPROACH 1 · CHECK EVERY NUMBER BELOW 10^n            Time O(10^n · n)
 *  APPROACH 2 · FALLING-FACTORIAL COUNT BY LENGTH (best) Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For each length, the leading digit has 9 options and each later digit has one fewer option than the
 *     previous. Add up the lengths from 1 to n."
 *
 *  EDGE CASES   n = 0 -> 1 (only 0); n > 10 would add nothing (only 10 digits exist).
 * ============================================================================
 */

import java.util.*;

public class E01_UniqueDigits {

    static int brute(int n) { int lim = (int) Math.pow(10, n), c = 0; for (int x = 0; x < lim; x++) { boolean[] seen = new boolean[10]; boolean ok = true; for (char ch : String.valueOf(x).toCharArray()) { if (seen[ch - '0']) { ok = false; break; } seen[ch - '0'] = true; } if (ok) c++; } return c; }

    static int countNumbersWithUniqueDigits(int n) {
        if (n == 0) return 1;
        int total = 10, ways = 9;
        for (int k = 2; k <= Math.min(n, 10); k++) { ways *= 11 - k; total += ways; }   // 9·9, 9·9·8, ...
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 91, countNumbersWithUniqueDigits(2));
        check("example 2", 1, countNumbersWithUniqueDigits(0));
        for (int n = 0; n <= 6; n++) same("n=" + n, brute(n), countNumbersWithUniqueDigits(n));
        check("n = 8", 2345851, countNumbersWithUniqueDigits(8));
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
