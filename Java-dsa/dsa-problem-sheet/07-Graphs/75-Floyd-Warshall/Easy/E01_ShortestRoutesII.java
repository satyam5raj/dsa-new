/*
 * ============================================================================
 *  EASY 01 : SHORTEST ROUTES II                               CSES #1672
 *  https://cses.fi/problemset/task/1672
 *  Stage 7 · Pattern 75 · Floyd-Warshall
 *  Run:  java E01_ShortestRoutesII.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n ≤ 500 cities, m two-way roads with lengths (multiple roads per pair possible), q ≤ 10^5
 *    queries: shortest distance between a and b, or -1.
 *
 *  HOW TO THINK ABOUT IT
 *    Many queries, small n -> precompute ALL pairs once with Floyd–Warshall (500^3 = 1.25·10^8,
 *    fine), answer each query by lookup. Lengths up to 10^9 -> long; keep the minimum of parallel
 *    roads.
 *
 *  APPROACH 1 · DIJKSTRA PER QUERY                       Time O(q · m log n)
 *  APPROACH 2 · FLOYD–WARSHALL ONCE + LOOKUPS (best)     Time O(n^3 + q)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "With 10^5 queries over 500 cities, I compute every distance once in O(n³) and answer each query
 *     in O(1). The k loop is outermost: after iteration k, paths may use cities 1..k in between."
 *
 *  EDGE CASES   a == b -> 0; disconnected -> -1; parallel roads.
 * ============================================================================
 */

import java.util.*;

public class E01_ShortestRoutesII {

    static final long INF = Long.MAX_VALUE / 4;

    static long[] perQueryDijkstra(int n, int[][] roads, int[][] queries) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : roads) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        long[] res = new long[queries.length];
        for (int qi = 0; qi < queries.length; qi++) {
            long[] d = new long[n + 1]; Arrays.fill(d, INF); d[queries[qi][0]] = 0;
            PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0])); pq.add(new long[]{0, queries[qi][0]});
            while (!pq.isEmpty()) { long[] t = pq.poll(); int u = (int) t[1]; if (t[0] > d[u]) continue; for (int[] e : adj.get(u)) if (d[u] + e[1] < d[e[0]]) { d[e[0]] = d[u] + e[1]; pq.add(new long[]{d[e[0]], e[0]}); } }
            res[qi] = d[queries[qi][1]] >= INF ? -1 : d[queries[qi][1]];
        }
        return res;
    }

    static long[] shortestRoutes(int n, int[][] roads, int[][] queries) {
        long[][] d = new long[n + 1][n + 1];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 1; i <= n; i++) d[i][i] = 0;
        for (int[] e : roads) { d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]); d[e[1]][e[0]] = d[e[0]][e[1]]; }
        for (int k = 1; k <= n; k++)
            for (int i = 1; i <= n; i++) {
                if (d[i][k] >= INF) continue;
                for (int j = 1; j <= n; j++) if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
            }
        long[] res = new long[queries.length];
        for (int q = 0; q < queries.length; q++) { long v = d[queries[q][0]][queries[q][1]]; res[q] = v >= INF ? -1 : v; }
        return res;
    }

    public static void main(String[] args) {
        int[][] roads = {{1, 2, 5}, {1, 3, 9}, {2, 3, 3}};
        check("example", new long[]{5, 8, -1}, shortestRoutes(4, roads, new int[][]{{1, 2}, {1, 3}, {1, 4}}));
        Random r = new Random(320);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(10), m = r.nextInt(3 * n);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), 1 + r.nextInt(1_000_000_000)};
            int[][] q = new int[10][]; for (int i = 0; i < 10; i++) q[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n)};
            same("random", perQueryDijkstra(n, e, q), shortestRoutes(n, e, q));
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
