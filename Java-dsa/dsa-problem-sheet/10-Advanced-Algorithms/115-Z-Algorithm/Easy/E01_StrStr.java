/*
 * ============================================================================
 *  EASY 01 : FIND THE INDEX OF THE FIRST OCCURRENCE  (revisited with the Z-function)   LeetCode #28
 *  https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/
 *  Stage 10 · Pattern 115 · Z Algorithm
 *  Run:  java E01_StrStr.java
 *  Full write-ups: 10-Advanced-Algorithms/113-KMP/Easy/E01_StrStr.java (brute, KMP)
 *                  10-Advanced-Algorithms/114-Rabin-Karp/Easy/E01_StrStr.java (rolling hash)
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Build t = needle + '$' + haystack ('$' appears in neither). z[i] >= |needle| at a position inside the
 *    haystack part means the needle starts there; the separator stops z from running past the needle.
 *      "sadbutsad","sad" -> 0      "leetcode","leeto" -> -1
 *
 *  APPROACH 1 · COMPARE EVERY WINDOW                     Time O(n · m)
 *  APPROACH 2 · Z OF needle$haystack                     Time O(n + m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "z at a haystack position says how much of the needle matches starting there; I return the first
 *     position where it's the whole needle."
 * ============================================================================
 */

import java.util.*;

public class E01_StrStr {

    static int[] z(String s) {
        int n = s.length(); int[] z = new int[n]; if (n > 0) z[0] = n;
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }

    static int strStr(String haystack, String needle) {
        int m = needle.length(); int[] z = z(needle + "$" + haystack);
        for (int i = m + 1; i < z.length; i++) if (z[i] >= m) return i - m - 1;
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 0, strStr("sadbutsad", "sad"));
        check("example 2", -1, strStr("leetcode", "leeto"));
        check("z of aabxaab", "[7, 1, 0, 0, 3, 1, 0]", Arrays.toString(z("aabxaab")));
        Random r = new Random(603);
        for (int t = 0; t < 500; t++) { String h = randString(r, 1 + r.nextInt(20), "ab"), nd = randString(r, 1 + r.nextInt(4), "ab"); same("random", h.indexOf(nd), strStr(h, nd)); }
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
