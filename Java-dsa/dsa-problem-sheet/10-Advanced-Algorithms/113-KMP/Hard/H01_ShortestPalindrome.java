/*
 * ============================================================================
 *  HARD 01 : SHORTEST PALINDROME                              LeetCode #214
 *  https://leetcode.com/problems/shortest-palindrome/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java H01_ShortestPalindrome.java
 * ============================================================================
 *
 *  PROBLEM
 *    Add characters only in FRONT of s to make the shortest palindrome. |s| <= 5·10^4.
 *      "aacecaaa" -> "aaacecaaa"        "abcd" -> "dcbabcd"
 *
 *  HOW TO THINK ABOUT IT
 *    Find the LONGEST PALINDROMIC PREFIX s[0..k). Then prepend reverse(s[k..]). A prefix is a palindrome iff
 *    it equals a suffix of reverse(s). So: k = lps of the string  s + '#' + reverse(s)  at its last index
 *    (the '#' stops the border from running past s).
 *
 *  APPROACH 1 · CHECK EVERY PREFIX FROM LONGEST          Time O(n^2)
 *  APPROACH 2 · lps OF s # reverse(s) (best)             Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I need the longest prefix that's a palindrome; the rest gets mirrored in front. A palindromic prefix of
 *     s is the same as a prefix of s matching a suffix of reversed s — that's a border of s#rev(s), which KMP
 *     gives in linear time."
 *
 *  EDGE CASES   already a palindrome -> s; empty string.
 * ============================================================================
 */

import java.util.*;

public class H01_ShortestPalindrome {

    static boolean isPal(String s, int l, int r) { while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false; return true; }
    static String brute(String s) { int k = s.length(); while (k > 0 && !isPal(s, 0, k - 1)) k--; return new StringBuilder(s.substring(k)).reverse() + s; }

    static String shortestPalindrome(String s) {
        String rev = new StringBuilder(s).reverse().toString(), t = s + "#" + rev;
        int[] lps = new int[t.length()];
        for (int i = 1, len = 0; i < t.length(); ) { if (t.charAt(i) == t.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        int k = t.isEmpty() ? 0 : lps[t.length() - 1];
        return rev.substring(0, s.length() - k) + s;
    }

    public static void main(String[] args) {
        check("example 1", "aaacecaaa", shortestPalindrome("aacecaaa"));
        check("example 2", "dcbabcd", shortestPalindrome("abcd"));
        check("empty", "", shortestPalindrome(""));
        Random r = new Random(594);
        for (int t = 0; t < 500; t++) { String s = randString(r, r.nextInt(14), "ab"); same("random", brute(s), shortestPalindrome(s)); }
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
