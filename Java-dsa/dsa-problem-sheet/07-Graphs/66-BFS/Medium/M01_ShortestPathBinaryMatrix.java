/*
 * ============================================================================
 *  MEDIUM 01 : SHORTEST PATH IN BINARY MATRIX                 LeetCode #1091
 *  https://leetcode.com/problems/shortest-path-in-binary-matrix/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java M01_ShortestPathBinaryMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid of 0 (open) / 1 (blocked). Shortest path from top-left to bottom-right moving in
 *    8 directions through 0-cells; length counts CELLS. -1 if impossible.
 *      [[0,1],[1,0]] -> 2        [[0,0,0],[1,1,0],[1,1,0]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Unweighted moves -> BFS from (0,0) with 8 neighbours; distance starts at 1. Check the start
 *    and end cells are 0 first. Mark visited when enqueuing (write 1 into a copy of the grid).
 *
 *  APPROACH 1 · DFS OVER ALL PATHS (tiny grids)          exponential
 *  APPROACH 2 · BFS, 8 DIRECTIONS (best)                 Time O(n^2)  Space O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Explore all paths and keep the shortest — exponential."
 *    BFS: "Each step costs 1, so BFS levels are path lengths. Enqueue all 8 open neighbours, mark them
 *          on enqueue, and return the level when the corner is popped."
 *
 *  EDGE CASES   blocked start or end -> -1; 1x1 open grid -> 1.
 * ============================================================================
 */

import java.util.*;

public class M01_ShortestPathBinaryMatrix {

    static int best;
    static int brute(int[][] g) {
        int n = g.length;
        if (g[0][0] == 1 || g[n - 1][n - 1] == 1) return -1;
        best = Integer.MAX_VALUE;
        dfs(g, 0, 0, 1, new boolean[n][n]);
        return best == Integer.MAX_VALUE ? -1 : best;
    }
    private static void dfs(int[][] g, int r, int c, int len, boolean[][] seen) {
        int n = g.length;
        if (len >= best) return;
        if (r == n - 1 && c == n - 1) { best = len; return; }
        seen[r][c] = true;
        for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
            int a = r + dr, b = c + dc;
            if ((dr != 0 || dc != 0) && a >= 0 && a < n && b >= 0 && b < n && g[a][b] == 0 && !seen[a][b]) dfs(g, a, b, len + 1, seen);
        }
        seen[r][c] = false;
    }

    static int shortestPathBinaryMatrix(int[][] grid) {
        int n = grid.length;
        if (grid[0][0] == 1 || grid[n - 1][n - 1] == 1) return -1;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); seen[0][0] = true;
        for (int dist = 1; !q.isEmpty(); dist++)
            for (int k = q.size(); k > 0; k--) {
                int[] p = q.poll();
                if (p[0] == n - 1 && p[1] == n - 1) return dist;
                for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) {
                    int a = p[0] + dr, b = p[1] + dc;
                    if (a >= 0 && a < n && b >= 0 && b < n && grid[a][b] == 0 && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); }
                }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 2, shortestPathBinaryMatrix(new int[][]{{0, 1}, {1, 0}}));
        check("example 2", 4, shortestPathBinaryMatrix(new int[][]{{0, 0, 0}, {1, 1, 0}, {1, 1, 0}}));
        check("example 3", -1, shortestPathBinaryMatrix(new int[][]{{1, 0, 0}, {1, 1, 0}, {1, 1, 0}}));
        Random r = new Random(253);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(4);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(3) == 0 ? 1 : 0;
            same("random", brute(g), shortestPathBinaryMatrix(g));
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
