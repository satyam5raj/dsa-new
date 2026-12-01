/*
 * ============================================================================
 *  EASY 01 : FIND THE INDEX OF THE FIRST OCCURRENCE IN A STRING   LeetCode #28
 *  https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java E01_StrStr.java
 * ============================================================================
 *
 *  PROBLEM
 *    Index of the first occurrence of needle in haystack, or -1. Lengths <= 10^4.
 *      "sadbutsad","sad" -> 0        "leetcode","leeto" -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Brute force re-compares characters after every shift. KMP precomputes lps for the needle; on a
 *    mismatch after matching j chars, continue from j = lps[j−1] without moving the haystack pointer.
 *        needle "aab": lps [0,1,0];   haystack "aaab": match a,a, mismatch at 'a' vs 'b' -> j = lps[1] = 1, …
 *
 *  APPROACH 1 · TRY EVERY ALIGNMENT                      Time O(n · m) worst
 *  APPROACH 2 · KMP (best)                               Time O(n + m)  Space O(m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Brute force can re-read the same text characters m times. KMP's failure table tells me how much of the
 *     needle is still matched after a mismatch, so each text character is examined O(1) times amortised."
 *
 *  EDGE CASES   needle longer than haystack -> -1; equal strings -> 0.
 * ============================================================================
 */

import java.util.*;

public class E01_StrStr {

    static int brute(String h, String nd) { for (int i = 0; i + nd.length() <= h.length(); i++) { int j = 0; while (j < nd.length() && h.charAt(i + j) == nd.charAt(j)) j++; if (j == nd.length()) return i; } return -1; }

    static int[] lps(String p) {
        int[] lps = new int[p.length()];
        for (int i = 1, len = 0; i < p.length(); ) {
            if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];
            else lps[i++] = 0;
        }
        return lps;
    }

    static int strStr(String haystack, String needle) {
        int[] lps = lps(needle);
        for (int i = 0, j = 0; i < haystack.length(); ) {
            if (haystack.charAt(i) == needle.charAt(j)) { i++; j++; if (j == needle.length()) return i - j; }
            else if (j > 0) j = lps[j - 1];
            else i++;
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 0, strStr("sadbutsad", "sad"));
        check("example 2", -1, strStr("leetcode", "leeto"));
        check("lps of ababaca", "[0, 0, 1, 2, 3, 0, 1]", Arrays.toString(lps("ababaca")));
        Random r = new Random(589);
        for (int t = 0; t < 500; t++) { String h = randString(r, 1 + r.nextInt(20), "ab"), nd = randString(r, 1 + r.nextInt(4), "ab"); same("random", brute(h, nd), strStr(h, nd)); }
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
