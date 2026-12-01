/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM COST TO MAKE AT LEAST ONE VALID PATH IN A GRID   LeetCode #1368
 *  https://leetcode.com/problems/minimum-cost-to-make-at-least-one-valid-path-in-a-grid/
 *  Stage 7 · Pattern 78 · 0-1 BFS
 *  Run:  java M02_MinCostValidPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each cell has an arrow: 1 right, 2 left, 3 down, 4 up. Following arrows from (0,0), you want to
 *    reach (m-1,n-1). Changing a cell's arrow costs 1 (once per cell). Minimum total cost.
 *      [[1,1,1,1],[2,2,2,2],[1,1,1,1],[2,2,2,2]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    From each cell, moving in its arrow's direction costs 0; moving in any of the other 3 directions
 *    costs 1 (you'd change this cell's arrow). Each cell is changed at most once on a shortest path,
 *    so this graph model is exact -> 0-1 BFS.
 *
 *  APPROACH 1 · DIJKSTRA WITH A HEAP                     Time O(mn log mn)
 *  APPROACH 2 · 0-1 BFS (best)                           Time O(mn)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every cell has four outgoing moves: the one its arrow points to is free, the others cost one
 *     change. Shortest path with 0/1 weights, so a deque-based BFS."
 *
 *  EDGE CASES   1 x 1 grid -> 0; arrows pointing off the grid.
 * ============================================================================
 */

import java.util.*;

public class M02_MinCostValidPath {

    static final int[][] DIR = {{0, 0}, {0, 1}, {0, -1}, {1, 0}, {-1, 0}};   // index = arrow value

    static int dijkstra(int[][] g) {
        int R = g.length, C = g[0].length; int[][] d = new int[R][C]; for (int[] row : d) Arrays.fill(row, Integer.MAX_VALUE); d[0][0] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); pq.add(new int[]{0, 0, 0});
        while (!pq.isEmpty()) {
            int[] t = pq.poll(); if (t[0] > d[t[1]][t[2]]) continue;
            for (int k = 1; k <= 4; k++) { int a = t[1] + DIR[k][0], b = t[2] + DIR[k][1], w = g[t[1]][t[2]] == k ? 0 : 1; if (a >= 0 && a < R && b >= 0 && b < C && t[0] + w < d[a][b]) { d[a][b] = t[0] + w; pq.add(new int[]{d[a][b], a, b}); } }
        }
        return d[R - 1][C - 1];
    }

    static int minCost(int[][] grid) {
        int R = grid.length, C = grid[0].length;
        int[][] dist = new int[R][C];
        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
        dist[0][0] = 0;
        Deque<int[]> dq = new ArrayDeque<>(); dq.add(new int[]{0, 0});
        while (!dq.isEmpty()) {
            int[] p = dq.pollFirst();
            int d0 = dist[p[0]][p[1]];
            for (int k = 1; k <= 4; k++) {
                int a = p[0] + DIR[k][0], b = p[1] + DIR[k][1], w = grid[p[0]][p[1]] == k ? 0 : 1;
                if (a < 0 || a >= R || b < 0 || b >= C || d0 + w >= dist[a][b]) continue;
                dist[a][b] = d0 + w;
                if (w == 0) dq.addFirst(new int[]{a, b}); else dq.addLast(new int[]{a, b});
            }
        }
        return dist[R - 1][C - 1];
    }

    public static void main(String[] args) {
        check("example 1", 3, minCost(new int[][]{{1, 1, 1, 1}, {2, 2, 2, 2}, {1, 1, 1, 1}, {2, 2, 2, 2}}));
        check("example 2", 0, minCost(new int[][]{{1, 1, 3}, {3, 2, 2}, {1, 1, 4}}));
        check("example 3", 1, minCost(new int[][]{{1, 2}, {4, 3}}));
        Random r = new Random(336);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C]; for (int[] row : g) for (int j = 0; j < C; j++) row[j] = 1 + r.nextInt(4);
            same("random", dijkstra(g), minCost(g));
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
