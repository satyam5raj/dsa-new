/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM PATH SUM  (revisited: output the path)   LeetCode #64
 *  https://leetcode.com/problems/minimum-path-sum/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java M02_MinimumPathSum.java
 *  Full write-up (recursion, memo, table, one row): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Medium/M01_MinimumPathSum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Grid DP with costs. Follow-up: "print the path". Keep the full table; from (m−1, n−1) step to
 *    whichever of (up, left) has the smaller dp value (that's where the optimum came from) until (0, 0).
 *      [[1,3,1],[1,5,1],[4,2,1]] -> 7, path (0,0)→(0,1)→(0,2)→(1,2)→(2,2)
 *
 *  APPROACH 1 · ENUMERATE PATHS                          Time exponential
 *  APPROACH 2 · TABLE + WALK BACK                        Time O(m·n)  Space O(m·n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The table stores the best cost to each cell; walking back, I always step to the neighbour that
 *     produced the minimum."
 * ============================================================================
 */

import java.util.*;

public class M02_MinimumPathSum {

    static int dfs(int[][] g, int r, int c) {
        int m = g.length, n = g[0].length; if (r == m - 1 && c == n - 1) return g[r][c];
        int best = Integer.MAX_VALUE; if (r + 1 < m) best = Math.min(best, dfs(g, r + 1, c)); if (c + 1 < n) best = Math.min(best, dfs(g, r, c + 1));
        return g[r][c] + best;
    }

    static List<int[]> bestPath(int[][] g) {
        int m = g.length, n = g[0].length; int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            if (r == 0 && c == 0) dp[r][c] = g[0][0];
            else dp[r][c] = g[r][c] + Math.min(r > 0 ? dp[r - 1][c] : Integer.MAX_VALUE, c > 0 ? dp[r][c - 1] : Integer.MAX_VALUE);
        }
        LinkedList<int[]> path = new LinkedList<>();
        int r = m - 1, c = n - 1; path.addFirst(new int[]{r, c});
        while (r > 0 || c > 0) {
            if (c == 0 || (r > 0 && dp[r - 1][c] <= dp[r][c - 1])) r--; else c--;
            path.addFirst(new int[]{r, c});
        }
        return path;
    }
    static int minPathSum(int[][] g) { int s = 0; for (int[] p : bestPath(g)) s += g[p[0]][p[1]]; return s; }

    public static void main(String[] args) {
        int[][] ex = {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}};
        check("example 1", 7, minPathSum(ex));
        StringBuilder sb = new StringBuilder(); for (int[] p : bestPath(ex)) sb.append(Arrays.toString(p));
        check("example 1 path", "[0, 0][0, 1][0, 2][1, 2][2, 2]", sb.toString());
        check("example 2", 12, minPathSum(new int[][]{{1, 2, 3}, {4, 5, 6}}));
        Random r = new Random(494);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(6), n = 1 + r.nextInt(6); int[][] g = new int[m][]; for (int i = 0; i < m; i++) g[i] = randArray(r, n, 0, 9);
            List<int[]> p = bestPath(g);
            same("cost", dfs(g, 0, 0), minPathSum(g));
            same("path length", m + n - 1, p.size());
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
