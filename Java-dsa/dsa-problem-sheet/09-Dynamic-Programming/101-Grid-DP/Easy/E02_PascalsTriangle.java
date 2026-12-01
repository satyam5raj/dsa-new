/*
 * ============================================================================
 *  EASY 02 : PASCAL'S TRIANGLE  (revisited as grid DP)        LeetCode #118
 *  https://leetcode.com/problems/pascals-triangle/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java E02_PascalsTriangle.java
 *  Full write-up (recursion, memo, table): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Easy/E02_PascalsTriangle.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Pascal's triangle IS a grid DP on a triangular grid: entry (r, c) counts the paths from the apex
 *    moving down-left or down-right, so it's the sum of its two parents — exactly Unique Paths tilted.
 *    This file computes rows by counting paths with DFS and with the table, and checks they agree.
 *      5 -> [[1],[1,1],[1,2,1],[1,3,3,1],[1,4,6,4,1]]
 *
 *  APPROACH 1 · COUNT PATHS FROM THE APEX BY DFS         Time O(2^r) per cell
 *  APPROACH 2 · ROW-BY-ROW TABLE                         Time O(rows^2)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Every entry is the number of ways to walk down to it, so it's the sum of the two entries above."
 * ============================================================================
 */

import java.util.*;

public class E02_PascalsTriangle {

    static int paths(int r, int c) { if (c < 0 || c > r) return 0; if (r == 0) return 1; return paths(r - 1, c - 1) + paths(r - 1, c); }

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
        List<List<Integer>> g = generate(16);
        for (int r = 0; r < 16; r++) for (int c = 0; c <= r; c++) same("cell", paths(r, c), (int) g.get(r).get(c));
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
