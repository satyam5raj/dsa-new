/*
 * ============================================================================
 *  HARD 01 : LONGEST COMMON SUBSEQUENCE                       LeetCode #1143
 *  https://leetcode.com/problems/longest-common-subsequence/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java H01_LongestCommonSubsequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest subsequence common to text1 and text2 (lengths <= 1000).
 *      "abcde","ace" -> 3      "abc","abc" -> 3      "abc","def" -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    lcs(i, j) = LCS of the prefixes a[0..i) and b[0..j):
 *      a[i−1] == b[j−1] -> 1 + lcs(i−1, j−1)            (use the matching last chars)
 *      else             -> max(lcs(i−1, j), lcs(i, j−1)) (drop one of the last chars)
 *      lcs(0, *) = lcs(*, 0) = 0
 *    The recursion branches twice on mismatch -> exponential, but only (n+1)(m+1) states.
 *    Table: dp[i][j] depends on up, left and diagonal -> fill rows top-down, columns left-right.
 *
 *          ""  a  c  e
 *      ""   0  0  0  0
 *      a    0  1  1  1
 *      b    0  1  1  1
 *      c    0  1  2  2
 *      d    0  1  2  2
 *      e    0  1  2  3   <- answer
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(2^(n+m))
 *  APPROACH 2 · MEMO ON (i, j)                           Time O(n·m)  Space O(n·m) + stack depth n+m
 *  APPROACH 3 · 2-D TABLE (best)                         Time O(n·m)  Space O(n·m)  (1 row: Pattern 92)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Compare the last characters. If they match, they can be the end of the LCS; otherwise one of them
 *     isn't used, so drop either and take the better. The state is a pair of prefix lengths, so a 2-D
 *     table filled row by row gives O(n·m)."
 *
 *  EDGE CASES   no common chars -> 0; identical strings -> length.
 * ============================================================================
 */

import java.util.*;

public class H01_LongestCommonSubsequence {

    static int plain(String a, String b, int i, int j) {
        if (i == 0 || j == 0) return 0;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return 1 + plain(a, b, i - 1, j - 1);
        return Math.max(plain(a, b, i - 1, j), plain(a, b, i, j - 1));
    }

    static int memo(String a, String b) { Integer[][] m = new Integer[a.length() + 1][b.length() + 1]; return go(a, b, a.length(), b.length(), m); }
    private static int go(String a, String b, int i, int j, Integer[][] m) {
        if (i == 0 || j == 0) return 0;
        if (m[i][j] != null) return m[i][j];
        if (a.charAt(i - 1) == b.charAt(j - 1)) return m[i][j] = 1 + go(a, b, i - 1, j - 1, m);
        return m[i][j] = Math.max(go(a, b, i - 1, j, m), go(a, b, i, j - 1, m));
    }

    static int longestCommonSubsequence(String text1, String text2) {
        int n = text1.length(), m = text2.length(); int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                dp[i][j] = text1.charAt(i - 1) == text2.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[n][m];
    }

    public static void main(String[] args) {
        check("example 1", 3, longestCommonSubsequence("abcde", "ace"));
        check("example 2", 3, longestCommonSubsequence("abc", "abc"));
        check("example 3", 0, longestCommonSubsequence("abc", "def"));
        Random r = new Random(430);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, 1 + r.nextInt(9), "abc"), b = randString(r, 1 + r.nextInt(9), "abc");
            int want = plain(a, b, a.length(), b.length());
            same("memo", want, memo(a, b)); same("table", want, longestCommonSubsequence(a, b));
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
