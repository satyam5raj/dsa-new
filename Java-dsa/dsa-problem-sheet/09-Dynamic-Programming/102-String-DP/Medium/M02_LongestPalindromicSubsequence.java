/*
 * ============================================================================
 *  MEDIUM 02 : LONGEST PALINDROMIC SUBSEQUENCE  (revisited as interval memo)   LeetCode #516
 *  https://leetcode.com/problems/longest-palindromic-subsequence/
 *  Stage 9 · Pattern 102 · String DP
 *  Run:  java M02_LongestPalindromicSubsequence.java
 *  Full write-ups: 09-Dynamic-Programming/92-Space-Optimisation/Hard/H02_LongestPalindromicSubsequence.java (table, one row)
 *                  09-Dynamic-Programming/99-LCS/Medium/M05_LongestPalindromicSubsequence.java (LCS with reverse)
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The interval-DP template on one string, written top-down so the interval structure is explicit:
 *        lps(i, j) = s[i]==s[j] ? 2 + lps(i+1, j−1) : max(lps(i+1, j), lps(i, j−1))
 *    Compare with the SUBSTRING problems (647/5): there a mismatch kills the interval; here (subsequence)
 *    a mismatch just drops one end.
 *      "bbbab" -> 4      "cbbd" -> 2
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(2^n)
 *  APPROACH 2 · INTERVAL MEMO                            Time O(n^2)  Space O(n^2)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Matching ends both join the palindrome; otherwise one end is useless, so drop it. Memo on (i, j)."
 * ============================================================================
 */

import java.util.*;

public class M02_LongestPalindromicSubsequence {

    static int plain(String s, int i, int j) { if (i > j) return 0; if (i == j) return 1; return s.charAt(i) == s.charAt(j) ? 2 + plain(s, i + 1, j - 1) : Math.max(plain(s, i + 1, j), plain(s, i, j - 1)); }

    static int longestPalindromeSubseq(String s) { return memo(s, 0, s.length() - 1, new int[s.length()][s.length()]); }
    private static int memo(String s, int i, int j, int[][] m) {
        if (i > j) return 0;
        if (i == j) return 1;
        if (m[i][j] != 0) return m[i][j];
        return m[i][j] = s.charAt(i) == s.charAt(j) ? 2 + memo(s, i + 1, j - 1, m) : Math.max(memo(s, i + 1, j, m), memo(s, i, j - 1, m));
    }

    public static void main(String[] args) {
        check("example 1", 4, longestPalindromeSubseq("bbbab"));
        check("example 2", 2, longestPalindromeSubseq("cbbd"));
        Random r = new Random(503);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(13), "abc"); same("random", plain(s, 0, s.length() - 1), longestPalindromeSubseq(s)); }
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
