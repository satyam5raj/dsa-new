/*
 * ============================================================================
 *  MEDIUM 04 : WALLS AND GATES                                LeetCode #286 (premium)
 *  https://leetcode.com/problems/walls-and-gates/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java M04_WallsAndGates.java
 * ============================================================================
 *
 *  PROBLEM
 *    -1 wall, 0 gate, INF (2^31 - 1) empty room. Fill each empty room with the distance to its
 *    nearest gate (in place); unreachable rooms stay INF.
 *      INF  -1  0  INF          3 -1 0  1
 *      INF INF INF  -1    ->    2  2 1 -1
 *      INF  -1 INF  -1          1 -1 2 -1
 *        0  -1 INF INF          0 -1 3  4
 *
 *  HOW TO THINK ABOUT IT
 *    BFS from each gate separately and keep minima -> O(gates · RC). Better: all gates enter the
 *    queue together; a room is filled the first time BFS reaches it (that's its nearest gate).
 *    "Unvisited" = still INF, so no visited array is needed.
 *
 *  APPROACH 1 · BFS FROM EACH GATE, KEEP MINIMUM         Time O(G · RC)
 *  APPROACH 2 · MULTI-SOURCE BFS FROM ALL GATES (best)   Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Per gate: "Each gate BFS overwrites rooms with a smaller distance."
 *    Multi:    "Start with every gate in the queue. Since BFS expands in distance order from all
 *               gates at once, the first fill of a room is the nearest gate's distance."
 *
 *  EDGE CASES   no gates (all rooms stay INF); rooms enclosed by walls.
 * ============================================================================
 */

import java.util.*;

public class M04_WallsAndGates {

    static final int INF = Integer.MAX_VALUE;
    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static void perGate(int[][] rooms) {
        int R = rooms.length, C = rooms[0].length;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (rooms[r][c] != 0) continue;
            int[][] dist = new int[R][C]; for (int[] row : dist) Arrays.fill(row, -1); dist[r][c] = 0;
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c});
            while (!q.isEmpty()) {
                int[] p = q.poll();
                for (int[] d : D) {
                    int a = p[0] + d[0], b = p[1] + d[1];
                    if (a < 0 || a >= R || b < 0 || b >= C || rooms[a][b] == -1 || rooms[a][b] == 0 || dist[a][b] >= 0) continue;
                    dist[a][b] = dist[p[0]][p[1]] + 1;
                    rooms[a][b] = Math.min(rooms[a][b], dist[a][b]);
                    q.add(new int[]{a, b});
                }
            }
        }
    }

    static void wallsAndGates(int[][] rooms) {
        int R = rooms.length, C = rooms[0].length;
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (rooms[r][c] == 0) q.add(new int[]{r, c});
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : D) {
                int a = p[0] + d[0], b = p[1] + d[1];
                if (a >= 0 && a < R && b >= 0 && b < C && rooms[a][b] == INF) { rooms[a][b] = rooms[p[0]][p[1]] + 1; q.add(new int[]{a, b}); }
            }
        }
    }

    public static void main(String[] args) {
        int[][] ex = {{INF, -1, 0, INF}, {INF, INF, INF, -1}, {INF, -1, INF, -1}, {0, -1, INF, INF}};
        wallsAndGates(ex);
        check("example 1", "[[3, -1, 0, 1], [2, 2, 1, -1], [1, -1, 2, -1], [0, -1, 3, 4]]", Arrays.deepToString(ex));
        int[][] ex2 = {{-1}}; wallsAndGates(ex2);
        check("example 2", "[[-1]]", Arrays.deepToString(ex2));
        Random r = new Random(282);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) { int x = r.nextInt(6); row[j] = x == 0 ? -1 : x == 1 ? 0 : INF; }
            int[][] a = new int[R][], b = new int[R][];
            for (int i = 0; i < R; i++) { a[i] = g[i].clone(); b[i] = g[i].clone(); }
            perGate(a); wallsAndGates(b);
            same("random", Arrays.deepToString(a), Arrays.deepToString(b));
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
