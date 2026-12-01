/*
 * ============================================================================
 *  MEDIUM 03 : GAME OF LIFE  (revisited as in-place marking)  LeetCode #289
 *  https://leetcode.com/problems/game-of-life/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java M03_GameOfLife.java
 *  Full write-up with dry run: 01-Foundations/02-Array-Traversal/Hard/H02_GameOfLife.java
 * ============================================================================
 *
 *  WHY IT'S AN IN-PLACE MARKING PROBLEM
 *    Every cell must update using its neighbours' OLD values, so the new value has to
 *    live somewhere without destroying the old one. The int has 31 spare bits:
 *        bit 0 = current state, bit 1 = next state
 *    Read neighbours with (cell & 1), write the future with (cell |= 2), finish with
 *    cell >>= 1.
 *
 *  APPROACH 1 · BRUTE FORCE — copy the board              Time O(mn)  Space O(mn)
 *  APPROACH 2 · TWO-BIT STATE ENCODING (best)             Time O(mn)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Updates are simultaneous, so I can't overwrite cells. Instead I keep the current
 *     state in bit 0 and write the next state into bit 1; neighbour counts mask with & 1,
 *     so they only see current states. A final pass shifts every cell right by one."
 *
 *  EDGE CASES   borders/corners; 1x1 board.
 * ============================================================================
 */

import java.util.*;

public class M03_GameOfLife {

    static final int[] DR = {-1, -1, -1, 0, 0, 1, 1, 1}, DC = {-1, 0, 1, -1, 1, -1, 0, 1};

    static int liveAround(int[][] b, int r, int c, boolean masked) {
        int live = 0;
        for (int d = 0; d < 8; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nr < b.length && nc >= 0 && nc < b[0].length) live += masked ? b[nr][nc] & 1 : b[nr][nc];
        }
        return live;
    }

    static void gameOfLifeCopy(int[][] b) {
        int[][] old = new int[b.length][];
        for (int i = 0; i < b.length; i++) old[i] = b[i].clone();
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++) {
                int live = liveAround(old, r, c, false);
                b[r][c] = (live == 3 || (old[r][c] == 1 && live == 2)) ? 1 : 0;
            }
    }

    static void gameOfLife(int[][] b) {
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++) {
                int live = liveAround(b, r, c, true);
                if (live == 3 || ((b[r][c] & 1) == 1 && live == 2)) b[r][c] |= 2;   // next state in bit 1
            }
        for (int[] row : b) for (int c = 0; c < row.length; c++) row[c] >>= 1;
    }

    public static void main(String[] args) {
        int[][] a = {{0, 1, 0}, {0, 0, 1}, {1, 1, 1}, {0, 0, 0}};
        gameOfLife(a);
        check("LeetCode example", new int[][]{{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 1, 0}}, a);
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(2);
            int[][] g1 = new int[R][], g2 = new int[R][];
            for (int i = 0; i < R; i++) { g1[i] = g[i].clone(); g2[i] = g[i].clone(); }
            gameOfLifeCopy(g1); gameOfLife(g2);
            same(R + "x" + C, g1, g2);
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
