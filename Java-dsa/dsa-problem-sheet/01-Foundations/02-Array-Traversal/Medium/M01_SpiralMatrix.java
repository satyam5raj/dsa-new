/*
 * ============================================================================
 *  MEDIUM 01 : SPIRAL MATRIX                                  LeetCode #54
 *  https://leetcode.com/problems/spiral-matrix/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java M01_SpiralMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return all elements of an m x n matrix in clockwise spiral order.
 *      [[1,2,3],
 *       [4,5,6],     ->  [1,2,3,6,9,8,7,4,5]
 *       [7,8,9]]
 *
 *  HOW TO THINK ABOUT IT
 *    Peel the matrix like an onion. Keep four walls and shrink one wall after
 *    walking along it:
 *
 *        top    → 1  2  3          1. walk top row L→R,   then top++
 *                 4  5  6 ↓        2. walk right col T→B, then right--
 *        bottom ← 7  8  9          3. walk bottom row R→L, then bottom--
 *               ↑                  4. walk left col B→T,  then left++
 *
 *    Check the walls haven't crossed before steps 3 and 4, otherwise a single
 *    remaining row/column is printed twice.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Simulation: walk with a direction vector, turning right when you hit a
 *       wall or a visited cell. Needs a visited[][] grid.
 *    2. Better: four boundaries replace the visited grid.
 *    3. Dry-run a non-square case (3x4 or a single row) to catch the
 *       double-count bug.
 *
 *  APPROACH 1 · SIMULATION WITH visited[][]               Time O(mn)  Space O(mn)
 *  APPROACH 2 · FOUR SHRINKING BOUNDARIES (best)          Time O(mn)  Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Both visit every cell once. The boundary version needs no extra grid:
 *    the walls encode exactly the information visited[][] stored.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sim:    "I walk with directions right, down, left, up, turning when the next
 *             cell is outside or already visited: O(mn) time and space."
 *    Bounds: "I keep top, bottom, left, right. I walk the top row and move top
 *             down, the right column and move right in, then the bottom row and
 *             the left column only if the walls haven't crossed. Every cell once,
 *             O(1) extra space."
 *
 *  EDGE CASES   single row; single column; 1x1; non-square.
 * ============================================================================
 */

import java.util.*;

public class M01_SpiralMatrix {

    // APPROACH 1: direction simulation with a visited grid — O(mn) space
    static List<Integer> spiralSim(int[][] g) {
        int m = g.length, n = g[0].length;
        boolean[][] seen = new boolean[m][n];
        int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0};     // right, down, left, up
        List<Integer> out = new ArrayList<>();
        int r = 0, c = 0, d = 0;
        for (int k = 0; k < m * n; k++) {
            out.add(g[r][c]);
            seen[r][c] = true;
            int nr = r + dr[d], nc = c + dc[d];
            if (nr < 0 || nr >= m || nc < 0 || nc >= n || seen[nr][nc]) {
                d = (d + 1) % 4;                            // turn right
                nr = r + dr[d]; nc = c + dc[d];
            }
            r = nr; c = nc;
        }
        return out;
    }

    // APPROACH 2: four boundaries — O(1) extra space
    static List<Integer> spiralOrder(int[][] g) {
        List<Integer> out = new ArrayList<>();
        int top = 0, bottom = g.length - 1, left = 0, right = g[0].length - 1;
        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) out.add(g[top][c]);
            top++;
            for (int r = top; r <= bottom; r++) out.add(g[r][right]);
            right--;
            if (top <= bottom) {                            // a row is still left
                for (int c = right; c >= left; c--) out.add(g[bottom][c]);
                bottom--;
            }
            if (left <= right) {                            // a column is still left
                for (int r = bottom; r >= top; r--) out.add(g[r][left]);
                left++;
            }
        }
        return out;
    }

    public static void main(String[] args) {
        check("3x3", List.of(1, 2, 3, 6, 9, 8, 7, 4, 5), spiralOrder(new int[][]{{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}));
        check("3x4", List.of(1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7),
                spiralOrder(new int[][]{{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}}));
        check("single row", List.of(1, 2, 3), spiralOrder(new int[][]{{1, 2, 3}}));
        check("single column", List.of(1, 2, 3), spiralOrder(new int[][]{{1}, {2}, {3}}));
        Random r = new Random(4);
        for (int t = 0; t < 200; t++) {
            int m = 1 + r.nextInt(5), n = 1 + r.nextInt(5);
            int[][] g = new int[m][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(100);
            same(m + "x" + n, spiralSim(g), spiralOrder(g));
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
