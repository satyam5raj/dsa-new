/*
 * ============================================================================
 *  HARD 03 : DISTINCT SUBSEQUENCES  (revisited as a counting table)   LeetCode #115
 *  https://leetcode.com/problems/distinct-subsequences/
 *  Stage 9 · Pattern 100 · Edit Distance
 *  Run:  java H03_DistinctSubsequences.java
 *  Full write-up (recursion, memo): 04-Recursion-and-Backtracking/34-Subsequences/Hard/H02_DistinctSubsequences.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Counting instead of optimising over the (i, j) grid:
 *        ways[i][j] = # ways t[0..j) appears as a subsequence of s[0..i)
 *                   = ways[i−1][j]                                   (don't use s[i−1])
 *                   + (s[i−1] == t[j−1] ? ways[i−1][j−1] : 0)        (use it for t[j−1])
 *        ways[i][0] = 1 (empty t), ways[0][j>0] = 0
 *    One row: iterate j BACKWARDS so ways[j−1] still holds row i−1 (like a 0/1 knapsack).
 *      "rabbbit","rabbit" -> 3      "babgbag","bag" -> 5
 *
 *  APPROACH 1 · RECURSION                                Time exponential
 *  APPROACH 2 · 2-D COUNTING TABLE                       Time O(n·m)  Space O(n·m)
 *  APPROACH 3 · ONE ROW, j DOWNWARD                      Time O(n·m)  Space O(m)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each character of s is either skipped or, if it equals the current char of t, used to match it.
 *     Counting both branches over prefix pairs gives the table; going j downward lets me keep one row."
 *  NOTE  LC guarantees the answer fits in 32 bits; intermediate cells may not — use long (or unsigned).
 * ============================================================================
 */

import java.util.*;

public class H03_DistinctSubsequences {

    static long plain(String s, String t, int i, int j) { if (j == 0) return 1; if (i == 0) return 0; long w = plain(s, t, i - 1, j); if (s.charAt(i - 1) == t.charAt(j - 1)) w += plain(s, t, i - 1, j - 1); return w; }

    static long table(String s, String t) {
        int n = s.length(), m = t.length(); long[][] w = new long[n + 1][m + 1];
        for (int i = 0; i <= n; i++) w[i][0] = 1;
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) w[i][j] = w[i - 1][j] + (s.charAt(i - 1) == t.charAt(j - 1) ? w[i - 1][j - 1] : 0);
        return w[n][m];
    }

    static int numDistinct(String s, String t) {
        int m = t.length(); long[] w = new long[m + 1]; w[0] = 1;
        for (int i = 1; i <= s.length(); i++)
            for (int j = m; j >= 1; j--)
                if (s.charAt(i - 1) == t.charAt(j - 1)) w[j] += w[j - 1];
        return (int) w[m];
    }

    public static void main(String[] args) {
        check("example 1", 3, numDistinct("rabbbit", "rabbit"));
        check("example 2", 5, numDistinct("babgbag", "bag"));
        Random r = new Random(492);
        for (int t = 0; t < 400; t++) { String s = randString(r, r.nextInt(12), "ab"), tt = randString(r, r.nextInt(5), "ab"); long want = plain(s, tt, s.length(), tt.length()); same("table", want, table(s, tt)); same("one row", (int) want, numDistinct(s, tt)); }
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
