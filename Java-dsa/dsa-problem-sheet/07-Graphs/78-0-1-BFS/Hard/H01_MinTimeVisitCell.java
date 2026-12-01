/*
 * ============================================================================
 *  HARD 01 : MINIMUM TIME TO VISIT A CELL IN A GRID           LeetCode #2577
 *  https://leetcode.com/problems/minimum-time-to-visit-a-cell-in-a-grid/
 *  Stage 7 · Pattern 78 · 0-1 BFS
 *  Run:  java H01_MinTimeVisitCell.java
 * ============================================================================
 *
 *  PROBLEM
 *    grid[r][c] = earliest time you may STAND on (r,c). Start at (0,0) at time 0; each second you MUST
 *    move to an adjacent cell (no waiting in place). Earliest time to reach (m-1,n-1), or -1.
 *      [[0,1,3,2],[5,1,2,5],[4,3,8,6]] -> 7       [[0,2,4],[3,2,1],[1,0,4]] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Looks like 0-1 BFS / BFS, but the edge "cost" depends on the current time. Two facts:
 *      - If you can make ANY first move (grid[0][1] <= 1 or grid[1][0] <= 1), you can later
 *        "wait" by stepping back and forth between two cells, which burns 2 seconds per round.
 *        Otherwise the answer is -1.
 *      - Arriving at a neighbour: t + 1 if that's >= its requirement; else you must wait, and
 *        back-and-forth only adds even amounts, so arrival = req if (req - t) is odd, req + 1 if
 *        even.
 *    Arrival time increases monotonically along paths -> Dijkstra on time.
 *    Brute: BFS over (cell, time) states up to a time bound.
 *
 *  APPROACH 1 · BFS OVER (cell, time) STATES (tiny grids)    Time O(R · C · T)
 *  APPROACH 2 · DIJKSTRA WITH PARITY WAITING (best)          Time O(RC log RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Simulate second by second over (cell, time) pairs."
 *    Dijk:  "If the first step is impossible, answer −1. Otherwise I can always stall in steps of two,
 *            so the arrival time at a neighbour is max(t + 1, req) adjusted to the right parity. That's
 *            a monotone edge cost, so Dijkstra gives the earliest arrival."
 *
 *  EDGE CASES   stuck at the start -> -1; the parity adjustment.
 * ============================================================================
 */

import java.util.*;

public class H01_MinTimeVisitCell {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int brute(int[][] g) {
        int R = g.length, C = g[0].length, T = 4 * (R * C + 50);
        Set<Integer> cur = new HashSet<>(List.of(0));                 // cells reachable at exactly time t
        for (int t = 0; t <= T; t++) {
            Set<Integer> next = new HashSet<>();
            for (int cell : cur) {
                int r = cell / C, c = cell % C;
                if (r == R - 1 && c == C - 1) return t;
                for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && g[a][b] <= t + 1) next.add(a * C + b); }
            }
            if (next.isEmpty()) return -1;
            cur = next;
        }
        return -1;
    }

    static int minimumTime(int[][] grid) {
        if (grid[0][1] > 1 && grid[1][0] > 1) return -1;              // can't make the first move
        int R = grid.length, C = grid[0].length;
        int[][] dist = new int[R][C];
        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
        dist[0][0] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, 0, 0});
        while (!pq.isEmpty()) {
            int[] p = pq.poll(); int t = p[0];
            if (t > dist[p[1]][p[2]]) continue;
            if (p[1] == R - 1 && p[2] == C - 1) return t;
            for (int[] d : D) {
                int a = p[1] + d[0], b = p[2] + d[1];
                if (a < 0 || a >= R || b < 0 || b >= C) continue;
                int arrive = t + 1;
                if (arrive < grid[a][b]) arrive = grid[a][b] + ((grid[a][b] - t) % 2 == 0 ? 1 : 0);   // wait in steps of 2
                if (arrive < dist[a][b]) { dist[a][b] = arrive; pq.add(new int[]{arrive, a, b}); }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 7, minimumTime(new int[][]{{0, 1, 3, 2}, {5, 1, 2, 5}, {4, 3, 8, 6}}));
        check("example 2", -1, minimumTime(new int[][]{{0, 2, 4}, {3, 2, 1}, {1, 0, 4}}));
        Random r = new Random(337);
        for (int t = 0; t < 300; t++) {
            int R = 2 + r.nextInt(3), C = 2 + r.nextInt(3);
            int[][] g = new int[R][C]; for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(12);
            g[0][0] = 0;
            same("random", brute(g), minimumTime(g));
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
