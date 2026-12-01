/*
 * ============================================================================
 *  HARD 03 : CHERRY PICKUP II                                 LeetCode #1463
 *  https://leetcode.com/problems/cherry-pickup-ii/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java H03_CherryPickupII.java
 * ============================================================================
 *
 *  PROBLEM
 *    rows x cols grid (<= 70 x 70) of cherries. Robot 1 starts at (0, 0), robot 2 at (0, cols−1). Each step
 *    both go down one row to column c−1, c or c+1. A cell visited by both counts once. Max cherries.
 *      [[3,1,1],[2,5,1],[1,5,5],[2,1,1]] -> 24
 *      [[1,0,0,0,0,0,1],[2,0,0,0,0,3,0],[2,0,9,0,0,0,0],[0,3,0,5,4,0,0],[1,0,2,3,0,0,6]] -> 28
 *
 *  HOW TO THINK ABOUT IT
 *    Both robots are always on the same row, so the state is (row, c1, c2). 9 transitions per state.
 *        dp[r][c1][c2] = gain(r, c1, c2) + max over dc1, dc2 in {−1,0,1} of dp[r+1][c1+dc1][c2+dc2]
 *        gain = grid[r][c1] + (c1 == c2 ? 0 : grid[r][c2])
 *    Fill from the bottom row up (or top-down with −∞ for unreachable). Keep two layers.
 *
 *  APPROACH 1 · TRY ALL 9^(rows−1) JOINT MOVES           Time exponential
 *  APPROACH 2 · dp[row][c1][c2], TWO LAYERS (best)       Time O(rows · cols^2 · 9)  Space O(cols^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Both robots move down together, so their row is shared and the state is just both columns. Each
 *     step I try the 3×3 combinations of moves and avoid double counting when they share a cell."
 *
 *  EDGE CASES   cols = 2 (robots start on different cells but may meet); single row.
 * ============================================================================
 */

import java.util.*;

public class H03_CherryPickupII {

    static int brute(int[][] g, int r, int c1, int c2) {
        int cols = g[0].length; if (c1 < 0 || c2 < 0 || c1 >= cols || c2 >= cols) return Integer.MIN_VALUE / 2;
        int gain = g[r][c1] + (c1 == c2 ? 0 : g[r][c2]);
        if (r == g.length - 1) return gain;
        int best = Integer.MIN_VALUE / 2;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) best = Math.max(best, brute(g, r + 1, c1 + a, c2 + b));
        return gain + best;
    }

    static int cherryPickup(int[][] grid) {
        int rows = grid.length, cols = grid[0].length;
        int[][] below = new int[cols][cols];
        for (int r = rows - 1; r >= 0; r--) {
            int[][] cur = new int[cols][cols];
            for (int c1 = 0; c1 < cols; c1++)
                for (int c2 = 0; c2 < cols; c2++) {
                    int best = 0;
                    if (r < rows - 1) {
                        best = Integer.MIN_VALUE;
                        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                            int n1 = c1 + a, n2 = c2 + b;
                            if (n1 >= 0 && n1 < cols && n2 >= 0 && n2 < cols) best = Math.max(best, below[n1][n2]);
                        }
                    }
                    cur[c1][c2] = best + grid[r][c1] + (c1 == c2 ? 0 : grid[r][c2]);
                }
            below = cur;
        }
        return below[0][cols - 1];
    }

    public static void main(String[] args) {
        check("example 1", 24, cherryPickup(new int[][]{{3, 1, 1}, {2, 5, 1}, {1, 5, 5}, {2, 1, 1}}));
        check("example 2", 28, cherryPickup(new int[][]{{1, 0, 0, 0, 0, 0, 1}, {2, 0, 0, 0, 0, 3, 0}, {2, 0, 9, 0, 0, 0, 0}, {0, 3, 0, 5, 4, 0, 0}, {1, 0, 2, 3, 0, 0, 6}}));
        Random r = new Random(500);
        for (int t = 0; t < 200; t++) {
            int rows = 1 + r.nextInt(5), cols = 2 + r.nextInt(4); int[][] g = new int[rows][]; for (int i = 0; i < rows; i++) g[i] = randArray(r, cols, 0, 9);
            same("random", brute(g, 0, 0, cols - 1), cherryPickup(g));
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
