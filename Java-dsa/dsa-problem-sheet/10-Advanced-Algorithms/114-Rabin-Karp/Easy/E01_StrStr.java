/*
 * ============================================================================
 *  EASY 01 : FIND THE INDEX OF THE FIRST OCCURRENCE  (revisited with a rolling hash)   LeetCode #28
 *  https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java E01_StrStr.java
 *  Full write-up (brute, KMP): 10-Advanced-Algorithms/113-KMP/Easy/E01_StrStr.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Rabin–Karp: hash the needle, slide a window hash across the haystack, and only compare characters when
 *    the hashes match. Expected O(n + m); the verification makes it always correct even if a collision occurs.
 *      "sadbutsad","sad" -> 0      "leetcode","leeto" -> -1
 *
 *  APPROACH 1 · COMPARE EVERY WINDOW                     Time O(n · m)
 *  APPROACH 2 · ROLLING HASH + VERIFY ON MATCH           Time O(n + m) expected
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A window's hash updates in O(1) when it slides: remove the leading char's contribution, multiply by the
 *     base, add the new char. I only do a character comparison when hashes agree."
 * ============================================================================
 */

import java.util.*;

public class E01_StrStr {

    static final long M = 1_000_000_007L, B = 131;

    static int brute(String h, String nd) { return h.indexOf(nd); }

    static int strStr(String haystack, String needle) {
        int n = haystack.length(), m = needle.length();
        if (m > n) return -1;
        long hn = 0, hw = 0, top = 1;
        for (int i = 0; i < m; i++) { hn = (hn * B + needle.charAt(i)) % M; hw = (hw * B + haystack.charAt(i)) % M; if (i > 0) top = top * B % M; }
        for (int i = 0; ; i++) {
            if (hn == hw && haystack.regionMatches(i, needle, 0, m)) return i;
            if (i + m == n) return -1;
            hw = ((hw - haystack.charAt(i) * top % M + M) * B + haystack.charAt(i + m)) % M;   // slide
        }
    }

    public static void main(String[] args) {
        check("example 1", 0, strStr("sadbutsad", "sad"));
        check("example 2", -1, strStr("leetcode", "leeto"));
        Random r = new Random(597);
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
