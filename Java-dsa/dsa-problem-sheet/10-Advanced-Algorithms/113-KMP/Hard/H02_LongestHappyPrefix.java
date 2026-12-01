/*
 * ============================================================================
 *  HARD 02 : LONGEST HAPPY PREFIX                             LeetCode #1392
 *  https://leetcode.com/problems/longest-happy-prefix/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java H02_LongestHappyPrefix.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest proper prefix of s that is also a suffix ("happy prefix"), or "". |s| <= 10^5.
 *      "level" -> "l"        "ababab" -> "abab"
 *
 *  HOW TO THINK ABOUT IT
 *    That's literally lps[n−1] — the prefix function at the last position. Building lps is the whole
 *    solution. (Rabin–Karp and the Z-function solve it too — see patterns 114 and 115.)
 *
 *  APPROACH 1 · COMPARE PREFIX/SUFFIX FOR EVERY LENGTH   Time O(n^2)
 *  APPROACH 2 · PREFIX FUNCTION lps[n−1] (best)          Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The prefix function computes, for every position, the longest border of that prefix; at the last
 *     position it's the longest border of the whole string — exactly the happy prefix."
 *
 *  EDGE CASES   no border -> ""; all same characters -> n − 1 of them.
 * ============================================================================
 */

import java.util.*;

public class H02_LongestHappyPrefix {

    static String brute(String s) { for (int L = s.length() - 1; L > 0; L--) if (s.startsWith(s.substring(s.length() - L))) return s.substring(0, L); return ""; }

    static String longestPrefix(String s) {
        int n = s.length(); int[] lps = new int[n];
        for (int i = 1, len = 0; i < n; ) { if (s.charAt(i) == s.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        return s.substring(0, lps[n - 1]);
    }

    public static void main(String[] args) {
        check("example 1", "l", longestPrefix("level"));
        check("example 2", "abab", longestPrefix("ababab"));
        Random r = new Random(595);
        for (int t = 0; t < 500; t++) { String s = randString(r, 1 + r.nextInt(16), "ab"); same("random", brute(s), longestPrefix(s)); }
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
