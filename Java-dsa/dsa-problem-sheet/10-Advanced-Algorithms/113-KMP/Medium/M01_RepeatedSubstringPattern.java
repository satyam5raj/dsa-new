/*
 * ============================================================================
 *  MEDIUM 01 : REPEATED SUBSTRING PATTERN                     LeetCode #459
 *  https://leetcode.com/problems/repeated-substring-pattern/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java M01_RepeatedSubstringPattern.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can s be built by repeating one of its substrings (at least twice)? |s| <= 10^4.
 *      "abab" -> true      "aba" -> false      "abcabcabcabc" -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Divisor check: for each block length d | n (d < n), test s == s[0..d) repeated.
 *    Doubling trick: s is periodic iff s occurs in (s + s) with the first and last chars removed.
 *    KMP: the smallest period is p = n − lps[n−1]; s is a proper repetition iff lps[n−1] > 0 and n % p == 0.
 *
 *  APPROACH 1 · TRY EVERY DIVISOR LENGTH                 Time O(n · d(n))
 *  APPROACH 2 · (s+s) WITHOUT ENDS CONTAINS s            Time O(n) with KMP search
 *  APPROACH 3 · lps PERIOD (best)                        Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The longest border tells me the shortest period: n − lps[n−1]. If that period divides n and isn't n
 *     itself, the string is that block repeated."
 *
 *  EDGE CASES   single char -> false; all same chars -> true (n >= 2).
 * ============================================================================
 */

import java.util.*;

public class M01_RepeatedSubstringPattern {

    static boolean divisors(String s) { int n = s.length(); for (int d = 1; d < n; d++) if (n % d == 0 && s.substring(0, d).repeat(n / d).equals(s)) return true; return false; }

    static boolean doubling(String s) { String t = s + s; return t.substring(1, t.length() - 1).contains(s); }

    static boolean repeatedSubstringPattern(String s) {
        int n = s.length(); int[] lps = new int[n];
        for (int i = 1, len = 0; i < n; ) { if (s.charAt(i) == s.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        int border = lps[n - 1], period = n - border;
        return border > 0 && n % period == 0;
    }

    public static void main(String[] args) {
        check("example 1", true, repeatedSubstringPattern("abab"));
        check("example 2", false, repeatedSubstringPattern("aba"));
        check("example 3", true, repeatedSubstringPattern("abcabcabcabc"));
        Random r = new Random(591);
        for (int t = 0; t < 500; t++) {
            String s = r.nextBoolean() ? randString(r, 1 + r.nextInt(4), "ab").repeat(1 + r.nextInt(4)) : randString(r, 1 + r.nextInt(10), "ab");
            boolean want = divisors(s);
            same("doubling", want, doubling(s)); same("lps", want, repeatedSubstringPattern(s));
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
