/*
 * ============================================================================
 *  EASY 02 : COUNTING ROOMS                                   CSES #1192
 *  https://cses.fi/problemset/task/1192
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java E02_CountingRooms.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    A building map of n x m cells: '.' floor, '#' wall. Moving left/right/up/down through floor
 *    cells, count the rooms (connected floor regions). Up to 1000 x 1000.
 *      ########
 *      #..#...#
 *      ####.#.#      -> 3
 *      #..#...#
 *      ########
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly Number of Islands with floor = land. For 10^6 cells, recursion may overflow the
 *    default stack -> use an explicit stack/queue (BFS).
 *
 *  APPROACH 1 · RECURSIVE DFS FLOOD FILL                 Time O(nm)  Space O(nm) call stack (risky)
 *  APPROACH 2 · ITERATIVE BFS FLOOD FILL (best)          Time O(nm)  Space O(nm) heap
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every unvisited floor cell starts a new room; flood it so it's not counted again. With a
 *     million cells I'd use an explicit queue instead of recursion."
 *
 *  EDGE CASES   no floor -> 0; one huge room (stack depth matters).
 * ============================================================================
 */

import java.util.*;

public class E02_CountingRooms {

    static int viaDFS(String[] map) {
        int n = map.length, m = map[0].length(); boolean[][] seen = new boolean[n][m]; int rooms = 0;
        for (int r = 0; r < n; r++) for (int c = 0; c < m; c++) if (map[r].charAt(c) == '.' && !seen[r][c]) { rooms++; dfs(map, r, c, seen); }
        return rooms;
    }
    private static void dfs(String[] g, int r, int c, boolean[][] seen) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length() || g[r].charAt(c) != '.' || seen[r][c]) return;
        seen[r][c] = true;
        dfs(g, r + 1, c, seen); dfs(g, r - 1, c, seen); dfs(g, r, c + 1, seen); dfs(g, r, c - 1, seen);
    }

    static int countRooms(String[] map) {
        int n = map.length, m = map[0].length(), rooms = 0;
        boolean[][] seen = new boolean[n][m];
        int[] dr = {1, -1, 0, 0}, dc = {0, 0, 1, -1};
        int[] queue = new int[n * m];
        for (int r = 0; r < n; r++) for (int c = 0; c < m; c++) {
            if (map[r].charAt(c) != '.' || seen[r][c]) continue;
            rooms++;
            int head = 0, tail = 0;
            queue[tail++] = r * m + c; seen[r][c] = true;
            while (head < tail) {
                int cur = queue[head++], cr = cur / m, cc = cur % m;
                for (int d = 0; d < 4; d++) {
                    int a = cr + dr[d], b = cc + dc[d];
                    if (a >= 0 && a < n && b >= 0 && b < m && !seen[a][b] && map[a].charAt(b) == '.') { seen[a][b] = true; queue[tail++] = a * m + b; }
                }
            }
        }
        return rooms;
    }

    public static void main(String[] args) {
        check("example", 3, countRooms(new String[]{"########", "#..#...#", "####.#.#", "#..#...#", "########"}));
        String big = ".".repeat(1000);
        String[] huge = new String[1000]; Arrays.fill(huge, big);
        check("1000x1000 single room (no recursion)", 1, countRooms(huge));
        Random r = new Random(262);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), m = 1 + r.nextInt(8);
            String[] g = new String[n];
            for (int i = 0; i < n; i++) g[i] = randString(r, m, ".#");
            same("random", viaDFS(g), countRooms(g));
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
