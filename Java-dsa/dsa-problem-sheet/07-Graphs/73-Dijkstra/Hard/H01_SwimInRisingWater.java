/*
 * ============================================================================
 *  HARD 01 : SWIM IN RISING WATER                             LeetCode #778
 *  https://leetcode.com/problems/swim-in-rising-water/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java H01_SwimInRisingWater.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid with a permutation of 0..n²-1 (elevations). At time t water depth is t; you can
 *    swim between adjacent cells if both elevations <= t (instantly). Least time to go from (0,0)
 *    to (n-1,n-1).
 *      [[0,2],[1,3]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    The answer is the minimum over paths of the MAXIMUM elevation on the path (bottleneck).
 *    - Dijkstra with cost max(cost, elevation) (min-heap).
 *    - Binary search t + DFS restricted to cells <= t.
 *    - Union-find: add cells in increasing elevation, union with already-added neighbours; when
 *      start and end connect, that elevation is the answer (values are a permutation).
 *
 *  APPROACH 1 · BINARY SEARCH t + DFS                    Time O(n^2 log n)
 *  APPROACH 2 · DIJKSTRA ON MAX ELEVATION (pattern)      Time O(n^2 log n)
 *  APPROACH 3 · DSU BY INCREASING ELEVATION              Time O(n^2 α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BS:   "Reachability at time t is monotone; binary search t with a flood fill over cells ≤ t."
 *    Dijk: "Path cost is the highest cell on it; Dijkstra with max instead of sum."
 *    DSU:  "Raise the water cell by cell in elevation order; the first moment the corners join is the
 *           answer."
 *
 *  EDGE CASES   1x1 grid -> grid[0][0].
 * ============================================================================
 */

import java.util.*;

public class H01_SwimInRisingWater {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int viaBinarySearch(int[][] g) {
        int n = g.length, lo = Math.max(g[0][0], g[n - 1][n - 1]), hi = n * n - 1;
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (canReach(g, mid)) hi = mid; else lo = mid + 1; }
        return lo;
    }
    static boolean canReach(int[][] g, int t) {
        int n = g.length; boolean[][] seen = new boolean[n][n]; Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{0, 0}); seen[0][0] = true;
        while (!st.isEmpty()) { int[] p = st.pop(); if (p[0] == n - 1 && p[1] == n - 1) return true; for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !seen[a][b] && g[a][b] <= t) { seen[a][b] = true; st.push(new int[]{a, b}); } } }
        return false;
    }

    static int swimInWater(int[][] grid) {
        int n = grid.length;
        boolean[][] done = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{grid[0][0], 0, 0});
        while (!pq.isEmpty()) {
            int[] p = pq.poll();
            if (done[p[1]][p[2]]) continue;
            done[p[1]][p[2]] = true;
            if (p[1] == n - 1 && p[2] == n - 1) return p[0];
            for (int[] d : D) { int a = p[1] + d[0], b = p[2] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !done[a][b]) pq.add(new int[]{Math.max(p[0], grid[a][b]), a, b}); }
        }
        return -1;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int viaDSU(int[][] g) {
        int n = g.length, N = n * n;
        int[] where = new int[N];                                     // elevation -> cell
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) where[g[r][c]] = r * n + c;
        parent = new int[N]; for (int i = 0; i < N; i++) parent[i] = i;
        for (int t = 0; t < N; t++) {
            int cell = where[t], r = cell / n, c = cell % n;
            for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && g[a][b] <= t) parent[find(cell)] = find(a * n + b); }
            if (find(0) == find(N - 1)) return t;
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 3, swimInWater(new int[][]{{0, 2}, {1, 3}}));
        check("example 2", 16, swimInWater(new int[][]{{0, 1, 2, 3, 4}, {24, 23, 22, 21, 5}, {12, 13, 14, 15, 16}, {11, 17, 18, 19, 20}, {10, 9, 8, 7, 6}}));
        Random r = new Random(313);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5);
            List<Integer> vals = new ArrayList<>(); for (int i = 0; i < n * n; i++) vals.add(i);
            Collections.shuffle(vals, r);
            int[][] g = new int[n][n]; for (int i = 0; i < n * n; i++) g[i / n][i % n] = vals.get(i);
            int want = viaBinarySearch(g);
            same("dijkstra", want, swimInWater(g));
            same("dsu", want, viaDSU(g));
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
