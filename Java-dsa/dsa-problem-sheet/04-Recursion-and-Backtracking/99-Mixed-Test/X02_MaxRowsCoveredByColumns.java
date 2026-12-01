/*
 * ============================================================================
 *  MIXED 02 : MAXIMUM ROWS COVERED BY COLUMNS                 LeetCode #2397
 *  https://leetcode.com/problems/maximum-rows-covered-by-columns/
 *  Stage 4 · Mixed Test   ->  PATTERN: Combinations (as bitmasks)
 *  Run:  java X02_MaxRowsCoveredByColumns.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary matrix m x n (n ≤ 12). Select exactly numSelect columns. A row is covered
 *    if every 1 in it lies in a selected column. Maximise covered rows.
 *      [[0,0,0],[1,0,1],[0,1,1],[0,0,1]], numSelect=2 -> 3   (columns 0 and 2)
 *      [[1],[0]], numSelect=1 -> 2
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Choose exactly k of n ≤ 12" -> C(n, k) combinations. Rows and selections are both
 *    subsets of columns -> bitmasks: row covered  <=>  (rowMask & ~selected) == 0.
 *
 *  HOW TO THINK ABOUT IT
 *      rows as masks:  000, 101, 110, 100       selected = 101 (cols 0, 2)
 *      covered: 000 ✓  101 ✓  110 ✗ (col 1 missing)  100 ✓  -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all 2^n masks, skip those with popcount != k, check each row cell by cell.
 *    2. Backtracking combinations of exactly k columns, rows pre-converted to masks.
 *    3. Gosper's hack: jump directly from one k-bit mask to the next.
 *
 *  APPROACH 1 · ALL 2^n MASKS, CELL-BY-CELL CHECK        Time O(2^n · m · n)
 *  APPROACH 2 · k-COMBINATIONS + ROW MASKS (pattern)     Time O(C(n,k) · m)
 *  APPROACH 3 · GOSPER'S HACK ITERATION (best)           same bound, no recursion
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try every set of columns of the right size; for each row check its ones."
 *    Comb:   "Precompute each row as a bitmask. Generate the C(n, k) selections; a row is covered
 *             when row & ~sel == 0. Count and keep the best."
 *    Gosper: "c = x & −x; r = x + c; next = (((r ^ x) >> 2) / c) | r — the next larger integer
 *             with the same number of set bits."
 *
 *  EDGE CASES   numSelect = n (all rows covered); rows of all zeros are always covered.
 * ============================================================================
 */

import java.util.*;

public class X02_MaxRowsCoveredByColumns {

    static int brute(int[][] matrix, int k) {
        int n = matrix[0].length, best = 0;
        for (int sel = 0; sel < (1 << n); sel++) {
            if (Integer.bitCount(sel) != k) continue;
            int cnt = 0;
            for (int[] row : matrix) {
                boolean ok = true;
                for (int c = 0; c < n; c++) if (row[c] == 1 && (sel >> c & 1) == 0) { ok = false; break; }
                if (ok) cnt++;
            }
            best = Math.max(best, cnt);
        }
        return best;
    }

    static int[] masks(int[][] matrix) {
        int[] m = new int[matrix.length];
        for (int i = 0; i < matrix.length; i++) for (int c = 0; c < matrix[0].length; c++) if (matrix[i][c] == 1) m[i] |= 1 << c;
        return m;
    }
    static int covered(int[] rows, int sel) { int cnt = 0; for (int r : rows) if ((r & ~sel) == 0) cnt++; return cnt; }

    static int maximumRowsComb(int[][] matrix, int k) { return comb(masks(matrix), matrix[0].length, 0, k, 0); }
    private static int comb(int[] rows, int n, int start, int left, int sel) {
        if (left == 0) return covered(rows, sel);
        int best = 0;
        for (int c = start; c <= n - left; c++) best = Math.max(best, comb(rows, n, c + 1, left - 1, sel | 1 << c));
        return best;
    }

    static int maximumRows(int[][] matrix, int numSelect) {
        int[] rows = masks(matrix);
        int n = matrix[0].length, best = 0;
        if (numSelect == 0) return covered(rows, 0);
        for (int x = (1 << numSelect) - 1; x < (1 << n); ) {
            best = Math.max(best, covered(rows, x));
            int c = x & -x, r = x + c;
            x = (((r ^ x) >> 2) / c) | r;                         // Gosper's hack
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, maximumRows(new int[][]{{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 0, 1}}, 2));
        check("example 2", 2, maximumRows(new int[][]{{1}, {0}}, 1));
        Random r = new Random(17);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(6), n = 1 + r.nextInt(8), k = 1 + r.nextInt(n);
            int[][] g = new int[m][n];
            for (int[] row : g) for (int c = 0; c < n; c++) row[c] = r.nextInt(3) == 0 ? 1 : 0;
            int want = brute(g, k);
            same("comb #" + t, want, maximumRowsComb(g, k));
            same("gosper #" + t, want, maximumRows(g, k));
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
