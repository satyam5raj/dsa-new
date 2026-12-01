/*
 * ============================================================================
 *  MEDIUM 04 : NUMBER OF WAYS TO ARRIVE AT DESTINATION        LeetCode #1976
 *  https://leetcode.com/problems/number-of-ways-to-arrive-at-destination/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java M04_CountWaysToArrive.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected weighted roads, n ≤ 200 intersections, times up to 10^9. Count the SHORTEST paths
 *    from 0 to n-1, modulo 1e9+7.
 *      n 7, roads [[0,6,7],[0,1,2],[1,2,3],[1,3,3],[6,3,3],[3,5,1],[6,5,1],[2,5,1],[0,4,5],[4,6,2]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Dijkstra with a second array ways[]:
 *        found shorter: dist[v] = nd, ways[v] = ways[u]
 *        found equal:   ways[v] += ways[u]
 *    When u is popped (final), every shortest path to u has been counted, because all of them come
 *    through nodes with smaller distance, already final (weights > 0).
 *    Use long distances (up to 2·10^11).
 *
 *  APPROACH 1 · ENUMERATE PATHS, KEEP THE SHORTEST COUNT (tiny)   exponential
 *  APPROACH 2 · DIJKSTRA + WAYS COUNTING (best)                    Time O(E log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "List every simple path, find the minimum length, count paths with it."
 *    Dijk:  "Alongside distances I count shortest paths: a strictly better distance copies the
 *            predecessor's count, an equal distance adds it. Positive weights make the counts final
 *            in pop order."
 *
 *  EDGE CASES   n = 1 -> 1; modulo arithmetic.
 * ============================================================================
 */

import java.util.*;

public class M04_CountWaysToArrive {

    static final long MOD = 1_000_000_007L;
    static long bestLen, bestCnt;

    static int brute(int n, int[][] roads) {
        List<List<int[]>> adj = adj(n, roads);
        bestLen = Long.MAX_VALUE; bestCnt = 0;
        dfs(adj, 0, n - 1, 0, new boolean[n]);
        return (int) (bestCnt % MOD);
    }
    private static void dfs(List<List<int[]>> adj, int u, int t, long len, boolean[] seen) {
        if (len > bestLen) return;
        if (u == t) { if (len < bestLen) { bestLen = len; bestCnt = 1; } else bestCnt++; return; }
        seen[u] = true;
        for (int[] e : adj.get(u)) if (!seen[e[0]]) dfs(adj, e[0], t, len + e[1], seen);
        seen[u] = false;
    }
    static List<List<int[]>> adj(int n, int[][] roads) { List<List<int[]>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] r : roads) { a.get(r[0]).add(new int[]{r[1], r[2]}); a.get(r[1]).add(new int[]{r[0], r[2]}); } return a; }

    static int countPaths(int n, int[][] roads) {
        List<List<int[]>> adj = adj(n, roads);
        long[] dist = new long[n]; Arrays.fill(dist, Long.MAX_VALUE); dist[0] = 0;
        long[] ways = new long[n]; ways[0] = 1;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, 0});
        while (!pq.isEmpty()) {
            long[] top = pq.poll(); int u = (int) top[1];
            if (top[0] > dist[u]) continue;
            for (int[] e : adj.get(u)) {
                long nd = dist[u] + e[1];
                if (nd < dist[e[0]]) { dist[e[0]] = nd; ways[e[0]] = ways[u]; pq.add(new long[]{nd, e[0]}); }
                else if (nd == dist[e[0]]) ways[e[0]] = (ways[e[0]] + ways[u]) % MOD;
            }
        }
        return (int) ways[n - 1];
    }

    public static void main(String[] args) {
        check("example 1", 4, countPaths(7, new int[][]{{0, 6, 7}, {0, 1, 2}, {1, 2, 3}, {1, 3, 3}, {6, 3, 3}, {3, 5, 1}, {6, 5, 1}, {2, 5, 1}, {0, 4, 5}, {4, 6, 2}}));
        check("example 2", 1, countPaths(2, new int[][]{{1, 0, 10}}));
        Random r = new Random(312);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(6);
            Set<List<Integer>> s = new HashSet<>();
            for (int v = 1; v < n; v++) s.add(List.of(r.nextInt(v), v));   // connected
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] roads = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(3)}).toArray(int[][]::new);
            same("random", brute(n, roads), countPaths(n, roads));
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
