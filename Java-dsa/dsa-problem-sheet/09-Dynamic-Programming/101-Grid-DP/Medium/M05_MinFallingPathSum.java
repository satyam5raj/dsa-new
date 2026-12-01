/*
 * ============================================================================
 *  MEDIUM 05 : MINIMUM FALLING PATH SUM                       LeetCode #931
 *  https://leetcode.com/problems/minimum-falling-path-sum/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java M05_MinFallingPathSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n matrix. A falling path starts anywhere in row 0 and moves to (r+1, c−1), (r+1, c) or (r+1, c+1).
 *    Minimum sum. n <= 100.
 *      [[2,1,3],[6,5,4],[7,8,9]] -> 13 (1→5→7 or 1→4→8)        [[-19,57],[-40,-5]] -> -59
 *
 *  HOW TO THINK ABOUT IT
 *    best(r, c) = m[r][c] + min of the up to three cells above. Row r only needs row r−1 -> keep one
 *    previous row (copy needed: each new cell reads THREE old cells, so in-place would overwrite c−1).
 *
 *  APPROACH 1 · ALL 3^(n−1) PATHS FROM EACH START        Time exponential
 *  APPROACH 2 · ROW-BY-ROW dp WITH A PREVIOUS ROW (best) Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each cell's best falling sum is its value plus the best of the three cells it can fall from. I
 *     keep the previous row in a separate array since every cell reads three of its neighbours."
 *
 *  EDGE CASES   n = 1; borders have only two parents.
 * ============================================================================
 */

import java.util.*;

public class M05_MinFallingPathSum {

    static int dfs(int[][] a, int r, int c) {
        if (c < 0 || c >= a.length) return Integer.MAX_VALUE;
        if (r == a.length - 1) return a[r][c];
        return a[r][c] + Math.min(dfs(a, r + 1, c - 1), Math.min(dfs(a, r + 1, c), dfs(a, r + 1, c + 1)));
    }
    static int brute(int[][] a) { int best = Integer.MAX_VALUE; for (int c = 0; c < a.length; c++) best = Math.min(best, dfs(a, 0, c)); return best; }

    static int minFallingPathSum(int[][] matrix) {
        int n = matrix.length; int[] prev = matrix[0].clone();
        for (int r = 1; r < n; r++) {
            int[] cur = new int[n];
            for (int c = 0; c < n; c++) {
                int best = prev[c];
                if (c > 0) best = Math.min(best, prev[c - 1]);
                if (c < n - 1) best = Math.min(best, prev[c + 1]);
                cur[c] = matrix[r][c] + best;
            }
            prev = cur;
        }
        int ans = Integer.MAX_VALUE; for (int x : prev) ans = Math.min(ans, x); return ans;
    }

    public static void main(String[] args) {
        check("example 1", 13, minFallingPathSum(new int[][]{{2, 1, 3}, {6, 5, 4}, {7, 8, 9}}));
        check("example 2", -59, minFallingPathSum(new int[][]{{-19, 57}, {-40, -5}}));
        Random r = new Random(497);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(6); int[][] a = new int[n][]; for (int i = 0; i < n; i++) a[i] = randArray(r, n, -20, 20); same("random", brute(a), minFallingPathSum(a)); }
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
