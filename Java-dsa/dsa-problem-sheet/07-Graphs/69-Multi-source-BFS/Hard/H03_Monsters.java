/*
 * ============================================================================
 *  HARD 03 : MONSTERS                                         CSES #1194
 *  https://cses.fi/problemset/task/1194
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java H03_Monsters.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    Grid: '.' floor, '#' wall, 'A' you, 'M' monsters. You must reach ANY border cell. Every step,
 *    you and all monsters move (monsters move optimally to catch you). You're safe only if you
 *    reach each cell STRICTLY before any monster could. Output a move string (U/D/L/R) to a border
 *    cell, or "NO".
 *
 *  HOW TO THINK ABOUT IT
 *    Monsters' earliest arrival times: multi-source BFS from all 'M' -> mt[cell].
 *    Then BFS for the player from A, entering a cell only if step + 1 < mt[cell] (strictly
 *    earlier). The first border cell reached gives the path (store entry directions). If A is on
 *    the border already: "" (YES with 0 moves).
 *    Why monsters "optimal" = BFS time: if a monster can reach a cell no later than you, it can
 *    wait there; if you are strictly earlier everywhere along your path, no monster can intercept.
 *
 *  APPROACH 1 · SIMULATE MONSTER CHASE + DFS (tiny grids)   exponential
 *  APPROACH 2 · MONSTER MULTI-SOURCE BFS + PLAYER BFS (best) Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "First a BFS from all monsters gives the earliest time any monster can stand on each cell. Then
 *     I BFS from my start, only stepping into cells I reach strictly earlier than every monster. The
 *     first border cell I reach is an escape; I rebuild the moves from stored directions."
 *
 *  EDGE CASES   start on the border; no monsters; monsters adjacent to the only exit.
 * ============================================================================
 */

import java.util.*;

public class H03_Monsters {

    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};
    static final char[] MV = {'U', 'D', 'L', 'R'};

    static int[][] monsterTimes(String[] g) {
        int R = g.length, C = g[0].length();
        int[][] mt = new int[R][C]; for (int[] row : mt) Arrays.fill(row, Integer.MAX_VALUE);
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r].charAt(c) == 'M') { mt[r][c] = 0; q.add(new int[]{r, c}); }
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int d = 0; d < 4; d++) { int a = p[0] + DR[d], b = p[1] + DC[d]; if (a >= 0 && a < R && b >= 0 && b < C && g[a].charAt(b) != '#' && mt[a][b] == Integer.MAX_VALUE) { mt[a][b] = mt[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
        }
        return mt;
    }

    static String escape(String[] g) {                                // returns moves or "NO"
        int R = g.length, C = g[0].length();
        int[][] mt = monsterTimes(g);
        int sr = -1, sc = -1;
        for (int r = 0; r < R; r++) { int c = g[r].indexOf('A'); if (c >= 0) { sr = r; sc = c; } }
        int[][] dist = new int[R][C], came = new int[R][C];
        for (int[] row : dist) Arrays.fill(row, -1);
        dist[sr][sc] = 0;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc});
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == 0 || p[0] == R - 1 || p[1] == 0 || p[1] == C - 1) {
                StringBuilder sb = new StringBuilder();
                for (int r = p[0], c = p[1]; r != sr || c != sc; ) { int d = came[r][c]; sb.append(MV[d]); r -= DR[d]; c -= DC[d]; }
                return sb.reverse().toString();
            }
            for (int d = 0; d < 4; d++) {
                int a = p[0] + DR[d], b = p[1] + DC[d];
                if (a < 0 || a >= R || b < 0 || b >= C || g[a].charAt(b) == '#' || dist[a][b] >= 0) continue;
                if (dist[p[0]][p[1]] + 1 >= mt[a][b]) continue;          // a monster gets there no later
                dist[a][b] = dist[p[0]][p[1]] + 1; came[a][b] = d; q.add(new int[]{a, b});
            }
        }
        return "NO";
    }

    static boolean validEscape(String[] g, String moves) {
        int[][] mt = monsterTimes(g); int R = g.length, C = g[0].length();
        int r = -1, c = -1;
        for (int i = 0; i < R; i++) { int j = g[i].indexOf('A'); if (j >= 0) { r = i; c = j; } }
        for (int step = 1; step <= moves.length(); step++) {
            int d = new String(MV).indexOf(moves.charAt(step - 1));
            r += DR[d]; c += DC[d];
            if (r < 0 || r >= R || c < 0 || c >= C || g[r].charAt(c) == '#' || step >= mt[r][c]) return false;
        }
        return r == 0 || r == R - 1 || c == 0 || c == C - 1;
    }

    // exhaustive check of escape existence for tiny grids: player BFS over (cell, time) with the same rule
    static boolean bruteCanEscape(String[] g) {
        int[][] mt = monsterTimes(g); int R = g.length, C = g[0].length();
        int sr = -1, sc = -1;
        for (int i = 0; i < R; i++) { int j = g[i].indexOf('A'); if (j >= 0) { sr = i; sc = j; } }
        Set<String> seen = new HashSet<>(); Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{sr, sc, 0});
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == 0 || p[0] == R - 1 || p[1] == 0 || p[1] == C - 1) return true;
            if (p[2] > R * C) continue;
            for (int d = 0; d < 4; d++) { int a = p[0] + DR[d], b = p[1] + DC[d], t = p[2] + 1;
                if (a >= 0 && a < R && b >= 0 && b < C && g[a].charAt(b) != '#' && t < mt[a][b] && seen.add(a + "," + b + "," + t)) q.add(new int[]{a, b, t}); }
        }
        return false;
    }

    public static void main(String[] args) {
        String[] ex = {"########", "#M..A..#", "#.#.M#.#", "#M#..#..", "#.######"};
        String ans = escape(ex);
        check("example finds an escape", true, !ans.equals("NO"));
        check("example escape is valid", true, validEscape(ex, ans));
        check("trapped", "NO", escape(new String[]{"###", "#A#", "###"}));
        check("already on border", "", escape(new String[]{"A.", ".."}));
        Random r = new Random(285);
        for (int t = 0; t < 300; t++) {
            int R = 3 + r.nextInt(4), C = 3 + r.nextInt(4);
            char[][] g = new char[R][C];
            for (char[] row : g) for (int j = 0; j < C; j++) { int x = r.nextInt(8); row[j] = x == 0 ? '#' : x == 1 ? 'M' : '.'; }
            g[1 + r.nextInt(R - 2)][1 + r.nextInt(C - 2)] = 'A';
            String[] grid = new String[R]; for (int i = 0; i < R; i++) grid[i] = new String(g[i]);
            String got = escape(grid);
            same("exists", bruteCanEscape(grid), !got.equals("NO"));
            if (!got.equals("NO")) same("valid", true, validEscape(grid, got));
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
