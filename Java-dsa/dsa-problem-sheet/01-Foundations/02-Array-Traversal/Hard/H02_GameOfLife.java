/*
 * ============================================================================
 *  HARD 02 : GAME OF LIFE                                     LeetCode #289
 *  https://leetcode.com/problems/game-of-life/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java H02_GameOfLife.java
 * ============================================================================
 *
 *  PROBLEM
 *    Board of 0 (dead) / 1 (live). Compute the next generation IN PLACE.
 *    All cells update SIMULTANEOUSLY, based on their 8 neighbours:
 *      live with < 2 live neighbours  -> dies       (under-population)
 *      live with 2 or 3               -> lives
 *      live with > 3                  -> dies       (over-population)
 *      dead with exactly 3            -> becomes live (reproduction)
 *
 *  HOW TO THINK ABOUT IT
 *    The trap: if you overwrite a cell, its neighbours later read the NEW value
 *    instead of the old one. Fix: keep both states in the same int using bits.
 *
 *        bit 0 = current state     bit 1 = next state
 *        00 dead→dead   01 live→dead   10 dead→live   11 live→live
 *
 *    Pass 1: read only bit 0 (cell & 1) to count neighbours, set bit 1.
 *    Pass 2: shift right by 1 so the next state becomes the current state.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy the board, read from the copy, write into the original.
 *    2. Say why naive in-place fails (simultaneous update).
 *    3. Encode two states per cell, then decode.
 *    4. Follow-ups: infinite board -> store only live cells in a HashSet.
 *
 *  APPROACH 1 · BRUTE FORCE — copy of the board           Time O(mn)  Space O(mn)
 *  APPROACH 2 · IN-PLACE 2-BIT ENCODING (best)            Time O(mn)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Same time, no copy. The int already has 31 unused bits; we borrow one to
 *    remember the future without losing the present.
 *
 *  DRY RUN   centre cell of  0 1 0 / 0 1 0 / 0 1 0  (vertical blinker)
 *    centre: live, neighbours = 2 -> stays live (bits 11)
 *    left/right of centre: dead, neighbours = 3 -> become live (bits 10)
 *    top/bottom: live, neighbours = 1 -> die (bits 01)
 *    after >> 1: horizontal blinker  0 0 0 / 1 1 1 / 0 0 0
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy:    "Updates are simultaneous, so I read neighbours from a copy and
 *              write the new state into the board: O(mn) time and space."
 *    In place:"To avoid the copy I store the next state in bit 1 while bit 0 keeps
 *              the current state. Neighbour counts read cell & 1, so they see the
 *              old value. A second pass shifts every cell right by one. O(mn)
 *              time, O(1) space."
 *
 *  EDGE CASES   1x1 board; edges and corners (fewer neighbours).
 * ============================================================================
 */

import java.util.*;

public class H02_GameOfLife {

    static final int[] DR = {-1, -1, -1, 0, 0, 1, 1, 1}, DC = {-1, 0, 1, -1, 1, -1, 0, 1};

    // APPROACH 1: copy the board — O(mn) extra space
    static void gameOfLifeCopy(int[][] b) {
        int m = b.length, n = b[0].length;
        int[][] old = new int[m][];
        for (int i = 0; i < m; i++) old[i] = b[i].clone();
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                int live = 0;
                for (int d = 0; d < 8; d++) {
                    int nr = r + DR[d], nc = c + DC[d];
                    if (nr >= 0 && nr < m && nc >= 0 && nc < n) live += old[nr][nc];
                }
                b[r][c] = (old[r][c] == 1 && (live == 2 || live == 3)) || (old[r][c] == 0 && live == 3) ? 1 : 0;
            }
    }

    // APPROACH 2: bit 0 = now, bit 1 = next — O(1) extra space
    static void gameOfLife(int[][] b) {
        int m = b.length, n = b[0].length;
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) {
                int live = 0;
                for (int d = 0; d < 8; d++) {
                    int nr = r + DR[d], nc = c + DC[d];
                    if (nr >= 0 && nr < m && nc >= 0 && nc < n) live += b[nr][nc] & 1;   // current state only
                }
                boolean alive = (b[r][c] & 1) == 1;
                if ((alive && (live == 2 || live == 3)) || (!alive && live == 3)) b[r][c] |= 2;  // next = live
            }
        for (int r = 0; r < m; r++)
            for (int c = 0; c < n; c++) b[r][c] >>= 1;                                  // next becomes now
    }

    public static void main(String[] args) {
        int[][] a = {{0, 1, 0}, {0, 0, 1}, {1, 1, 1}, {0, 0, 0}};
        gameOfLife(a);
        check("LeetCode example", new int[][]{{0, 0, 0}, {1, 0, 1}, {0, 1, 1}, {0, 1, 0}}, a);
        int[][] blinker = {{0, 1, 0}, {0, 1, 0}, {0, 1, 0}};
        gameOfLife(blinker);
        check("blinker", new int[][]{{0, 0, 0}, {1, 1, 1}, {0, 0, 0}}, blinker);
        int[][] block = {{1, 1}, {1, 1}};
        gameOfLife(block);
        check("block is stable", new int[][]{{1, 1}, {1, 1}}, block);
        Random r = new Random(8);
        for (int t = 0; t < 200; t++) {
            int m = 1 + r.nextInt(5), n = 1 + r.nextInt(5);
            int[][] g = new int[m][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(2);
            int[][] g1 = new int[m][], g2 = new int[m][];
            for (int i = 0; i < m; i++) { g1[i] = g[i].clone(); g2[i] = g[i].clone(); }
            gameOfLifeCopy(g1); gameOfLife(g2);
            same(m + "x" + n, g1, g2);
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
