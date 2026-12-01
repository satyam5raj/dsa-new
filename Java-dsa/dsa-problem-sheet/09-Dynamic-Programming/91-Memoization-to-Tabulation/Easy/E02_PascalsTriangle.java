/*
 * ============================================================================
 *  EASY 02 : PASCAL'S TRIANGLE                                LeetCode #118
 *  https://leetcode.com/problems/pascals-triangle/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java E02_PascalsTriangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the first numRows rows of Pascal's triangle (1 <= numRows <= 30).
 *      5 -> [[1],[1,1],[1,2,1],[1,3,3,1],[1,4,6,4,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    C(r, c) = C(r−1, c−1) + C(r−1, c), with C(r, 0) = C(r, r) = 1.
 *    Recursion per cell recomputes the cells above many times; memo fixes that; the table IS the
 *    triangle: build row r from row r−1, left to right.
 *
 *  APPROACH 1 · RECURSIVE C(r, c) PER CELL               Time O(2^r) per cell
 *  APPROACH 2 · MEMO ON (r, c)                           Time O(rows^2)
 *  APPROACH 3 · ROW-BY-ROW TABLE (best)                  Time O(rows^2)  — output size
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each entry is the sum of the two above it. Computing rows top to bottom means both are ready when
 *     I need them — that's the tabulated version of the recursive definition."
 *
 *  EDGE CASES   numRows = 1; values up to C(29,14) = 77558760 fit in int.
 * ============================================================================
 */

import java.util.*;

public class E02_PascalsTriangle {

    static int rec(int r, int c) { return c == 0 || c == r ? 1 : rec(r - 1, c - 1) + rec(r - 1, c); }
    static List<List<Integer>> viaRecursion(int n) { List<List<Integer>> out = new ArrayList<>(); for (int r = 0; r < n; r++) { List<Integer> row = new ArrayList<>(); for (int c = 0; c <= r; c++) row.add(rec(r, c)); out.add(row); } return out; }

    static List<List<Integer>> viaMemo(int n) {
        int[][] m = new int[n][n]; List<List<Integer>> out = new ArrayList<>();
        for (int r = 0; r < n; r++) { List<Integer> row = new ArrayList<>(); for (int c = 0; c <= r; c++) row.add(memo(r, c, m)); out.add(row); }
        return out;
    }
    private static int memo(int r, int c, int[][] m) { if (c == 0 || c == r) return 1; if (m[r][c] != 0) return m[r][c]; return m[r][c] = memo(r - 1, c - 1, m) + memo(r - 1, c, m); }

    static List<List<Integer>> generate(int numRows) {
        List<List<Integer>> rows = new ArrayList<>();
        for (int r = 0; r < numRows; r++) {
            List<Integer> row = new ArrayList<>();
            for (int c = 0; c <= r; c++) row.add(c == 0 || c == r ? 1 : rows.get(r - 1).get(c - 1) + rows.get(r - 1).get(c));
            rows.add(row);
        }
        return rows;
    }

    public static void main(String[] args) {
        check("example 1", "[[1], [1, 1], [1, 2, 1], [1, 3, 3, 1], [1, 4, 6, 4, 1]]", generate(5).toString());
        check("example 2", "[[1]]", generate(1).toString());
        check("row 30 middle", 77558760, generate(30).get(29).get(14));
        for (int n = 1; n <= 18; n++) { String want = viaRecursion(n).toString(); same("memo", want, viaMemo(n).toString()); same("table", want, generate(n).toString()); }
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
