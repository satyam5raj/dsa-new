/*
 * ============================================================================
 *  EASY 01 : SHORTEST ROUTES I                                CSES #1671
 *  https://cses.fi/problemset/task/1671
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java E01_ShortestRoutesI.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n cities, m one-way flights with positive lengths (n ≤ 10^5, m ≤ 2·10^5, lengths ≤ 10^9).
 *    Shortest distance from city 1 to every city (all are reachable). Use long.
 *
 *  HOW TO THINK ABOUT IT
 *    Single source, non-negative weights -> Dijkstra with a binary heap. Distances can reach
 *    10^9 · 10^5 = 10^14 -> long.
 *
 *  APPROACH 1 · BELLMAN-FORD (relax all edges n-1 times)  Time O(V · E)
 *  APPROACH 2 · DIJKSTRA WITH ARRAY SCAN                  Time O(V^2)   (good for dense graphs)
 *  APPROACH 3 · DIJKSTRA WITH A HEAP (best here)          Time O((V + E) log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BF:    "Relax every edge V − 1 times; correct for any weights without negative cycles."
 *    Array: "Each round settle the closest unsettled city by scanning — V rounds of V."
 *    Heap:  "A min-heap picks the closest city in log time; stale entries are skipped."
 *
 *  EDGE CASES   multiple flights between the same cities; very long distances (long).
 * ============================================================================
 */

import java.util.*;

public class E01_ShortestRoutesI {

    static long[] bellmanFord(int n, int[][] flights) {
        long[] d = new long[n + 1]; Arrays.fill(d, Long.MAX_VALUE); d[1] = 0;
        for (int it = 1; it < n; it++) {
            boolean changed = false;
            for (int[] f : flights) if (d[f[0]] != Long.MAX_VALUE && d[f[0]] + f[2] < d[f[1]]) { d[f[1]] = d[f[0]] + f[2]; changed = true; }
            if (!changed) break;
        }
        return d;
    }

    static long[] arrayDijkstra(int n, int[][] flights) {
        long[][] w = new long[n + 1][n + 1];
        for (long[] row : w) Arrays.fill(row, Long.MAX_VALUE);
        for (int[] f : flights) w[f[0]][f[1]] = Math.min(w[f[0]][f[1]], f[2]);
        long[] d = new long[n + 1]; Arrays.fill(d, Long.MAX_VALUE); d[1] = 0;
        boolean[] done = new boolean[n + 1];
        for (int it = 0; it < n; it++) {
            int u = -1;
            for (int v = 1; v <= n; v++) if (!done[v] && d[v] != Long.MAX_VALUE && (u == -1 || d[v] < d[u])) u = v;
            if (u == -1) break;
            done[u] = true;
            for (int v = 1; v <= n; v++) if (w[u][v] != Long.MAX_VALUE && d[u] + w[u][v] < d[v]) d[v] = d[u] + w[u][v];
        }
        return d;
    }

    static long[] dijkstra(int n, int[][] flights) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] f : flights) adj.get(f[0]).add(new int[]{f[1], f[2]});
        long[] d = new long[n + 1]; Arrays.fill(d, Long.MAX_VALUE); d[1] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, 1});
        while (!pq.isEmpty()) {
            long[] top = pq.poll(); int u = (int) top[1];
            if (top[0] > d[u]) continue;                              // stale entry
            for (int[] e : adj.get(u)) {
                long nd = d[u] + e[1];
                if (nd < d[e[0]]) { d[e[0]] = nd; pq.add(new long[]{nd, e[0]}); }
            }
        }
        return d;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2, 6}, {1, 3, 2}, {3, 2, 3}, {1, 3, 4}};
        check("example", "[0, 5, 2]", Arrays.toString(Arrays.copyOfRange(dijkstra(3, ex), 1, 4)));
        Random r = new Random(308);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10), m = r.nextInt(3 * n);
            int[][] f = new int[m][];
            for (int i = 0; i < m; i++) f[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), 1 + r.nextInt(1_000_000_000)};
            String want = Arrays.toString(bellmanFord(n, f));
            same("array", want, Arrays.toString(arrayDijkstra(n, f)));
            same("heap", want, Arrays.toString(dijkstra(n, f)));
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
