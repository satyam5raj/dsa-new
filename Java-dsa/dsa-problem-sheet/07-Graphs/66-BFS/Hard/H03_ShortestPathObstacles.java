/*
 * ============================================================================
 *  HARD 03 : SHORTEST PATH IN A GRID WITH OBSTACLES ELIMINATION   LeetCode #1293
 *  https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java H03_ShortestPathObstacles.java
 * ============================================================================
 *
 *  PROBLEM
 *    m x n grid of 0 (empty) / 1 (obstacle), m, n ≤ 40. Move 4-directionally; you may walk
 *    THROUGH at most k obstacles. Minimum steps from (0,0) to (m-1,n-1), or -1.
 *      [[0,0,0],[1,1,0],[0,0,0],[0,1,1],[0,0,0]], k 1 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Position alone isn't enough: reaching a cell with more eliminations left is better. State =
 *    (r, c, remaining k). BFS over states: R · C · (k+1) of them.
 *    Pruning: for each cell keep the MAX remaining k seen so far; a state that arrives with
 *    fewer-or-equal k (at a later or equal BFS level) can't do better -> skip.
 *    Shortcut: if k >= m + n - 3, a Manhattan path is always possible: answer m + n - 2.
 *
 *  APPROACH 1 · DFS OVER PATHS (tiny grids)              exponential
 *  APPROACH 2 · BFS ON (r, c, k) STATES (pattern)        Time O(R · C · K)
 *  APPROACH 3 · BFS + BEST-k PER CELL + MANHATTAN SHORTCUT   same bound, far fewer states
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    States: "The state is the cell plus how many walls I can still break. BFS over those states;
 *             stepping onto a 1 uses one elimination."
 *    Prune:  "If I've already reached a cell with at least as many eliminations left, the new state
 *             is dominated. And with enough eliminations the answer is just m + n − 2."
 *
 *  EDGE CASES   1x1 grid -> 0; k = 0 (plain BFS).
 * ============================================================================
 */

import java.util.*;

public class H03_ShortestPathObstacles {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int viaStates(int[][] grid, int k) {
        int R = grid.length, C = grid[0].length;
        boolean[][][] seen = new boolean[R][C][k + 1];
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0, k}); seen[0][0][k] = true;
        for (int steps = 0; !q.isEmpty(); steps++)
            for (int s = q.size(); s > 0; s--) {
                int[] p = q.poll();
                if (p[0] == R - 1 && p[1] == C - 1) return steps;
                for (int[] d : D) {
                    int r = p[0] + d[0], c = p[1] + d[1];
                    if (r < 0 || r >= R || c < 0 || c >= C) continue;
                    int left = p[2] - grid[r][c];
                    if (left >= 0 && !seen[r][c][left]) { seen[r][c][left] = true; q.add(new int[]{r, c, left}); }
                }
            }
        return -1;
    }

    static int shortestPath(int[][] grid, int k) {
        int R = grid.length, C = grid[0].length;
        if (k >= R + C - 3) return R + C - 2;                         // can bulldoze a Manhattan path
        int[][] bestLeft = new int[R][C];
        for (int[] row : bestLeft) Arrays.fill(row, -1);
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0, k}); bestLeft[0][0] = k;
        for (int steps = 0; !q.isEmpty(); steps++)
            for (int s = q.size(); s > 0; s--) {
                int[] p = q.poll();
                if (p[0] == R - 1 && p[1] == C - 1) return steps;
                for (int[] d : D) {
                    int r = p[0] + d[0], c = p[1] + d[1];
                    if (r < 0 || r >= R || c < 0 || c >= C) continue;
                    int left = p[2] - grid[r][c];
                    if (left > bestLeft[r][c]) { bestLeft[r][c] = left; q.add(new int[]{r, c, left}); }   // dominates earlier arrivals
                }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 6, shortestPath(new int[][]{{0, 0, 0}, {1, 1, 0}, {0, 0, 0}, {0, 1, 1}, {0, 0, 0}}, 1));
        check("example 2", -1, shortestPath(new int[][]{{0, 1, 1}, {1, 1, 1}, {1, 0, 0}}, 1));
        Random r = new Random(259);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(3) == 0 ? 1 : 0;
            g[0][0] = 0; g[R - 1][C - 1] = 0;
            int k = r.nextInt(4);
            same("random", viaStates(g, k), shortestPath(g, k));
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
