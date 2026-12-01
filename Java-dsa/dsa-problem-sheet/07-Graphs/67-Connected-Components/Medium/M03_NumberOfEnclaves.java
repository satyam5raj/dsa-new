/*
 * ============================================================================
 *  MEDIUM 03 : NUMBER OF ENCLAVES                             LeetCode #1020
 *  https://leetcode.com/problems/number-of-enclaves/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java M03_NumberOfEnclaves.java
 * ============================================================================
 *
 *  PROBLEM
 *    1 = land, 0 = sea. Count land CELLS from which you can't walk off the grid (4-directional
 *    moves on land).
 *      [[0,0,0,0],[1,0,1,0],[0,1,1,0],[0,0,0,0]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: for each land cell, BFS to see if it reaches the border -> O((RC)^2).
 *    Flip it: land connected to the border can escape. Flood from every border land cell
 *    (multi-source BFS), then count land cells NOT reached.
 *
 *  APPROACH 1 · BFS FROM EACH LAND CELL                  Time O((RC)^2)
 *  APPROACH 2 · FLOOD FROM THE BORDER, COUNT THE REST    Time O(RC)  (best)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Test every land cell for an escape route."
 *    Flood: "Put all border land cells in a queue and flood inward; anything left unvisited is
 *            trapped — count it."
 *
 *  EDGE CASES   all land touches the border -> 0.
 * ============================================================================
 */

import java.util.*;

public class M03_NumberOfEnclaves {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int brute(int[][] g) {
        int R = g.length, C = g[0].length, count = 0;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (g[r][c] == 0) continue;
            boolean[][] seen = new boolean[R][C]; seen[r][c] = true; boolean escapes = false;
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c});
            while (!q.isEmpty() && !escapes) {
                int[] p = q.poll();
                if (p[0] == 0 || p[0] == R - 1 || p[1] == 0 || p[1] == C - 1) escapes = true;
                for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); } }
            }
            if (!escapes) count++;
        }
        return count;
    }

    static int numEnclaves(int[][] grid) {
        int R = grid.length, C = grid[0].length;
        boolean[][] seen = new boolean[R][C];
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++)
            if ((r == 0 || r == R - 1 || c == 0 || c == C - 1) && grid[r][c] == 1) { seen[r][c] = true; q.add(new int[]{r, c}); }
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && grid[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); } }
        }
        int count = 0;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (grid[r][c] == 1 && !seen[r][c]) count++;
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, numEnclaves(new int[][]{{0, 0, 0, 0}, {1, 0, 1, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}}));
        check("example 2", 0, numEnclaves(new int[][]{{0, 1, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 0, 0}}));
        Random r = new Random(265);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(7), C = 1 + r.nextInt(7);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(2);
            same("random", brute(g), numEnclaves(g));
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
