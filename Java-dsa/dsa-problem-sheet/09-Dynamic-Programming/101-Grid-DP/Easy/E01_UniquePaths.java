/*
 * ============================================================================
 *  EASY 01 : UNIQUE PATHS  (revisited as grid DP)             LeetCode #62
 *  https://leetcode.com/problems/unique-paths/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java E01_UniquePaths.java
 *  Full write-ups: 09-Dynamic-Programming/90-Recursion-to-Memoization/Medium/M01_UniquePaths.java (recursion, memo, binomial)
 *                  09-Dynamic-Programming/92-Space-Optimisation/Medium/M01_UniquePaths.java (one row)
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The canonical grid DP: paths(r, c) = paths(r−1, c) + paths(r, c−1), first row/column = 1.
 *    Printing the table shows Pascal's triangle rotated 45° — which is why the closed form is a binomial.
 *        1  1  1  1
 *        1  2  3  4
 *        1  3  6 10
 *      m 3, n 7 -> 28      m 3, n 2 -> 3
 *
 *  APPROACH 1 · ENUMERATE PATHS (DFS)                    Time O(C(m+n−2, m−1))
 *  APPROACH 2 · GRID TABLE                               Time O(m·n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each cell is entered from above or from the left, so its path count is the sum of those two."
 * ============================================================================
 */

import java.util.*;

public class E01_UniquePaths {

    static int dfs(int r, int c, int m, int n) { if (r == m - 1 && c == n - 1) return 1; int w = 0; if (r + 1 < m) w += dfs(r + 1, c, m, n); if (c + 1 < n) w += dfs(r, c + 1, m, n); return w; }

    static int uniquePaths(int m, int n) {
        int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) dp[r][c] = (r == 0 || c == 0) ? 1 : dp[r - 1][c] + dp[r][c - 1];
        return dp[m - 1][n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 28, uniquePaths(3, 7));
        check("example 2", 3, uniquePaths(3, 2));
        for (int m = 1; m <= 9; m++) for (int n = 1; n <= 9; n++) same(m + "x" + n, dfs(0, 0, m, n), uniquePaths(m, n));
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
