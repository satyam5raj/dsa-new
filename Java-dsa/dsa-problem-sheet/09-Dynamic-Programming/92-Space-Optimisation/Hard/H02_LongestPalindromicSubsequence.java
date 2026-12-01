/*
 * ============================================================================
 *  HARD 02 : LONGEST PALINDROMIC SUBSEQUENCE                  LeetCode #516
 *  https://leetcode.com/problems/longest-palindromic-subsequence/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java H02_LongestPalindromicSubsequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest palindromic SUBSEQUENCE of s (|s| <= 1000).
 *      "bbbab" -> 4 ("bbbb")        "cbbd" -> 2 ("bb")
 *
 *  HOW TO THINK ABOUT IT
 *    Interval DP: L(i, j) = LPS of s[i..j]
 *      s[i] == s[j] -> L(i+1, j−1) + 2         (both ends wrap the inner palindrome)
 *      else         -> max(L(i+1, j), L(i, j−1))
 *      L(i, i) = 1, L(i, i−1) = 0
 *    Dependencies point to row i+1 (below) and column j−1 (left) -> iterate i from n−1 DOWN, j from i UP.
 *    One row: dp[j] before overwrite = L(i+1, j); dp[j−1] after overwrite = L(i, j−1); the diagonal
 *    L(i+1, j−1) is the old dp[j−1] -> save it.
 *    (Equivalent: LCS(s, reverse(s)).)
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(2^n)
 *  APPROACH 2 · n x n INTERVAL TABLE                     Time O(n^2)  Space O(n^2)
 *  APPROACH 3 · ONE ROW + DIAGONAL (best)                Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Matching ends extend the inner answer by 2; otherwise drop one end. Row i only needs row i+1, so
 *     I sweep i downwards over a single array, carrying the diagonal value."
 *
 *  EDGE CASES   single char -> 1; all distinct -> 1; all same -> n.
 * ============================================================================
 */

import java.util.*;

public class H02_LongestPalindromicSubsequence {

    static int plain(String s, int i, int j) {
        if (i > j) return 0;
        if (i == j) return 1;
        if (s.charAt(i) == s.charAt(j)) return 2 + plain(s, i + 1, j - 1);
        return Math.max(plain(s, i + 1, j), plain(s, i, j - 1));
    }

    static int table(String s) {
        int n = s.length(); int[][] L = new int[n][n];
        for (int i = n - 1; i >= 0; i--) {
            L[i][i] = 1;
            for (int j = i + 1; j < n; j++) L[i][j] = s.charAt(i) == s.charAt(j) ? L[i + 1][j - 1] + 2 : Math.max(L[i + 1][j], L[i][j - 1]);
        }
        return L[0][n - 1];
    }

    static int longestPalindromeSubseq(String s) {
        int n = s.length(); int[] dp = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            dp[i] = 1;
            int diag = 0;                                        // L(i+1, i) = 0
            for (int j = i + 1; j < n; j++) {
                int down = dp[j];                                // L(i+1, j)
                dp[j] = s.charAt(i) == s.charAt(j) ? diag + 2 : Math.max(down, dp[j - 1]);
                diag = down;                                     // becomes L(i+1, j) = next diagonal
            }
        }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 4, longestPalindromeSubseq("bbbab"));
        check("example 2", 2, longestPalindromeSubseq("cbbd"));
        Random r = new Random(435);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(13), "abc");
            int want = plain(s, 0, s.length() - 1);
            same("table", want, table(s)); same("one row", want, longestPalindromeSubseq(s));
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
