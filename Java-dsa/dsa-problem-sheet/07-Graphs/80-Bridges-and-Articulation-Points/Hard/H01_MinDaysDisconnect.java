/*
 * ============================================================================
 *  HARD 01 : MINIMUM NUMBER OF DAYS TO DISCONNECT ISLAND      LeetCode #1568
 *  https://leetcode.com/problems/minimum-number-of-days-to-disconnect-island/
 *  Stage 7 · Pattern 80 · Bridges and Articulation Points
 *  Run:  java H01_MinDaysDisconnect.java
 * ============================================================================
 *
 *  PROBLEM
 *    Grid (≤ 30 x 30) of 1 land / 0 water. The grid is "connected" if it has EXACTLY one island.
 *    Each day you can turn one land cell into water. Minimum days to make it disconnected (0 or ≥ 2
 *    islands).
 *      [[0,1,1,0],[0,1,1,0],[0,0,0,0]] -> 2        [[1,1]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Key fact: the answer is at most 2. Take the island's top-left-most land cell: it has at most
 *    2 land neighbours (up and left are water/border) — removing those 2 isolates it (or empties the
 *    grid). So:
 *      0: already not exactly one island
 *      1: some single land cell is an ARTICULATION POINT of the land graph (or removing it leaves 0
 *         islands, i.e. there is exactly one land cell)
 *      2: otherwise
 *    Brute for "1": remove each land cell and count islands -> O((RC)^2) = 810 000 · ... fine for 30x30.
 *    Optimal: one Tarjan pass on the land graph -> O(RC).
 *
 *  APPROACH 1 · TRY EVERY SINGLE REMOVAL (and pairs, for testing)   Time O((RC)^2)
 *  APPROACH 2 · ANSWER ≤ 2 + TARJAN ARTICULATION CHECK (best)       Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "If it's not one island, 0. Else try removing each land cell; if any split works, 1. Else 2,
 *            because a corner cell of the island has at most two land neighbours."
 *    Tarjan:"The 'remove one cell' check is exactly 'is there a cut vertex in the land graph', which one
 *            DFS answers."
 *
 *  EDGE CASES   single land cell -> 1; two land cells -> 2; no land -> 0.
 * ============================================================================
 */

import java.util.*;

public class H01_MinDaysDisconnect {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int islands(int[][] g) {
        int R = g.length, C = g[0].length, c = 0; boolean[][] seen = new boolean[R][C];
        for (int r = 0; r < R; r++) for (int k = 0; k < C; k++) {
            if (g[r][k] == 0 || seen[r][k]) continue; c++;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, k}); seen[r][k] = true;
            while (!st.isEmpty()) { int[] p = st.pop(); for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; st.push(new int[]{a, b}); } } }
        }
        return c;
    }

    static int brute(int[][] grid) {                                   // try 0, then all singles, then all pairs
        int[][] g = new int[grid.length][]; for (int i = 0; i < g.length; i++) g[i] = grid[i].clone();
        if (islands(g) != 1) return 0;
        List<int[]> land = new ArrayList<>();
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) if (g[r][c] == 1) land.add(new int[]{r, c});
        for (int[] x : land) { g[x[0]][x[1]] = 0; if (islands(g) != 1) return 1; g[x[0]][x[1]] = 1; }
        for (int i = 0; i < land.size(); i++) for (int j = i + 1; j < land.size(); j++) {
            int[] a = land.get(i), b = land.get(j); g[a[0]][a[1]] = 0; g[b[0]][b[1]] = 0;
            boolean split = islands(g) != 1; g[a[0]][a[1]] = 1; g[b[0]][b[1]] = 1;
            if (split) return 2;
        }
        return 3;                                                     // never happens
    }

    static int timer; static int[][] disc, low; static boolean hasCut;
    static int minDays(int[][] grid) {
        if (islands(grid) != 1) return 0;
        int R = grid.length, C = grid[0].length, landCount = 0;
        int sr = -1, sc = -1;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (grid[r][c] == 1) { landCount++; sr = r; sc = c; }
        if (landCount == 1) return 1;                                  // removing it leaves zero islands
        disc = new int[R][C]; low = new int[R][C];
        for (int[] row : disc) Arrays.fill(row, -1);
        timer = 0; hasCut = false;
        dfs(grid, sr, sc, -1, -1);
        return hasCut ? 1 : 2;
    }
    private static void dfs(int[][] g, int r, int c, int pr, int pc) {
        disc[r][c] = low[r][c] = timer++;
        int children = 0;
        for (int[] d : D) {
            int a = r + d[0], b = c + d[1];
            if (a < 0 || a >= g.length || b < 0 || b >= g[0].length || g[a][b] == 0 || (a == pr && b == pc)) continue;
            if (disc[a][b] == -1) {
                children++;
                dfs(g, a, b, r, c);
                low[r][c] = Math.min(low[r][c], low[a][b]);
                if (pr != -1 && low[a][b] >= disc[r][c]) hasCut = true;
            } else low[r][c] = Math.min(low[r][c], disc[a][b]);
        }
        if (pr == -1 && children >= 2) hasCut = true;
    }

    public static void main(String[] args) {
        check("example 1", 2, minDays(new int[][]{{0, 1, 1, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}}));
        check("example 2", 2, minDays(new int[][]{{1, 1}}));
        check("single cell", 1, minDays(new int[][]{{1}}));
        check("bridge cell", 1, minDays(new int[][]{{1, 1, 1}}));
        Random r = new Random(346);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] g = new int[R][C]; for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(3) == 0 ? 0 : 1;
            same("random", brute(g), minDays(g));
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
