/*
 * ============================================================================
 *  EASY 01 : APPEND CHARACTERS TO STRING TO MAKE SUBSEQUENCE  LeetCode #2486
 *  https://leetcode.com/problems/append-characters-to-string-to-make-subsequence/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java E01_AppendCharacters.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum number of characters to APPEND to the end of s so that t becomes a subsequence of s.
 *    Lengths <= 10^5.
 *      s "coaching", t "coding" -> 4 (append "ding")      "abcde","a" -> 0      "z","abcde" -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Only appending is allowed, so some PREFIX of t must already be a subsequence of s, and the rest gets
 *    appended. Maximise that prefix — greedily matching t's characters as early as possible in s is
 *    optimal (classic subsequence two pointers). Answer = |t| − matched.
 *    The "edit distance" family's simplest member: a 2-D table also works but is overkill.
 *
 *  APPROACH 1 · TABLE: longest prefix of t that is a subsequence of s   Time O(|s|·|t|)
 *  APPROACH 2 · GREEDY TWO POINTERS (best)                              Time O(|s| + |t|)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whatever part of t I don't find in s in order must be appended at the end, and it must be a
 *     suffix of t. So I match as much of t's prefix as possible with two pointers; matching each char at
 *     its earliest occurrence never hurts."
 *
 *  EDGE CASES   t already a subsequence -> 0; no first char in s -> |t|.
 * ============================================================================
 */

import java.util.*;

public class E01_AppendCharacters {

    static int table(String s, String t) {
        int n = s.length(), m = t.length(); boolean[][] ok = new boolean[n + 1][m + 1];   // ok[i][j]: t[0..j) subseq of s[0..i)
        for (int i = 0; i <= n; i++) ok[i][0] = true;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) ok[i][j] = ok[i - 1][j] || (s.charAt(i - 1) == t.charAt(j - 1) && ok[i - 1][j - 1]);
        int best = 0; for (int j = 0; j <= m; j++) if (ok[n][j]) best = j;
        return m - best;
    }

    static int appendCharacters(String s, String t) {
        int j = 0;
        for (int i = 0; i < s.length() && j < t.length(); i++) if (s.charAt(i) == t.charAt(j)) j++;
        return t.length() - j;
    }

    public static void main(String[] args) {
        check("example 1", 4, appendCharacters("coaching", "coding"));
        check("example 2", 0, appendCharacters("abcde", "a"));
        check("example 3", 5, appendCharacters("z", "abcde"));
        Random r = new Random(486);
        for (int t = 0; t < 400; t++) { String s = randString(r, 1 + r.nextInt(10), "abc"), tt = randString(r, 1 + r.nextInt(8), "abc"); same("random", table(s, tt), appendCharacters(s, tt)); }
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
