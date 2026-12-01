/*
 * ============================================================================
 *  EASY 03 : GREATEST COMMON DIVISOR OF STRINGS               LeetCode #1071
 *  https://leetcode.com/problems/greatest-common-divisor-of-strings/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java E03_GcdOfStrings.java
 * ============================================================================
 *
 *  PROBLEM
 *    t divides s if s = t + t + ... + t. Return the largest string dividing both str1 and str2.
 *      "ABCABC","ABC" -> "ABC"      "ABABAB","ABAB" -> "AB"      "LEET","CODE" -> ""
 *
 *  HOW TO THINK ABOUT IT
 *    If a common divisor exists, both strings are repetitions of the same block, so s1 + s2 == s2 + s1.
 *    Conversely if s1 + s2 == s2 + s1 they share a period of length gcd(|s1|, |s2|) — and that prefix is
 *    the GREATEST divisor.
 *
 *  APPROACH 1 · TRY EVERY PREFIX LENGTH dividing both, LONGEST FIRST   Time O(min · (n + m))
 *  APPROACH 2 · CONCAT CHECK + gcd OF LENGTHS (best)                   Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two strings built from the same block commute under concatenation. If they do, the block of length
 *     gcd(len1, len2) works and is the biggest possible."
 *
 *  EDGE CASES   one string a repetition of the other; no common divisor -> "".
 * ============================================================================
 */

import java.util.*;

public class E03_GcdOfStrings {

    static boolean divides(String t, String s) { if (s.length() % t.length() != 0) return false; return t.repeat(s.length() / t.length()).equals(s); }
    static String brute(String a, String b) { for (int L = Math.min(a.length(), b.length()); L >= 1; L--) { String t = a.substring(0, L); if (divides(t, a) && divides(t, b)) return t; } return ""; }

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static String gcdOfStrings(String str1, String str2) {
        if (!(str1 + str2).equals(str2 + str1)) return "";
        return str1.substring(0, gcd(str1.length(), str2.length()));
    }

    public static void main(String[] args) {
        check("example 1", "ABC", gcdOfStrings("ABCABC", "ABC"));
        check("example 2", "AB", gcdOfStrings("ABABAB", "ABAB"));
        check("example 3", "", gcdOfStrings("LEET", "CODE"));
        Random r = new Random(570);
        for (int t = 0; t < 400; t++) {
            String block = randString(r, 1 + r.nextInt(3), "AB");
            String a = r.nextBoolean() ? block.repeat(1 + r.nextInt(4)) : randString(r, 1 + r.nextInt(8), "AB");
            String b = r.nextBoolean() ? block.repeat(1 + r.nextInt(4)) : randString(r, 1 + r.nextInt(8), "AB");
            same("random", brute(a, b), gcdOfStrings(a, b));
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
