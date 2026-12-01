/*
 * ============================================================================
 *  EASY 02 : ISLAND PERIMETER                                 LeetCode #463
 *  https://leetcode.com/problems/island-perimeter/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java E02_IslandPerimeter.java
 * ============================================================================
 *
 *  PROBLEM
 *    Grid with exactly one island (1s, 4-connected, no lakes). Return its perimeter.
 *      [[0,1,0,0],[1,1,1,0],[0,1,0,0],[1,1,0,0]] -> 16
 *
 *  HOW TO THINK ABOUT IT
 *    DFS view: walk the island; every step from a land cell into water OR off the grid is one
 *    unit of perimeter.
 *    Counting view: each land cell contributes 4 sides; each pair of adjacent land cells hides
 *    2 sides. perimeter = 4·land - 2·(shared edges). Count only right and down neighbours to
 *    count each shared edge once.
 *
 *  APPROACH 1 · DFS COUNTING WATER/BORDER STEPS          Time O(RC)  Space O(RC) stack
 *  APPROACH 2 · 4·land − 2·shared (best)                 Time O(RC)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS:   "Explore the island; each neighbour that is water or outside adds one edge."
 *    Count: "No traversal needed: four edges per land cell minus two for every land-land adjacency."
 *
 *  EDGE CASES   single cell (4); island touching the border.
 * ============================================================================
 */

import java.util.*;

public class E02_IslandPerimeter {

    static int viaDFS(int[][] grid) {
        boolean[][] seen = new boolean[grid.length][grid[0].length];
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) if (grid[r][c] == 1) return dfs(grid, r, c, seen);
        return 0;
    }
    private static int dfs(int[][] g, int r, int c, boolean[][] seen) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] == 0) return 1;   // crossed a boundary edge
        if (seen[r][c]) return 0;
        seen[r][c] = true;
        return dfs(g, r + 1, c, seen) + dfs(g, r - 1, c, seen) + dfs(g, r, c + 1, seen) + dfs(g, r, c - 1, seen);
    }

    static int islandPerimeter(int[][] grid) {
        int land = 0, shared = 0;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++) {
                if (grid[r][c] == 0) continue;
                land++;
                if (r + 1 < grid.length && grid[r + 1][c] == 1) shared++;
                if (c + 1 < grid[0].length && grid[r][c + 1] == 1) shared++;
            }
        return 4 * land - 2 * shared;
    }

    public static void main(String[] args) {
        check("example 1", 16, islandPerimeter(new int[][]{{0, 1, 0, 0}, {1, 1, 1, 0}, {0, 1, 0, 0}, {1, 1, 0, 0}}));
        check("example 2", 4, islandPerimeter(new int[][]{{1}}));
        check("example 3", 4, islandPerimeter(new int[][]{{1, 0}}));
        Random r = new Random(243);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C];
            int cr = r.nextInt(R), cc = r.nextInt(C); g[cr][cc] = 1;          // grow one connected island
            for (int k = r.nextInt(R * C); k > 0; k--) {
                int a = r.nextInt(R), b = r.nextInt(C);
                if (g[a][b] == 0 && ((a > 0 && g[a - 1][b] == 1) || (a + 1 < R && g[a + 1][b] == 1) || (b > 0 && g[a][b - 1] == 1) || (b + 1 < C && g[a][b + 1] == 1))) g[a][b] = 1;
            }
            same("random", viaDFS(g), islandPerimeter(g));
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
