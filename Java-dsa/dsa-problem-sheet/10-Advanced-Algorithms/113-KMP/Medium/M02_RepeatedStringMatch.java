/*
 * ============================================================================
 *  MEDIUM 02 : REPEATED STRING MATCH                          LeetCode #686
 *  https://leetcode.com/problems/repeated-string-match/
 *  Stage 10 · Pattern 113 · KMP
 *  Run:  java M02_RepeatedStringMatch.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum number of times to repeat a so that b is a substring of the repetition, or -1. |a|, |b| <= 10^4.
 *      a "abcd", b "cdabcdab" -> 3 ("abcdabcdabcd")        a "a", b "aa" -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    b needs at least q = ceil(|b| / |a|) copies to fit. If it occurs anywhere, it starts within the first
 *    copy of a, so q + 1 copies always suffice to cover any starting offset. Check q, then q + 1 — with KMP
 *    so each check is linear.
 *
 *  APPROACH 1 · KEEP APPENDING a AND CALL indexOf        Time O((|b|/|a|) · (n·m)) worst with naive search
 *  APPROACH 2 · CHECK q AND q + 1 COPIES WITH KMP (best) Time O(|a| + |b|)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A match must start inside the first copy of a, so if b fits anywhere it fits in q or q + 1 copies. I
 *     test those two with a linear-time matcher."
 *
 *  EDGE CASES   b contains a character not in a -> -1 quickly; b shorter than a.
 * ============================================================================
 */

import java.util.*;

public class M02_RepeatedStringMatch {

    static int naive(String a, String b) { StringBuilder sb = new StringBuilder(); for (int k = 1; k <= b.length() / a.length() + 2; k++) { sb.append(a); if (sb.indexOf(b) >= 0) return k; } return -1; }

    static boolean kmpContains(String t, String p) {
        int m = p.length(); int[] lps = new int[m];
        for (int i = 1, len = 0; i < m; ) { if (p.charAt(i) == p.charAt(len)) lps[i++] = ++len; else if (len > 0) len = lps[len - 1]; else lps[i++] = 0; }
        for (int i = 0, j = 0; i < t.length(); ) {
            if (t.charAt(i) == p.charAt(j)) { i++; j++; if (j == m) return true; }
            else if (j > 0) j = lps[j - 1]; else i++;
        }
        return false;
    }

    static int repeatedStringMatch(String a, String b) {
        int q = (b.length() + a.length() - 1) / a.length();
        String s = a.repeat(q);
        if (kmpContains(s, b)) return q;
        if (kmpContains(s + a, b)) return q + 1;
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 3, repeatedStringMatch("abcd", "cdabcdab"));
        check("example 2", 2, repeatedStringMatch("a", "aa"));
        Random r = new Random(592);
        for (int t = 0; t < 500; t++) {
            String a = randString(r, 1 + r.nextInt(4), "ab");
            String b = r.nextBoolean() ? a.repeat(3).substring(r.nextInt(a.length()), a.length() + r.nextInt(2 * a.length())) : randString(r, 1 + r.nextInt(8), "ab");
            if (b.isEmpty()) continue;
            same("random", naive(a, b), repeatedStringMatch(a, b));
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
