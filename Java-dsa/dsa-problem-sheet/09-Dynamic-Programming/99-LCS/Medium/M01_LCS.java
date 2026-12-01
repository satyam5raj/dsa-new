/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST COMMON SUBSEQUENCE  (revisited: rebuild the string)   LeetCode #1143
 *  https://leetcode.com/problems/longest-common-subsequence/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java M01_LCS.java
 *  Full write-ups: 09-Dynamic-Programming/91-Memoization-to-Tabulation/Hard/H01_LongestCommonSubsequence.java (recursion → memo → table)
 *                  09-Dynamic-Programming/92-Space-Optimisation/Medium/M03_LCS.java (one row)
 *  ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The base of the whole family. The follow-up "print the LCS" needs the FULL table: start at (n, m);
 *    if a[i−1] == b[j−1] emit it and go diagonal; else move to the larger of up/left. Reverse at the end.
 *      "abcde","ace" -> 3, "ace"
 *
 *  APPROACH 1 · RECURSION                                Time O(2^(n+m))
 *  APPROACH 2 · TABLE + WALK BACK                        Time O(n·m)  Space O(n·m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Every cell remembers which choice produced it; following the choices from the bottom-right corner
 *     reproduces one optimal subsequence in reverse."
 * ============================================================================
 */

import java.util.*;

public class M01_LCS {

    static int plain(String a, String b, int i, int j) { if (i == 0 || j == 0) return 0; if (a.charAt(i - 1) == b.charAt(j - 1)) return 1 + plain(a, b, i - 1, j - 1); return Math.max(plain(a, b, i - 1, j), plain(a, b, i, j - 1)); }

    static String lcsString(String a, String b) {
        int n = a.length(), m = b.length(); int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        StringBuilder sb = new StringBuilder();
        for (int i = n, j = m; i > 0 && j > 0; ) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }
            else if (dp[i - 1][j] >= dp[i][j - 1]) i--;
            else j--;
        }
        return sb.reverse().toString();
    }
    static int longestCommonSubsequence(String a, String b) { return lcsString(a, b).length(); }

    static boolean isSub(String s, String t) { int i = 0; for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++; return i == s.length(); }

    public static void main(String[] args) {
        check("example 1", 3, longestCommonSubsequence("abcde", "ace"));
        check("example 1 string", "ace", lcsString("abcde", "ace"));
        check("example 3", 0, longestCommonSubsequence("abc", "def"));
        Random r = new Random(479);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, 1 + r.nextInt(9), "abc"), b = randString(r, 1 + r.nextInt(9), "abc");
            String got = lcsString(a, b);
            same("length", plain(a, b, a.length(), b.length()), got.length());
            same("common", true, isSub(got, a) && isSub(got, b));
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
