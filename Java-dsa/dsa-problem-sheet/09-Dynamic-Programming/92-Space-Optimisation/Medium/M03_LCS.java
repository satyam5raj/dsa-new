/*
 * ============================================================================
 *  MEDIUM 03 : LONGEST COMMON SUBSEQUENCE  (revisited as space optimisation)   LeetCode #1143
 *  https://leetcode.com/problems/longest-common-subsequence/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java M03_LCS.java
 *  Full write-up (recursion, memo, table): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Hard/H01_LongestCommonSubsequence.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    dp[i][j] reads up (dp[i−1][j]), left (dp[i][j−1]) and DIAGONAL (dp[i−1][j−1]).
 *      Two rows: prev and cur, swap after each i.                         Space O(2m)
 *      One row: dp[j] before overwrite = up; dp[j−1] (already new) = left; the diagonal is the OLD dp[j−1],
 *      which we just overwrote — so save it in a variable before each write.   Space O(m)
 *    Also: make the shorter string the column dimension.
 *      "abcde","ace" -> 3
 *
 *  APPROACH 1 · FULL TABLE                               Space O(n·m)
 *  APPROACH 2 · TWO ROWS                                 Space O(m)
 *  APPROACH 3 · ONE ROW + SAVED DIAGONAL                 Space O(min(n, m))
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Only the previous row matters. In a single array the diagonal gets overwritten one step before I
 *     need it, so I carry it in a temp variable: read old dp[j] into temp, write dp[j], pass temp on as the
 *     next diagonal."
 * ============================================================================
 */

import java.util.*;

public class M03_LCS {

    static int table(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) for (int j = 1; j <= b.length(); j++) dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[a.length()][b.length()];
    }

    static int twoRows(String a, String b) {
        int m = b.length(); int[] prev = new int[m + 1], cur = new int[m + 1];
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= m; j++) cur[j] = a.charAt(i - 1) == b.charAt(j - 1) ? prev[j - 1] + 1 : Math.max(prev[j], cur[j - 1]);
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[m];
    }

    static int longestCommonSubsequence(String text1, String text2) {
        if (text2.length() > text1.length()) { String t = text1; text1 = text2; text2 = t; }   // columns = shorter
        int m = text2.length(); int[] dp = new int[m + 1];
        for (int i = 1; i <= text1.length(); i++) {
            int diag = 0;                                       // old dp[j−1] (= dp[i−1][j−1])
            for (int j = 1; j <= m; j++) {
                int up = dp[j];
                dp[j] = text1.charAt(i - 1) == text2.charAt(j - 1) ? diag + 1 : Math.max(up, dp[j - 1]);
                diag = up;
            }
        }
        return dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 3, longestCommonSubsequence("abcde", "ace"));
        check("example 2", 3, longestCommonSubsequence("abc", "abc"));
        check("example 3", 0, longestCommonSubsequence("abc", "def"));
        Random r = new Random(433);
        for (int t = 0; t < 400; t++) {
            String a = randString(r, 1 + r.nextInt(15), "abcd"), b = randString(r, 1 + r.nextInt(15), "abcd");
            int want = table(a, b);
            same("two rows", want, twoRows(a, b)); same("one row", want, longestCommonSubsequence(a, b));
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
