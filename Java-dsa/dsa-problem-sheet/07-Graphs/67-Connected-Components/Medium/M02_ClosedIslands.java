/*
 * ============================================================================
 *  MEDIUM 02 : NUMBER OF CLOSED ISLANDS                       LeetCode #1254
 *  https://leetcode.com/problems/number-of-closed-islands/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java M02_ClosedIslands.java
 * ============================================================================
 *
 *  PROBLEM
 *    0 = land, 1 = water (note: reversed!). A closed island is a land component that does NOT
 *    touch the grid border. Count them.
 *      [[1,1,1,1,1,1,1,0],[1,0,0,0,0,1,1,0],[1,0,1,0,1,1,1,0],[1,0,0,0,0,1,0,1],[1,1,1,1,1,1,1,0]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    (a) For each land component, DFS it and record whether any cell is on the border; count
 *        those that never touch it. Careful: keep exploring the WHOLE component even after
 *        seeing the border (don't short-circuit), or leftover cells get counted later.
 *    (b) First sink every land component touching the border (DFS from border land cells), then
 *        every remaining component is closed: plain island counting.
 *
 *  APPROACH 1 · DFS EACH COMPONENT, TRACK BORDER TOUCH   Time O(RC)
 *  APPROACH 2 · SINK BORDER ISLANDS, THEN COUNT (best)   Time O(RC)  simpler to get right
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Track: "DFS returns whether the component is closed; it must AND the results of all four
 *            directions without short-circuiting so the entire component is marked."
 *    Sink:  "Flood all land connected to the border first; whatever land remains forms closed
 *            islands, so I count components as usual."
 *
 *  EDGE CASES   grids of 1–2 rows/cols (no closed islands possible).
 * ============================================================================
 */

import java.util.*;

public class M02_ClosedIslands {

    static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    static int viaTrack(int[][] grid) {
        int[][] g = copy(grid); int count = 0;
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) if (g[r][c] == 0 && closed(g, r, c)) count++;
        return count;
    }
    private static boolean closed(int[][] g, int r, int c) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length) return false;   // walked off the grid
        if (g[r][c] != 0) return true;
        g[r][c] = 2;
        boolean a = closed(g, r + 1, c), b = closed(g, r - 1, c), d = closed(g, r, c + 1), e = closed(g, r, c - 1);   // no short-circuit
        return a && b && d && e;
    }

    static int closedIsland(int[][] grid) {
        int[][] g = copy(grid);
        int R = g.length, C = g[0].length;
        for (int r = 0; r < R; r++) { sink(g, r, 0); sink(g, r, C - 1); }
        for (int c = 0; c < C; c++) { sink(g, 0, c); sink(g, R - 1, c); }
        int count = 0;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] == 0) { count++; sink(g, r, c); }
        return count;
    }
    private static void sink(int[][] g, int r, int c) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] != 0) return;
        g[r][c] = 1;
        sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
    }

    public static void main(String[] args) {
        check("example 1", 2, closedIsland(new int[][]{{1,1,1,1,1,1,1,0},{1,0,0,0,0,1,1,0},{1,0,1,0,1,1,1,0},{1,0,0,0,0,1,0,1},{1,1,1,1,1,1,1,0}}));
        check("example 2", 1, closedIsland(new int[][]{{0,0,1,0,0},{0,1,0,1,0},{0,1,1,1,0}}));
        check("example 3", 2, closedIsland(new int[][]{{1,1,1,1,1,1,1},{1,0,0,0,0,0,1},{1,0,1,1,1,0,1},{1,0,1,0,1,0,1},{1,0,1,1,1,0,1},{1,0,0,0,0,0,1},{1,1,1,1,1,1,1}}));
        Random r = new Random(264);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(7), C = 1 + r.nextInt(7);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(2);
            same("random", viaTrack(g), closedIsland(g));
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
