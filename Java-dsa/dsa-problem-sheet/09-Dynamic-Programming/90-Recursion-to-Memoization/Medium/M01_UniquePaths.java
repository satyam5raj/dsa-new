/*
 * ============================================================================
 *  MEDIUM 01 : UNIQUE PATHS                                   LeetCode #62
 *  https://leetcode.com/problems/unique-paths/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java M01_UniquePaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    Robot at the top-left of an m x n grid moves only right or down. Number of paths to bottom-right.
 *      m 3, n 7 -> 28        m 3, n 2 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    paths(r, c) = paths(r+1, c) + paths(r, c+1), with paths = 1 on the last row or last column.
 *    Many routes pass through the same cell, so paths(r, c) is recomputed — memo on (r, c): m·n states.
 *    Even better: every path is a sequence of (m−1) downs and (n−1) rights -> C(m+n−2, m−1).
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(2^(m+n))
 *  APPROACH 2 · MEMO ON (r, c)                           Time O(m·n)  Space O(m·n)
 *  APPROACH 3 · COMBINATORICS C(m+n−2, m−1)              Time O(min(m,n))  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Memo:  "From each cell I go right or down; the count from a cell doesn't depend on how I got there,
 *            so I cache it per cell."
 *    Math:  "A path is just choosing which m−1 of the m+n−2 moves are 'down'."
 *
 *  EDGE CASES   1 x n or m x 1 -> 1; compute the binomial with long and divide stepwise (stays exact).
 * ============================================================================
 */

import java.util.*;

public class M01_UniquePaths {

    static int plain(int r, int c, int m, int n) { return r == m - 1 || c == n - 1 ? 1 : plain(r + 1, c, m, n) + plain(r, c + 1, m, n); }

    static int uniquePaths(int m, int n) { return memo(0, 0, m, n, new int[m][n]); }
    private static int memo(int r, int c, int m, int n, int[][] dp) {
        if (r == m - 1 || c == n - 1) return 1;
        if (dp[r][c] != 0) return dp[r][c];
        return dp[r][c] = memo(r + 1, c, m, n, dp) + memo(r, c + 1, m, n, dp);
    }

    static int binomial(int m, int n) {
        long res = 1; int k = Math.min(m, n) - 1, total = m + n - 2;
        for (int i = 1; i <= k; i++) res = res * (total - k + i) / i;   // exact at each step
        return (int) res;
    }

    public static void main(String[] args) {
        check("example 1", 28, uniquePaths(3, 7));
        check("example 2", 3, uniquePaths(3, 2));
        check("100 x 7 (big)", binomial(100, 7), uniquePaths(100, 7));
        for (int m = 1; m <= 10; m++) for (int n = 1; n <= 10; n++) { int want = plain(0, 0, m, n); same("memo", want, uniquePaths(m, n)); same("binomial", want, binomial(m, n)); }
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
