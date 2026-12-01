/*
 * ============================================================================
 *  MEDIUM 01 : NETWORK DELAY TIME                             LeetCode #743
 *  https://leetcode.com/problems/network-delay-time/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java M01_NetworkDelayTime.java
 * ============================================================================
 *
 *  PROBLEM
 *    times[i] = (u, v, w): a signal takes w to travel u -> v. Send from k. Time until ALL n nodes
 *    receive it, or -1 if some never do.
 *      [[2,1,1],[2,3,1],[3,4,1]], n 4, k 2 -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Each node receives the signal at its shortest distance from k. Answer = max over nodes of
 *    dist (or -1 if any is infinite). Single-source, non-negative weights -> Dijkstra.
 *
 *  APPROACH 1 · BELLMAN-FORD                             Time O(V · E)
 *  APPROACH 2 · DIJKSTRA WITH A HEAP (pattern)           Time O(E log V)
 *  APPROACH 3 · FLOYD–WARSHALL (all pairs; overkill)     Time O(V^3)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The time a node hears the signal is its shortest path distance from k, so I run Dijkstra
 *     and return the largest distance, or −1 if any node is unreachable."
 *
 *  EDGE CASES   unreachable node -> -1; n = 1 -> 0.
 * ============================================================================
 */

import java.util.*;

public class M01_NetworkDelayTime {

    static int bellman(int[][] times, int n, int k) {
        int[] d = new int[n + 1]; Arrays.fill(d, Integer.MAX_VALUE); d[k] = 0;
        for (int it = 1; it < n; it++) for (int[] e : times) if (d[e[0]] != Integer.MAX_VALUE && d[e[0]] + e[2] < d[e[1]]) d[e[1]] = d[e[0]] + e[2];
        int best = 0; for (int v = 1; v <= n; v++) { if (d[v] == Integer.MAX_VALUE) return -1; best = Math.max(best, d[v]); } return best;
    }

    static int floyd(int[][] times, int n, int k) {
        long INF = Long.MAX_VALUE / 4; long[][] d = new long[n + 1][n + 1];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 1; i <= n; i++) d[i][i] = 0;
        for (int[] e : times) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int m = 1; m <= n; m++) for (int i = 1; i <= n; i++) for (int j = 1; j <= n; j++) d[i][j] = Math.min(d[i][j], d[i][m] + d[m][j]);
        long best = 0; for (int v = 1; v <= n; v++) { if (d[k][v] >= INF) return -1; best = Math.max(best, d[k][v]); } return (int) best;
    }

    static int networkDelayTime(int[][] times, int n, int k) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : times) adj.get(e[0]).add(new int[]{e[1], e[2]});
        int[] d = new int[n + 1]; Arrays.fill(d, Integer.MAX_VALUE); d[k] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, k});
        while (!pq.isEmpty()) {
            int[] top = pq.poll(); int u = top[1];
            if (top[0] > d[u]) continue;
            for (int[] e : adj.get(u)) if (d[u] + e[1] < d[e[0]]) { d[e[0]] = d[u] + e[1]; pq.add(new int[]{d[e[0]], e[0]}); }
        }
        int best = 0;
        for (int v = 1; v <= n; v++) { if (d[v] == Integer.MAX_VALUE) return -1; best = Math.max(best, d[v]); }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 2, networkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2));
        check("example 2", 1, networkDelayTime(new int[][]{{1, 2, 1}}, 2, 1));
        check("example 3", -1, networkDelayTime(new int[][]{{1, 2, 1}}, 2, 2));
        Random r = new Random(309);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), m = r.nextInt(4 * n);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) { int u = 1 + r.nextInt(n), v; do v = 1 + r.nextInt(n); while (n > 1 && v == u); e[i] = new int[]{u, v, r.nextInt(101)}; }
            if (n == 1) e = new int[0][];
            int k = 1 + r.nextInt(n);
            int want = bellman(e, n, k);
            same("dijkstra", want, networkDelayTime(e, n, k));
            same("floyd", want, floyd(e, n, k));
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
