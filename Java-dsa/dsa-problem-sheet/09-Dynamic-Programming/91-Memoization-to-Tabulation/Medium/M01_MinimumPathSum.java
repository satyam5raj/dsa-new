/*
 * ============================================================================
 *  MEDIUM 01 : MINIMUM PATH SUM                               LeetCode #64
 *  https://leetcode.com/problems/minimum-path-sum/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java M01_MinimumPathSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Grid of non-negative numbers; move only right or down from top-left to bottom-right. Minimum sum.
 *      [[1,3,1],[1,5,1],[4,2,1]] -> 7 (1→3→1→1→1)        [[1,2,3],[4,5,6]] -> 12
 *
 *  HOW TO THINK ABOUT IT
 *    best(r, c) = grid[r][c] + min(best(r−1, c), best(r, c−1))  — arrive from above or from the left.
 *    Memo on (r, c). Table: fill row by row, left to right — then above and left are always ready.
 *    First row / first column have only one way in.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(2^(m+n))
 *  APPROACH 2 · MEMO ON (r, c)                           Time O(m·n)  Space O(m·n) + stack
 *  APPROACH 3 · 2-D TABLE, ROW-MAJOR ORDER               Time O(m·n)  Space O(m·n)
 *  APPROACH 4 · ONE ROW (dp[c] holds "above" until overwritten)   Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every cell is reached from above or from the left, so its best is its value plus the cheaper of
 *     those. Filling the table row by row guarantees both are computed. Because I only look one row
 *     back, a single array suffices."
 *
 *  EDGE CASES   1 x 1; single row/column.
 * ============================================================================
 */

import java.util.*;

public class M01_MinimumPathSum {

    static int plain(int[][] g, int r, int c) {
        if (r == 0 && c == 0) return g[0][0];
        int best = Integer.MAX_VALUE;
        if (r > 0) best = Math.min(best, plain(g, r - 1, c));
        if (c > 0) best = Math.min(best, plain(g, r, c - 1));
        return g[r][c] + best;
    }

    static int memo(int[][] g) { int m = g.length, n = g[0].length; Integer[][] memo = new Integer[m][n]; return go(g, m - 1, n - 1, memo); }
    private static int go(int[][] g, int r, int c, Integer[][] m) {
        if (r == 0 && c == 0) return g[0][0];
        if (m[r][c] != null) return m[r][c];
        int best = Integer.MAX_VALUE;
        if (r > 0) best = Math.min(best, go(g, r - 1, c, m));
        if (c > 0) best = Math.min(best, go(g, r, c - 1, m));
        return m[r][c] = g[r][c] + best;
    }

    static int minPathSum(int[][] grid) {
        int m = grid.length, n = grid[0].length; int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            if (r == 0 && c == 0) dp[r][c] = grid[0][0];
            else if (r == 0) dp[r][c] = dp[r][c - 1] + grid[r][c];
            else if (c == 0) dp[r][c] = dp[r - 1][c] + grid[r][c];
            else dp[r][c] = grid[r][c] + Math.min(dp[r - 1][c], dp[r][c - 1]);
        }
        return dp[m - 1][n - 1];
    }

    static int oneRow(int[][] g) {
        int n = g[0].length; int[] dp = new int[n]; Arrays.fill(dp, Integer.MAX_VALUE); dp[0] = 0;
        for (int[] row : g) { dp[0] += row[0]; for (int c = 1; c < n; c++) dp[c] = row[c] + Math.min(dp[c], dp[c - 1]); }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}};
        check("example 1", 7, minPathSum(ex));
        check("example 2", 12, minPathSum(new int[][]{{1, 2, 3}, {4, 5, 6}}));
        Random r = new Random(427);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(6), n = 1 + r.nextInt(6); int[][] g = new int[m][]; for (int i = 0; i < m; i++) g[i] = randArray(r, n, 0, 9);
            int want = plain(g, m - 1, n - 1);
            same("memo", want, memo(g)); same("table", want, minPathSum(g)); same("one row", want, oneRow(g));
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
