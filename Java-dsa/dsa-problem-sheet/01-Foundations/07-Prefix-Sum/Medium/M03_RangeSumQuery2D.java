/*
 * ============================================================================
 *  MEDIUM 03 : RANGE SUM QUERY 2D - IMMUTABLE                 LeetCode #304
 *  https://leetcode.com/problems/range-sum-query-2d-immutable/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java M03_RangeSumQuery2D.java
 * ============================================================================
 *
 *  PROBLEM
 *    Build NumMatrix(matrix), then answer many sumRegion(r1, c1, r2, c2) queries
 *    (inclusive rectangle) in O(1).
 *
 *  HOW TO THINK ABOUT IT
 *    P[r][c] = sum of the rectangle from (0,0) to (r-1, c-1) (one row/col of
 *    padding). A query rectangle is inclusion–exclusion of four corners:
 *
 *        ┌───────────┬─────┐
 *        │     A     │  B  │       want D = (A+B+C+D) - (A+B) - (A+C) + A
 *        ├───────────┼─────┤             = P[r2+1][c2+1] - P[r1][c2+1]
 *        │     C     │  D  │               - P[r2+1][c1] + P[r1][c1]
 *        └───────────┴─────┘
 *
 *    Build: P[r+1][c+1] = m[r][c] + P[r][c+1] + P[r+1][c] - P[r][c]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: loop over the rectangle per query -> O(r·c).
 *    2. 1D prefix per row: each query sums r rows in O(1) each -> O(rows).
 *    3. 2D prefix: O(1) per query. Draw the four rectangles to explain the formula.
 *
 *  APPROACH 1 · BRUTE FORCE — sum the rectangle           Query O(r·c)
 *  APPROACH 2 · ROW PREFIX SUMS                           Query O(rows)
 *  APPROACH 3 · 2D PREFIX SUM (best)                      Build O(r·c), Query O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each level of precomputation removes one dimension from the query cost:
 *    r·c -> r -> 1.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Sum the cells of the rectangle for every query: O(r·c) each."
 *    Rows:  "With prefix sums per row, each row of the rectangle is O(1): O(rows) per query."
 *    2D:    "P[i][j] holds the sum of the top-left i×j block. Any rectangle is the big
 *            block minus the strip above, minus the strip to the left, plus the corner I
 *            subtracted twice. O(1) per query."
 *
 *  EDGE CASES   single cell; full matrix; rectangle touching row 0 / col 0 (padding).
 * ============================================================================
 */

import java.util.*;

public class M03_RangeSumQuery2D {

    static class NumMatrixBrute {
        final int[][] m;
        NumMatrixBrute(int[][] m) { this.m = m; }
        int sumRegion(int r1, int c1, int r2, int c2) {
            int s = 0;
            for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) s += m[r][c];
            return s;
        }
    }

    static class NumMatrixRows {
        final int[][] row;                                // row[r][c] = m[r][0..c-1]
        NumMatrixRows(int[][] m) {
            row = new int[m.length][m[0].length + 1];
            for (int r = 0; r < m.length; r++)
                for (int c = 0; c < m[0].length; c++) row[r][c + 1] = row[r][c] + m[r][c];
        }
        int sumRegion(int r1, int c1, int r2, int c2) {
            int s = 0;
            for (int r = r1; r <= r2; r++) s += row[r][c2 + 1] - row[r][c1];
            return s;
        }
    }

    static class NumMatrix {
        final int[][] P;
        NumMatrix(int[][] m) {
            int R = m.length, C = m[0].length;
            P = new int[R + 1][C + 1];
            for (int r = 0; r < R; r++)
                for (int c = 0; c < C; c++) P[r + 1][c + 1] = m[r][c] + P[r][c + 1] + P[r + 1][c] - P[r][c];
        }
        int sumRegion(int r1, int c1, int r2, int c2) {
            return P[r2 + 1][c2 + 1] - P[r1][c2 + 1] - P[r2 + 1][c1] + P[r1][c1];
        }
    }

    public static void main(String[] args) {
        int[][] m = {{3, 0, 1, 4, 2}, {5, 6, 3, 2, 1}, {1, 2, 0, 1, 5}, {4, 1, 0, 1, 7}, {1, 0, 3, 0, 5}};
        NumMatrix nm = new NumMatrix(m);
        check("sumRegion(2,1,4,3)", 8, nm.sumRegion(2, 1, 4, 3));
        check("sumRegion(1,1,2,2)", 11, nm.sumRegion(1, 1, 2, 2));
        check("sumRegion(1,2,2,4)", 12, nm.sumRegion(1, 2, 2, 4));
        Random r = new Random(6);
        for (int t = 0; t < 100; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(11) - 5;
            NumMatrixBrute b = new NumMatrixBrute(g);
            NumMatrixRows rw = new NumMatrixRows(g);
            NumMatrix f = new NumMatrix(g);
            for (int q = 0; q < 10; q++) {
                int r1 = r.nextInt(R), r2 = r1 + r.nextInt(R - r1), c1 = r.nextInt(C), c2 = c1 + r.nextInt(C - c1);
                int want = b.sumRegion(r1, c1, r2, c2);
                same("rows", want, rw.sumRegion(r1, c1, r2, c2));
                same("2D", want, f.sumRegion(r1, c1, r2, c2));
            }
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
