/*
 * ============================================================================
 *  EASY 02 : STRING MATCHING                                  CSES 1753
 *  https://cses.fi/problemset/task/1753
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java E02_StringMatching.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Count the occurrences (possibly overlapping) of pattern in text. Lengths <= 10^6.
 *      text "saippuakauppias", pattern "pp" -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    KMP search, but on a full match don't stop: count it and continue with j = lps[m−1] so overlapping
 *    matches are found ("aaaa" contains "aa" three times).
 *
 *  APPROACH 1 · COMPARE AT EVERY ALIGNMENT               Time O(n · m)  (10^12 worst — too slow)
 *  APPROACH 2 · KMP COUNT (best)                         Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Standard KMP; after a full match I fall back to the longest border of the pattern, which keeps any
 *     overlapping match alive."
 *
 *  EDGE CASES   overlapping matches; pattern longer than text -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_StringMatching {

    static int brute(String t, String p) { int c = 0; for (int i = 0; i + p.length() <= t.length(); i++) if (t.startsWith(p, i)) c++; return c; }

    static int count(String text, String pat) {
        int m = pat.length(); int[] lps = new int[m];
        for (int i = 1, len = 0; i < m; ) { if (pat.charAt(i) == pat.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        int c = 0;
        for (int i = 0, j = 0; i < text.length(); ) {
            if (text.charAt(i) == pat.charAt(j)) { i++; j++; if (j == m) { c++; j = lps[j - 1]; } }
            else if (j > 0) j = lps[j - 1];
            else i++;
        }
        return c;
    }

    public static void main(String[] args) {
        check("CSES sample", 2, count("saippuakauppias", "pp"));
        check("overlaps", 3, count("aaaa", "aa"));
        Random r = new Random(590);
        for (int t = 0; t < 500; t++) { String tx = randString(r, 1 + r.nextInt(25), "ab"), p = randString(r, 1 + r.nextInt(4), "ab"); same("random", brute(tx, p), count(tx, p)); }
        check("10^6 a's, pattern a^1000 (fast)", 999001, count("a".repeat(1_000_000), "a".repeat(1000)));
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
