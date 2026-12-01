/*
 * ============================================================================
 *  EASY 01 : ROTTING ORANGES                                  LeetCode #994
 *  https://leetcode.com/problems/rotting-oranges/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java E01_RottingOranges.java
 * ============================================================================
 *
 *  PROBLEM
 *    0 empty, 1 fresh, 2 rotten. Each minute, fresh oranges next to rotten ones rot. Minutes until
 *    no fresh orange remains, or -1 if impossible.
 *      [[2,1,1],[1,1,0],[0,1,1]] -> 4       [[2,1,1],[0,1,1],[1,0,1]] -> -1       [[0,2]] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    All rotten oranges spread SIMULTANEOUSLY -> start a BFS with all of them in the queue; each
 *    BFS level = one minute. Count fresh oranges; when BFS ends, any fresh left -> -1.
 *    Simulation brute: every minute scan the grid and rot the neighbours of rotten oranges (using a
 *    copy so new rot doesn't spread in the same minute).
 *
 *  APPROACH 1 · MINUTE-BY-MINUTE SIMULATION              Time O((RC)^2)
 *  APPROACH 2 · MULTI-SOURCE BFS (best)                  Time O(RC)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sim: "Repeat: scan, rot neighbours of rotten oranges in a copy, count minutes, until nothing
 *          changes."
 *    BFS: "Queue every rotten orange at time 0. Process level by level; each level rots the fresh
 *          neighbours. Track fresh count; minutes = levels that rotted something."
 *
 *  EDGE CASES   no fresh oranges -> 0; fresh but no rotten -> -1.
 * ============================================================================
 */

import java.util.*;

public class E01_RottingOranges {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int simulate(int[][] grid) {
        int R = grid.length, C = grid[0].length, minutes = 0;
        int[][] g = new int[R][]; for (int i = 0; i < R; i++) g[i] = grid[i].clone();
        while (true) {
            int[][] nx = new int[R][]; for (int i = 0; i < R; i++) nx[i] = g[i].clone();
            boolean changed = false;
            for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] == 2)
                for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && nx[a][b] == 1) { nx[a][b] = 2; changed = true; } }
            if (!changed) break;
            g = nx; minutes++;
        }
        for (int[] row : g) for (int x : row) if (x == 1) return -1;
        return minutes;
    }

    static int orangesRotting(int[][] grid) {
        int R = grid.length, C = grid[0].length, fresh = 0;
        int[][] g = new int[R][]; for (int i = 0; i < R; i++) g[i] = grid[i].clone();
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { if (g[r][c] == 2) q.add(new int[]{r, c}); else if (g[r][c] == 1) fresh++; }
        int minutes = 0;
        while (!q.isEmpty() && fresh > 0) {
            minutes++;
            for (int k = q.size(); k > 0; k--) {
                int[] p = q.poll();
                for (int[] d : D) {
                    int a = p[0] + d[0], b = p[1] + d[1];
                    if (a >= 0 && a < R && b >= 0 && b < C && g[a][b] == 1) { g[a][b] = 2; fresh--; q.add(new int[]{a, b}); }
                }
            }
        }
        return fresh == 0 ? minutes : -1;
    }

    public static void main(String[] args) {
        check("example 1", 4, orangesRotting(new int[][]{{2, 1, 1}, {1, 1, 0}, {0, 1, 1}}));
        check("example 2", -1, orangesRotting(new int[][]{{2, 1, 1}, {0, 1, 1}, {1, 0, 1}}));
        check("example 3", 0, orangesRotting(new int[][]{{0, 2}}));
        Random r = new Random(278);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) { int x = r.nextInt(6); row[j] = x == 0 ? 0 : x == 1 ? 2 : 1; }
            same("random", simulate(g), orangesRotting(g));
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
