/*
 * ============================================================================
 *  HARD 01 : LONGEST DUPLICATE SUBSTRING                      LeetCode #1044
 *  https://leetcode.com/problems/longest-duplicate-substring/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java H01_LongestDuplicateSubstring.java
 * ============================================================================
 *
 *  PROBLEM
 *    Any longest substring occurring at least twice (occurrences may overlap), or "". |s| <= 3·10^4.
 *      "banana" -> "ana"        "abcd" -> ""
 *
 *  HOW TO THINK ABOUT IT
 *    If a duplicate of length L exists, one of length L − 1 exists (drop a char) -> BINARY SEARCH on L.
 *    Test a length: slide a rolling hash over all windows of length L; a repeated hash (double modulus)
 *    means a duplicate. Total O(n log n). (Suffix array + LCP is the deterministic alternative.)
 *
 *  APPROACH 1 · FOR EACH LENGTH, SET OF ACTUAL SUBSTRINGS      Time O(n^3) worst
 *  APPROACH 2 · BINARY SEARCH + SET OF SUBSTRINGS              Time O(n^2 log n)
 *  APPROACH 3 · BINARY SEARCH + ROLLING HASH (best)            Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Duplicate existence is monotone in the length, so I binary-search it. For a fixed length, hashing every
 *     window in O(1) each finds a repeat in linear time. Two moduli keep false positives negligible."
 *
 *  EDGE CASES   all distinct chars -> ""; all equal chars -> n − 1 long.
 * ============================================================================
 */

import java.util.*;

public class H01_LongestDuplicateSubstring {

    static int bruteLen(String s) { for (int L = s.length() - 1; L > 0; L--) { Set<String> seen = new HashSet<>(); for (int i = 0; i + L <= s.length(); i++) if (!seen.add(s.substring(i, i + L))) return L; } return 0; }

    static final long M1 = 1_000_000_007L, M2 = 998_244_353L, B = 131;

    static String longestDupSubstring(String s) {
        int lo = 0, hi = s.length() - 1, bestStart = 0;
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2, at = dupStart(s, mid);
            if (at >= 0) { lo = mid; bestStart = at; } else hi = mid - 1;
        }
        return s.substring(bestStart, bestStart + lo);
    }
    private static int dupStart(String s, int L) {
        if (L == 0) return 0;
        long h1 = 0, h2 = 0, p1 = 1, p2 = 1;
        for (int i = 0; i < L; i++) { p1 = p1 * B % M1; p2 = p2 * B % M2; }
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < s.length(); i++) {
            h1 = (h1 * B + s.charAt(i)) % M1; h2 = (h2 * B + s.charAt(i)) % M2;
            if (i >= L) { h1 = ((h1 - s.charAt(i - L) * p1) % M1 + M1) % M1; h2 = ((h2 - s.charAt(i - L) * p2) % M2 + M2) % M2; }
            if (i >= L - 1 && !seen.add(h1 * M2 + h2)) return i - L + 1;
        }
        return -1;
    }

    static int count(String s, String t) { int c = 0; for (int i = s.indexOf(t); i >= 0; i = s.indexOf(t, i + 1)) c++; return c; }

    public static void main(String[] args) {
        check("example 1", "ana", longestDupSubstring("banana"));
        check("example 2", "", longestDupSubstring("abcd"));
        Random r = new Random(600);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(25), "abc"); String got = longestDupSubstring(s);
            same("length", bruteLen(s), got.length());
            if (!got.isEmpty()) same("really duplicated", true, count(s, got) >= 2);
        }
        check("3·10^4 chars (fast)", true, longestDupSubstring(randString(new Random(5), 30000, "ab")).length() > 0);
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
