/*
 * ============================================================================
 *  MEDIUM 02 : MAX AREA OF ISLAND                             LeetCode #695
 *  https://leetcode.com/problems/max-area-of-island/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java M02_MaxAreaOfIsland.java
 * ============================================================================
 *
 *  PROBLEM
 *    Largest island area (number of 1-cells, 4-connected); 0 if none.
 *
 *  HOW TO THINK ABOUT IT
 *    Number of Islands, but the DFS RETURNS the size: 1 + sizes of the 4 neighbour calls.
 *    Brute alternative: for every land cell, BFS its island from scratch (no global visited)
 *    and take the max -> O((RC)^2).
 *
 *  APPROACH 1 · BFS FROM EVERY LAND CELL, NO SHARING      Time O((RC)^2)
 *  APPROACH 2 · DFS RETURNING SIZE, GLOBAL MARKING (best) Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Measure the island around every land cell independently."
 *    DFS:   "Mark visited cells globally; each new island's DFS returns 1 + its neighbours' counts;
 *            track the maximum."
 *
 *  EDGE CASES   no land -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_MaxAreaOfIsland {

    static int brute(int[][] g) {
        int best = 0, R = g.length, C = g[0].length;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (g[r][c] == 0) continue;
            boolean[][] seen = new boolean[R][C]; seen[r][c] = true;
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c}); int size = 0;
            while (!q.isEmpty()) {
                int[] p = q.poll(); size++;
                int[][] nb = {{p[0] + 1, p[1]}, {p[0] - 1, p[1]}, {p[0], p[1] + 1}, {p[0], p[1] - 1}};
                for (int[] x : nb) if (x[0] >= 0 && x[0] < R && x[1] >= 0 && x[1] < C && g[x[0]][x[1]] == 1 && !seen[x[0]][x[1]]) { seen[x[0]][x[1]] = true; q.add(x); }
            }
            best = Math.max(best, size);
        }
        return best;
    }

    static int maxAreaOfIsland(int[][] grid) {
        boolean[][] seen = new boolean[grid.length][grid[0].length];
        int best = 0;
        for (int r = 0; r < grid.length; r++) for (int c = 0; c < grid[0].length; c++) best = Math.max(best, area(grid, r, c, seen));
        return best;
    }
    private static int area(int[][] g, int r, int c, boolean[][] seen) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] == 0 || seen[r][c]) return 0;
        seen[r][c] = true;
        return 1 + area(g, r + 1, c, seen) + area(g, r - 1, c, seen) + area(g, r, c + 1, seen) + area(g, r, c - 1, seen);
    }

    public static void main(String[] args) {
        int[][] ex = {{0,0,1,0,0,0,0,1,0,0,0,0,0},{0,0,0,0,0,0,0,1,1,1,0,0,0},{0,1,1,0,1,0,0,0,0,0,0,0,0},{0,1,0,0,1,1,0,0,1,0,1,0,0},{0,1,0,0,1,1,0,0,1,1,1,0,0},{0,0,0,0,0,0,0,0,0,0,1,0,0},{0,0,0,0,0,0,0,1,1,1,0,0,0},{0,0,0,0,0,0,0,1,1,0,0,0,0}};
        check("example 1", 6, maxAreaOfIsland(ex));
        check("example 2", 0, maxAreaOfIsland(new int[][]{{0, 0, 0, 0, 0, 0, 0, 0}}));
        Random r = new Random(245);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(7), C = 1 + r.nextInt(7);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(2);
            same("random", brute(g), maxAreaOfIsland(g));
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
