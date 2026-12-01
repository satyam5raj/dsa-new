/*
 * ============================================================================
 *  HARD 03 : MAXIMAL RECTANGLE                                LeetCode #85
 *  https://leetcode.com/problems/maximal-rectangle/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java H03_MaximalRectangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary matrix of '0'/'1'. Return the area of the largest rectangle of only 1s.
 *      ["10100","10111","11111","10010"] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Treat each row as the GROUND of a histogram: heights[c] = number of
 *    consecutive 1s ending at this row in column c. Then the best rectangle whose
 *    bottom edge is this row is LC 84 on heights.
 *
 *      row 0: 1 0 1 0 0   heights 1 0 1 0 0
 *      row 1: 1 0 1 1 1   heights 2 0 2 1 1
 *      row 2: 1 1 1 1 1   heights 3 1 3 2 2   -> histogram max = 6 (height 2 × width 3)
 *      row 3: 1 0 0 1 0   heights 4 0 0 3 0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every top-left and bottom-right corner, check all ones with a 2D
 *       prefix sum -> O(r^2 c^2).
 *    2. Better brute: for each cell, extend up keeping the minimum width of 1s to the
 *       left -> O(r^2 c).
 *    3. Histogram per row + monotonic stack -> O(r·c).
 *
 *  APPROACH 1 · BRUTE FORCE — all rectangles + 2D prefix       Time O(r^2 c^2)  Space O(rc)
 *  APPROACH 2 · WIDTH-OF-ONES, EXTEND UPWARD                   Time O(r^2 c)    Space O(rc)
 *  APPROACH 3 · ROW HISTOGRAMS + LARGEST RECTANGLE (best)      Time O(r·c)      Space O(c)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every rectangle has a bottom row; for that row the problem is a 1D histogram,
 *    which the stack solves in linear time. Heights update in O(c) per row.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every rectangle with a prefix-sum count of ones: O(r²c²)."
 *    Width: "For each cell I know how many 1s extend left; going up I take the minimum
 *            width and multiply by height: O(r²c)."
 *    Best:  "For each row, heights[c] counts consecutive 1s above and including it. The
 *            largest rectangle with this row as its base is the largest rectangle in that
 *            histogram, solved with a monotonic stack. O(r·c) total."
 *
 *  EDGE CASES   all zeros -> 0; one row; one column.
 * ============================================================================
 */

import java.util.*;

public class H03_MaximalRectangle {

    static int maximalBrute(char[][] m) {
        int R = m.length, C = m[0].length, best = 0;
        int[][] P = new int[R + 1][C + 1];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) P[r + 1][c + 1] = (m[r][c] - '0') + P[r][c + 1] + P[r + 1][c] - P[r][c];
        for (int r1 = 0; r1 < R; r1++)
            for (int c1 = 0; c1 < C; c1++)
                for (int r2 = r1; r2 < R; r2++)
                    for (int c2 = c1; c2 < C; c2++) {
                        int area = (r2 - r1 + 1) * (c2 - c1 + 1);
                        if (P[r2 + 1][c2 + 1] - P[r1][c2 + 1] - P[r2 + 1][c1] + P[r1][c1] == area) best = Math.max(best, area);
                    }
        return best;
    }

    static int maximalWidth(char[][] m) {
        int R = m.length, C = m[0].length, best = 0;
        int[][] w = new int[R][C];                                   // consecutive 1s ending at (r,c) going left
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) w[r][c] = m[r][c] == '1' ? (c > 0 ? w[r][c - 1] : 0) + 1 : 0;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                int minW = Integer.MAX_VALUE;
                for (int up = r; up >= 0 && w[up][c] > 0; up--) {
                    minW = Math.min(minW, w[up][c]);
                    best = Math.max(best, minW * (r - up + 1));
                }
            }
        return best;
    }

    static int maximalRectangle(char[][] m) {
        int C = m[0].length, best = 0;
        int[] h = new int[C];
        for (char[] row : m) {
            for (int c = 0; c < C; c++) h[c] = row[c] == '1' ? h[c] + 1 : 0;   // grow or reset the column
            best = Math.max(best, largest(h));
        }
        return best;
    }
    private static int largest(int[] h) {                            // LC 84, one pass
        int n = h.length, best = 0, top = 0;
        int[] st = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : h[i];
            while (top > 0 && h[st[top - 1]] >= cur) {
                int height = h[st[--top]], left = top == 0 ? -1 : st[top - 1];
                best = Math.max(best, height * (i - left - 1));
            }
            st[top++] = i;
        }
        return best;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("LeetCode example", 6, maximalRectangle(grid("10100", "10111", "11111", "10010")));
        check("[\"0\"]", 0, maximalRectangle(grid("0")));
        check("[\"1\"]", 1, maximalRectangle(grid("1")));
        Random r = new Random(10);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "011");
            char[][] g = grid(rows);
            int want = maximalBrute(g);
            same("width", want, maximalWidth(g));
            same("histogram " + Arrays.toString(rows), want, maximalRectangle(g));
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
