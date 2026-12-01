/*
 * ============================================================================
 *  MEDIUM 05 : LONGEST PALINDROMIC SUBSEQUENCE  (revisited as LCS)   LeetCode #516
 *  https://leetcode.com/problems/longest-palindromic-subsequence/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java M05_LongestPalindromicSubsequence.java
 *  Full write-up (recursion, interval table, one row): 09-Dynamic-Programming/92-Space-Optimisation/Hard/H02_LongestPalindromicSubsequence.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    LPS(s) = LCS(s, reverse(s)). A palindromic subsequence reads the same backwards, so it's common to s
 *    and its reverse; conversely the LCS of s and rev(s) can always be chosen to be a palindrome.
 *    Same O(n^2) as the interval DP — use whichever you can derive faster under pressure.
 *      "bbbab" -> 4      "cbbd" -> 2
 *
 *  APPROACH 1 · INTERVAL DP L(i, j)                      Time O(n^2)
 *  APPROACH 2 · LCS(s, reverse s)                        Time O(n^2)  Space O(n) with one row
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A palindrome is something that appears in both s and reversed s in order, so the longest one is the
 *     LCS of those two strings."
 * ============================================================================
 */

import java.util.*;

public class M05_LongestPalindromicSubsequence {

    static int interval(String s) {
        int n = s.length(); int[][] L = new int[n][n];
        for (int i = n - 1; i >= 0; i--) { L[i][i] = 1; for (int j = i + 1; j < n; j++) L[i][j] = s.charAt(i) == s.charAt(j) ? L[i + 1][j - 1] + 2 : Math.max(L[i + 1][j], L[i][j - 1]); }
        return L[0][n - 1];
    }

    static int longestPalindromeSubseq(String s) {
        String t = new StringBuilder(s).reverse().toString(); int m = t.length(); int[] dp = new int[m + 1];
        for (int i = 1; i <= s.length(); i++) { int diag = 0; for (int j = 1; j <= m; j++) { int up = dp[j]; dp[j] = s.charAt(i - 1) == t.charAt(j - 1) ? diag + 1 : Math.max(up, dp[j - 1]); diag = up; } }
        return dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 4, longestPalindromeSubseq("bbbab"));
        check("example 2", 2, longestPalindromeSubseq("cbbd"));
        Random r = new Random(483);
        for (int t = 0; t < 400; t++) { String s = randString(r, 1 + r.nextInt(14), "abc"); same("random", interval(s), longestPalindromeSubseq(s)); }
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
