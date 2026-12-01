/*
 * ============================================================================
 *  MEDIUM 02 : SET MATRIX ZEROES                              LeetCode #73
 *  https://leetcode.com/problems/set-matrix-zeroes/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java M02_SetMatrixZeroes.java
 * ============================================================================
 *
 *  PROBLEM
 *    If a cell is 0, set its entire row and column to 0, in place.
 *    Follow-up: O(1) extra space.
 *      [[1,1,1],[1,0,1],[1,1,1]] -> [[1,0,1],[0,0,0],[1,0,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Trap: zeroing as you scan creates NEW zeros that wrongly spread. So first
 *    RECORD which rows and columns to clear, then clear.
 *    O(1) space: use row 0 and column 0 as the flag arrays. Their own original
 *    contents need two extra booleans (does row 0 / column 0 itself contain a 0?).
 *
 *      1 1 1         flags after the scan (cell (1,1) is 0):
 *      1 0 1   ->    matrix[1][0] = 0 (row 1 flag), matrix[0][1] = 0 (col 1 flag)
 *      1 1 1         then clear rows/cols from the flags, row 0 / col 0 last
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy the matrix; for every zero in the copy, clear the row and column
 *       in the original -> O(mn) extra space (and O(mn(m+n)) time if naive).
 *    2. Two boolean arrays rows[m], cols[n] -> O(m + n) space.
 *    3. First row/column as markers + two booleans -> O(1) extra space.
 *
 *  APPROACH 1 · BRUTE FORCE — copy of the matrix          Time O(mn(m+n))  Space O(mn)
 *  APPROACH 2 · ROW AND COLUMN FLAG ARRAYS                Time O(mn)       Space O(m+n)
 *  APPROACH 3 · FIRST ROW/COLUMN AS FLAGS (best)          Time O(mn)       Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The cells of row 0 / column 0 are going to be overwritten anyway if their
 *    row/column is cleared, so borrowing them as flags loses nothing — as long as we
 *    remember their own original state separately.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:   "Look for zeros in a copy so new zeros don't spread: O(mn) memory."
 *    Arrays: "Mark rows and columns that contain a zero, then clear them: O(m + n)."
 *    Inplace:"Use the first row and column as those markers. Two booleans remember whether
 *             row 0 and column 0 had zeros themselves. Clear the inner cells from the
 *             markers first, then row 0 and column 0 last so the markers aren't destroyed
 *             early. O(1) extra space."
 *
 *  EDGE CASES   zero in row 0 or column 0; zero at (0,0); single row/column.
 * ============================================================================
 */

import java.util.*;

public class M02_SetMatrixZeroes {

    static void setZeroesCopy(int[][] m) {
        int R = m.length, C = m[0].length;
        int[][] orig = new int[R][];
        for (int i = 0; i < R; i++) orig[i] = m[i].clone();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (orig[r][c] == 0) {
                    for (int k = 0; k < C; k++) m[r][k] = 0;
                    for (int k = 0; k < R; k++) m[k][c] = 0;
                }
    }

    static void setZeroesFlags(int[][] m) {
        int R = m.length, C = m[0].length;
        boolean[] rows = new boolean[R], cols = new boolean[C];
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (m[r][c] == 0) { rows[r] = true; cols[c] = true; }
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (rows[r] || cols[c]) m[r][c] = 0;
    }

    static void setZeroes(int[][] m) {
        int R = m.length, C = m[0].length;
        boolean row0 = false, col0 = false;
        for (int c = 0; c < C; c++) if (m[0][c] == 0) row0 = true;
        for (int r = 0; r < R; r++) if (m[r][0] == 0) col0 = true;
        for (int r = 1; r < R; r++)
            for (int c = 1; c < C; c++)
                if (m[r][c] == 0) { m[r][0] = 0; m[0][c] = 0; }        // borrow row 0 / col 0 as flags
        for (int r = 1; r < R; r++)
            for (int c = 1; c < C; c++)
                if (m[r][0] == 0 || m[0][c] == 0) m[r][c] = 0;
        if (row0) for (int c = 0; c < C; c++) m[0][c] = 0;              // their own state last
        if (col0) for (int r = 0; r < R; r++) m[r][0] = 0;
    }

    public static void main(String[] args) {
        int[][] a = {{1, 1, 1}, {1, 0, 1}, {1, 1, 1}};
        setZeroes(a);
        check("example 1", new int[][]{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}, a);
        int[][] b = {{0, 1, 2, 0}, {3, 4, 5, 2}, {1, 3, 1, 5}};
        setZeroes(b);
        check("example 2", new int[][]{{0, 0, 0, 0}, {0, 4, 5, 0}, {0, 3, 1, 0}}, b);
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(4) == 0 ? 0 : 1 + r.nextInt(5);
            int[][] g1 = copy(g), g2 = copy(g), g3 = copy(g);
            setZeroesCopy(g1); setZeroesFlags(g2); setZeroes(g3);
            same("flags", g1, g2);
            same("in place", g1, g3);
        }
        summary();
    }
    static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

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
