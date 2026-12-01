/*
 * ============================================================================
 *  EASY 02 : LABYRINTH                                        CSES #1193
 *  https://cses.fi/problemset/task/1193
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java E02_Labyrinth.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    A grid map: '.' floor, '#' wall, 'A' start, 'B' end. Moves: U, D, L, R. Is there a path
 *    from A to B? If yes, output a SHORTEST one as a string of moves; otherwise "NO".
 *    (CSES grids are up to 1000 x 1000.)
 *      ########
 *      #.A#...#        -> "LDDRRRRRU" (length 9; any shortest path is accepted)
 *      #.##.#B#
 *      #......#
 *      ########
 *
 *  HOW TO THINK ABOUT IT
 *    Unweighted grid, shortest path -> BFS from A. To output the path, remember for every cell
 *    the MOVE used to enter it; from B walk backwards using those moves, then reverse.
 *    Brute: DFS exploring all simple paths, keeping the shortest -> exponential.
 *
 *  APPROACH 1 · DFS OVER ALL SIMPLE PATHS (tiny grids)   exponential
 *  APPROACH 2 · BFS + ENTRY-DIRECTION ARRAY (best)       Time O(RC)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Try every path without revisiting cells and keep the shortest."
 *    BFS: "BFS from A; when a cell is discovered, record which direction I came from. When B is
 *          reached, step back through those directions to rebuild the move string."
 *
 *  EDGE CASES   no path -> "NO"; A next to B.
 * ============================================================================
 */

import java.util.*;

public class E02_Labyrinth {

    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};
    static final char[] MV = {'U', 'D', 'L', 'R'};

    static int[] find(String[] g, char ch) { for (int r = 0; r < g.length; r++) { int c = g[r].indexOf(ch); if (c >= 0) return new int[]{r, c}; } return null; }

    static int bestLen;
    static int dfsShortest(String[] g) {
        int[] a = find(g, 'A');
        bestLen = Integer.MAX_VALUE;
        dfs(g, a[0], a[1], 0, new boolean[g.length][g[0].length()]);
        return bestLen == Integer.MAX_VALUE ? -1 : bestLen;
    }
    private static void dfs(String[] g, int r, int c, int len, boolean[][] seen) {
        if (len >= bestLen) return;
        if (g[r].charAt(c) == 'B') { bestLen = len; return; }
        seen[r][c] = true;
        for (int d = 0; d < 4; d++) {
            int a = r + DR[d], b = c + DC[d];
            if (a >= 0 && a < g.length && b >= 0 && b < g[0].length() && g[a].charAt(b) != '#' && !seen[a][b]) dfs(g, a, b, len + 1, seen);
        }
        seen[r][c] = false;
    }

    static String labyrinth(String[] grid) {
        int R = grid.length, C = grid[0].length();
        int[] a = find(grid, 'A');
        int[][] came = new int[R][C];
        for (int[] row : came) Arrays.fill(row, -1);
        came[a[0]][a[1]] = 4;                                         // start marker
        Deque<int[]> q = new ArrayDeque<>(); q.add(a);
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (grid[p[0]].charAt(p[1]) == 'B') {
                StringBuilder sb = new StringBuilder();
                for (int r = p[0], c = p[1]; came[r][c] != 4; ) { int d = came[r][c]; sb.append(MV[d]); r -= DR[d]; c -= DC[d]; }
                return sb.reverse().toString();
            }
            for (int d = 0; d < 4; d++) {
                int r = p[0] + DR[d], c = p[1] + DC[d];
                if (r >= 0 && r < R && c >= 0 && c < C && grid[r].charAt(c) != '#' && came[r][c] == -1) { came[r][c] = d; q.add(new int[]{r, c}); }
            }
        }
        return "NO";
    }

    static boolean validPath(String[] g, String moves) {
        int[] p = find(g, 'A');
        for (char m : moves.toCharArray()) {
            int d = new String(MV).indexOf(m);
            p[0] += DR[d]; p[1] += DC[d];
            if (p[0] < 0 || p[0] >= g.length || p[1] < 0 || p[1] >= g[0].length() || g[p[0]].charAt(p[1]) == '#') return false;
        }
        return g[p[0]].charAt(p[1]) == 'B';
    }

    public static void main(String[] args) {
        String[] ex = {"########", "#.A#...#", "#.##.#B#", "#......#", "########"};
        String ans = labyrinth(ex);
        check("example length", 9, ans.length());
        check("example valid", true, validPath(ex, ans));
        check("no path", "NO", labyrinth(new String[]{"A#B"}));
        Random r = new Random(252);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 2 + r.nextInt(5);
            char[][] g = new char[R][C];
            for (char[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(4) == 0 ? '#' : '.';
            int a = r.nextInt(R * C), b; do b = r.nextInt(R * C); while (b == a);
            g[a / C][a % C] = 'A'; g[b / C][b % C] = 'B';
            String[] grid = new String[R]; for (int i = 0; i < R; i++) grid[i] = new String(g[i]);
            int want = dfsShortest(grid);
            String got = labyrinth(grid);
            same("reachable", want >= 0, !got.equals("NO"));
            if (want >= 0) { same("shortest", want, got.length()); same("valid", true, validPath(grid, got)); }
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
