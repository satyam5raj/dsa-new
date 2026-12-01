/*
 * ============================================================================
 *  MEDIUM 02 : PATH WITH MINIMUM EFFORT                       LeetCode #1631
 *  https://leetcode.com/problems/path-with-minimum-effort/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java M02_MinimumEffortPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    heights grid. The effort of a path is the MAXIMUM absolute height difference between
 *    consecutive cells. Minimum effort from top-left to bottom-right (4-directional).
 *      [[1,2,2],[3,8,2],[5,3,5]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Path cost = max edge (bottleneck), not sum. Dijkstra still works because extending a path can
 *    never DECREASE max(cost, edge): pop the smallest effort, relax with max(effort, |dh|).
 *    Alternatives:
 *      - binary search the answer E; BFS using only edges with |dh| <= E;
 *      - Kruskal style: sort all edges by |dh|, union until start and end connect; the last
 *        added weight is the answer.
 *
 *  APPROACH 1 · BINARY SEARCH ON E + BFS                 Time O(RC log maxH)
 *  APPROACH 2 · DIJKSTRA ON MAX-EDGE COST (pattern)      Time O(RC log RC)
 *  APPROACH 3 · SORTED EDGES + DSU                       Time O(RC log RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BS:     "Can I go with effort ≤ E? Check with BFS; feasibility is monotone, so binary search E."
 *    Dijk:   "Same Dijkstra, but a path's cost is the largest step on it; relax with max instead of +."
 *    Kruskal:"Add edges from smallest difference up; the moment start and end are connected, the
 *             current difference is the answer."
 *
 *  EDGE CASES   1x1 grid -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_MinimumEffortPath {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int viaBinarySearch(int[][] h) {
        int lo = 0, hi = 1_000_000;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (ok(h, mid)) hi = mid; else lo = mid + 1; }
        return lo;
    }
    static boolean ok(int[][] h, int lim) {
        int R = h.length, C = h[0].length; boolean[][] seen = new boolean[R][C]; seen[0][0] = true;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
        while (!q.isEmpty()) {
            int[] p = q.poll(); if (p[0] == R - 1 && p[1] == C - 1) return true;
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && !seen[a][b] && Math.abs(h[a][b] - h[p[0]][p[1]]) <= lim) { seen[a][b] = true; q.add(new int[]{a, b}); } }
        }
        return false;
    }

    static int minimumEffortPath(int[][] heights) {
        int R = heights.length, C = heights[0].length;
        int[][] eff = new int[R][C]; for (int[] row : eff) Arrays.fill(row, Integer.MAX_VALUE);
        eff[0][0] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, 0, 0});
        while (!pq.isEmpty()) {
            int[] p = pq.poll();
            if (p[0] > eff[p[1]][p[2]]) continue;
            if (p[1] == R - 1 && p[2] == C - 1) return p[0];
            for (int[] d : D) {
                int a = p[1] + d[0], b = p[2] + d[1];
                if (a < 0 || a >= R || b < 0 || b >= C) continue;
                int ne = Math.max(p[0], Math.abs(heights[a][b] - heights[p[1]][p[2]]));
                if (ne < eff[a][b]) { eff[a][b] = ne; pq.add(new int[]{ne, a, b}); }
            }
        }
        return 0;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int viaKruskal(int[][] h) {
        int R = h.length, C = h[0].length;
        if (R * C == 1) return 0;
        List<int[]> edges = new ArrayList<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (r + 1 < R) edges.add(new int[]{Math.abs(h[r][c] - h[r + 1][c]), r * C + c, (r + 1) * C + c});
            if (c + 1 < C) edges.add(new int[]{Math.abs(h[r][c] - h[r][c + 1]), r * C + c, r * C + c + 1});
        }
        edges.sort((a, b) -> a[0] - b[0]);
        parent = new int[R * C]; for (int i = 0; i < R * C; i++) parent[i] = i;
        for (int[] e : edges) { parent[find(e[1])] = find(e[2]); if (find(0) == find(R * C - 1)) return e[0]; }
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 2, minimumEffortPath(new int[][]{{1, 2, 2}, {3, 8, 2}, {5, 3, 5}}));
        check("example 2", 1, minimumEffortPath(new int[][]{{1, 2, 3}, {3, 8, 4}, {5, 3, 5}}));
        check("example 3", 0, minimumEffortPath(new int[][]{{1, 2, 1, 1, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 2, 1, 2, 1}, {1, 1, 1, 2, 1}}));
        Random r = new Random(310);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            int[][] h = new int[R][C]; for (int[] row : h) for (int j = 0; j < C; j++) row[j] = 1 + r.nextInt(20);
            int want = viaBinarySearch(h);
            same("dijkstra", want, minimumEffortPath(h));
            same("kruskal", want, viaKruskal(h));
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
