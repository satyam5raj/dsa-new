/*
 * ============================================================================
 *  MEDIUM 01 : UNIQUE PATHS  (revisited as space optimisation)   LeetCode #62
 *  https://leetcode.com/problems/unique-paths/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java M01_UniquePaths.java
 *  Full write-up (recursion, memo, combinatorics): 09-Dynamic-Programming/90-Recursion-to-Memoization/Medium/M01_UniquePaths.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    dp[r][c] = dp[r−1][c] + dp[r][c−1]. Keep one row: before the update, dp[c] holds the cell ABOVE;
 *    dp[c−1] was already updated this row, so it's the cell to the LEFT. Left-to-right is exactly right.
 *        dp[c] += dp[c − 1]
 *      m 3, n 7 -> 28      m 3, n 2 -> 3
 *
 *  APPROACH 1 · FULL m x n TABLE                         Time O(m·n)  Space O(m·n)
 *  APPROACH 2 · ONE ROW                                  Time O(m·n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "In a single array, the old value at c is 'from above' and the new value at c−1 is 'from the left',
 *     so dp[c] += dp[c−1] scanning left to right does the whole recurrence."
 * ============================================================================
 */

import java.util.*;

public class M01_UniquePaths {

    static int table(int m, int n) {
        int[][] dp = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) dp[r][c] = r == 0 || c == 0 ? 1 : dp[r - 1][c] + dp[r][c - 1];
        return dp[m - 1][n - 1];
    }

    static int uniquePaths(int m, int n) {
        int[] dp = new int[n]; Arrays.fill(dp, 1);
        for (int r = 1; r < m; r++) for (int c = 1; c < n; c++) dp[c] += dp[c - 1];
        return dp[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 28, uniquePaths(3, 7));
        check("example 2", 3, uniquePaths(3, 2));
        for (int m = 1; m <= 15; m++) for (int n = 1; n <= 15; n++) same(m + "x" + n, table(m, n), uniquePaths(m, n));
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
