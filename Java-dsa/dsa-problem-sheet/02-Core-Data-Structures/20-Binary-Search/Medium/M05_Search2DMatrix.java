/*
 * ============================================================================
 *  MEDIUM 05 : SEARCH A 2D MATRIX                             LeetCode #74
 *  https://leetcode.com/problems/search-a-2d-matrix/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java M05_Search2DMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each row is sorted, and each row's first value is greater than the previous
 *    row's last value. Is target in the matrix? O(log(m·n)).
 *      [[1,3,5,7],[10,11,16,20],[23,30,34,60]], 3 -> true      13 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Read the rows one after another and you get ONE sorted array of m·n values.
 *    Binary search it with virtual indexes:  value(i) = matrix[i / n][i % n]
 *
 *         1  3  5  7 | 10 11 16 20 | 23 30 34 60
 *      i  0  1  2  3    4  5  6  7    8  9 10 11       i=5 -> row 5/4 = 1, col 5%4 = 1 -> 11
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Scan every cell -> O(m·n).
 *    2. Staircase from the top-right: too big -> move left, too small -> move down
 *       -> O(m + n). (Also works for LC 240 where rows don't chain.)
 *    3. Binary search the flattened index -> O(log(m·n)).
 *
 *  APPROACH 1 · BRUTE FORCE — scan all cells              Time O(m·n)        Space O(1)
 *  APPROACH 2 · STAIRCASE FROM TOP-RIGHT                  Time O(m + n)      Space O(1)
 *  APPROACH 3 · FLATTENED BINARY SEARCH (best)            Time O(log(m·n))   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The chained-rows guarantee makes the whole matrix one sorted sequence, so the
 *    full power of binary search applies.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:      "Check every cell: O(mn)."
 *    Staircase: "Start top-right: if it's bigger than target, the whole column below is too,
 *                so move left; if smaller, the row to the left is too, so move down. O(m+n)."
 *    Flat:      "Treat it as a sorted array of length m·n; index i maps to (i / n, i % n).
 *                Standard binary search: O(log(mn))."
 *
 *  EDGE CASES   one row; one column; target smaller/larger than everything.
 * ============================================================================
 */

import java.util.*;

public class M05_Search2DMatrix {

    static boolean searchScan(int[][] m, int t) { for (int[] row : m) for (int x : row) if (x == t) return true; return false; }

    static boolean searchStaircase(int[][] m, int t) {
        int r = 0, c = m[0].length - 1;
        while (r < m.length && c >= 0) {
            if (m[r][c] == t) return true;
            if (m[r][c] > t) c--; else r++;
        }
        return false;
    }

    static boolean searchMatrix(int[][] m, int t) {
        int rows = m.length, cols = m[0].length, lo = 0, hi = rows * cols - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2, v = m[mid / cols][mid % cols];   // virtual flat index
            if (v == t) return true;
            if (v < t) lo = mid + 1; else hi = mid - 1;
        }
        return false;
    }

    public static void main(String[] args) {
        int[][] m = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        check("3", true, searchMatrix(m, 3));
        check("13", false, searchMatrix(m, 13));
        check("60 (last)", true, searchMatrix(m, 60));
        Random r = new Random(9);
        for (int t = 0; t < 400; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] g = new int[R][C];
            int v = r.nextInt(5);
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) { g[i][j] = v; v += 1 + r.nextInt(3); }
            int target = r.nextInt(v + 2) - 1;
            boolean want = searchScan(g, target);
            same("staircase", want, searchStaircase(g, target));
            same("flat", want, searchMatrix(g, target));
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
