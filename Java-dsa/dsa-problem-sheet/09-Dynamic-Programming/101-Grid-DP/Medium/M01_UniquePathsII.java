/*
 * ============================================================================
 *  MEDIUM 01 : UNIQUE PATHS II                                LeetCode #63
 *  https://leetcode.com/problems/unique-paths-ii/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java M01_UniquePathsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Like Unique Paths, but cells with 1 are obstacles. Count right/down paths avoiding them.
 *      [[0,0,0],[0,1,0],[0,0,0]] -> 2        [[0,1],[0,0]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Same recurrence, but an obstacle cell has 0 paths. The FIRST row/column are no longer all 1: once an
 *    obstacle appears, everything after it in that row/column is 0. With one row dp[c]:
 *        obstacle -> dp[c] = 0; else dp[c] += dp[c−1] (for c > 0)
 *    Starting with dp[0] = 1 handles the borders automatically.
 *
 *  APPROACH 1 · DFS OVER PATHS                           Time exponential
 *  APPROACH 2 · 2-D TABLE                                Time O(m·n)  Space O(m·n)
 *  APPROACH 3 · ONE ROW (best)                           Time O(m·n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Paths into a cell = paths from above + paths from the left, and zero if the cell is blocked. With one
 *     array, dp[c] already holds 'above'; I add 'left' unless the cell is an obstacle."
 *
 *  EDGE CASES   start or end blocked -> 0; single cell.
 * ============================================================================
 */

import java.util.*;

public class M01_UniquePathsII {

    static int dfs(int[][] g, int r, int c) {
        if (r >= g.length || c >= g[0].length || g[r][c] == 1) return 0;
        if (r == g.length - 1 && c == g[0].length - 1) return 1;
        return dfs(g, r + 1, c) + dfs(g, r, c + 1);
    }

    static int table(int[][] g) {
        int m = g.length, n = g[0].length; int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            if (g[r][c] == 1) continue;
            if (r == 0 && c == 0) dp[r][c] = 1;
            else dp[r][c] = (r > 0 ? dp[r - 1][c] : 0) + (c > 0 ? dp[r][c - 1] : 0);
        }
        return dp[m - 1][n - 1];
    }

    static int uniquePathsWithObstacles(int[][] obstacleGrid) {
        int n = obstacleGrid[0].length; int[] dp = new int[n]; dp[0] = 1;
        for (int[] row : obstacleGrid)
            for (int c = 0; c < n; c++) {
                if (row[c] == 1) dp[c] = 0;
                else if (c > 0) dp[c] += dp[c - 1];
            }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 2, uniquePathsWithObstacles(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}));
        check("example 2", 1, uniquePathsWithObstacles(new int[][]{{0, 1}, {0, 0}}));
        check("start blocked", 0, uniquePathsWithObstacles(new int[][]{{1}}));
        Random r = new Random(493);
        for (int t = 0; t < 400; t++) {
            int m = 1 + r.nextInt(6), n = 1 + r.nextInt(6); int[][] g = new int[m][n];
            for (int[] row : g) for (int c = 0; c < n; c++) row[c] = r.nextInt(5) == 0 ? 1 : 0;
            int want = dfs(g, 0, 0);
            same("table", want, table(g)); same("one row", want, uniquePathsWithObstacles(g));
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
