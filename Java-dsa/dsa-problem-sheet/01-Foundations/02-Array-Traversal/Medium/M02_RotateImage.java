/*
 * ============================================================================
 *  MEDIUM 02 : ROTATE IMAGE                                   LeetCode #48
 *  https://leetcode.com/problems/rotate-image/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java M02_RotateImage.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rotate an n x n matrix 90° clockwise IN PLACE.
 *      1 2 3        7 4 1
 *      4 5 6   ->   8 5 2
 *      7 8 9        9 6 3
 *
 *  HOW TO THINK ABOUT IT
 *    Where does cell (r, c) go?  new[c][n-1-r] = old[r][c].
 *    That move = TRANSPOSE (swap across the main diagonal) + REVERSE each row:
 *
 *      1 2 3   transpose   1 4 7   reverse rows   7 4 1
 *      4 5 6   ────────►   2 5 8   ───────────►   8 5 2
 *      7 8 9               3 6 9                  9 6 3
 *
 *    Alternative view: four cells form a cycle and rotate together:
 *      top-left → top-right → bottom-right → bottom-left → top-left
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: build a new matrix with new[c][n-1-r] = old[r][c], copy back.
 *       Breaks the "in place" rule, O(n^2) extra space.
 *    2. Write the index mapping, then decompose it into transpose + reverse.
 *    3. Mention the 4-way swap as the one-pass alternative.
 *
 *  APPROACH 1 · BRUTE FORCE — copy into a new matrix      Time O(n^2)  Space O(n^2)
 *  APPROACH 2 · TRANSPOSE + REVERSE ROWS (best, simplest) Time O(n^2)  Space O(1)
 *  APPROACH 3 · LAYER-BY-LAYER 4-WAY CYCLE                Time O(n^2)  Space O(1)
 *       touches each cell exactly once (approach 2 touches each twice)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every approach must move all n^2 cells, so time is the same. The win is
 *    memory: O(n^2) → O(1). Composing simple in-place operations is a reusable
 *    trick (counter-clockwise = transpose + reverse COLUMNS).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:      "Cell (r,c) moves to (c, n-1-r). Easy with a second matrix, but
 *                that's O(n^2) extra space."
 *    Transpose: "A clockwise rotation equals transpose then reverse each row,
 *                both in place: O(n^2) time, O(1) space."
 *    Cycle:     "Or rotate four cells at a time, layer by layer, saving one in a
 *                temp: every cell is moved exactly once."
 *
 *  EDGE CASES   n = 1; n = 2; odd n (centre cell stays put).
 * ============================================================================
 */

import java.util.*;

public class M02_RotateImage {

    // APPROACH 1: copy — O(n^2) extra space
    static void rotateCopy(int[][] m) {
        int n = m.length;
        int[][] out = new int[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) out[c][n - 1 - r] = m[r][c];
        for (int r = 0; r < n; r++) m[r] = out[r];
    }

    // APPROACH 2: transpose, then reverse every row — O(1) space
    static void rotate(int[][] m) {
        int n = m.length;
        for (int r = 0; r < n; r++)
            for (int c = r + 1; c < n; c++) {               // upper triangle only
                int t = m[r][c]; m[r][c] = m[c][r]; m[c][r] = t;
            }
        for (int[] row : m)
            for (int L = 0, R = n - 1; L < R; L++, R--) {
                int t = row[L]; row[L] = row[R]; row[R] = t;
            }
    }

    // APPROACH 3: 4-way cycle per layer
    static void rotateCycle(int[][] m) {
        int n = m.length;
        for (int layer = 0; layer < n / 2; layer++) {
            int first = layer, last = n - 1 - layer;
            for (int i = first; i < last; i++) {
                int off = i - first;
                int top = m[first][i];
                m[first][i] = m[last - off][first];          // left   -> top
                m[last - off][first] = m[last][last - off];  // bottom -> left
                m[last][last - off] = m[i][last];            // right  -> bottom
                m[i][last] = top;                            // top    -> right
            }
        }
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        rotate(a);
        check("3x3", new int[][]{{7, 4, 1}, {8, 5, 2}, {9, 6, 3}}, a);
        int[][] b = {{5, 1, 9, 11}, {2, 4, 8, 10}, {13, 3, 6, 7}, {15, 14, 12, 16}};
        rotateCycle(b);
        check("4x4 cycle", new int[][]{{15, 13, 2, 5}, {14, 3, 4, 1}, {12, 6, 8, 9}, {16, 7, 10, 11}}, b);
        int[][] c = {{1}};
        rotate(c);
        check("1x1", new int[][]{{1}}, c);
        Random r = new Random(5);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(50);
            int[][] g1 = deep(g), g2 = deep(g), g3 = deep(g);
            rotateCopy(g1); rotate(g2); rotateCycle(g3);
            same("transpose n=" + n, g1, g2);
            same("cycle n=" + n, g1, g3);
        }
        summary();
    }
    static int[][] deep(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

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
