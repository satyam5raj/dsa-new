/*
 * ============================================================================
 *  HARD 03 : MINIMUM WEIGHTED SUBGRAPH WITH THE REQUIRED PATHS   LeetCode #2203
 *  https://leetcode.com/problems/minimum-weighted-subgraph-with-the-required-paths/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java H03_MinWeightedSubgraph.java
 * ============================================================================
 *
 *  PROBLEM
 *    Directed weighted graph (n ≤ 10^5). Choose a subgraph (set of edges) of minimum total weight
 *    in which both src1 and src2 can reach dest. Return its weight, or -1.
 *      n 6, edges [[0,2,2],[0,5,6],[1,0,3],[1,4,5],[2,1,1],[2,3,3],[2,3,4],[3,4,2],[4,5,1]],
 *      src1 0, src2 1, dest 5 -> 9
 *
 *  HOW TO THINK ABOUT IT
 *    In an optimal subgraph the two paths meet at some node m and share m -> dest:
 *        cost(m) = d1[m] + d2[m] + dR[m]
 *      d1 = shortest from src1, d2 = shortest from src2 (forward graph),
 *      dR = shortest from m to dest = Dijkstra from dest on the REVERSED graph.
 *    Answer = min over m. Three Dijkstras total.
 *    Brute: for each meeting node m run Dijkstra from m to dest separately -> n Dijkstras.
 *
 *  APPROACH 1 · DIJKSTRA FROM EVERY MEETING NODE         Time O(n · E log n)
 *  APPROACH 2 · THREE DIJKSTRAS (one on the reversed graph) (best)   Time O(E log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The two required paths can be assumed to merge at one node and continue together. I need
 *     src1→m, src2→m and m→dest for all m: two forward Dijkstras and one Dijkstra from dest over
 *     reversed edges. Take the minimum sum; distances need long."
 *
 *  EDGE CASES   meeting node = src1, src2 or dest; unreachable -> -1.
 * ============================================================================
 */

import java.util.*;

public class H03_MinWeightedSubgraph {

    static final long INF = Long.MAX_VALUE / 4;

    static long[] dijkstra(int n, List<List<int[]>> adj, int s) {
        long[] d = new long[n]; Arrays.fill(d, INF); d[s] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, s});
        while (!pq.isEmpty()) {
            long[] top = pq.poll(); int u = (int) top[1];
            if (top[0] > d[u]) continue;
            for (int[] e : adj.get(u)) { long nd = d[u] + e[1]; if (nd < d[e[0]]) { d[e[0]] = nd; pq.add(new long[]{nd, e[0]}); } }
        }
        return d;
    }
    static List<List<int[]>> graph(int n, int[][] edges, boolean reverse) {
        List<List<int[]>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) if (reverse) g.get(e[1]).add(new int[]{e[0], e[2]}); else g.get(e[0]).add(new int[]{e[1], e[2]});
        return g;
    }

    static long brute(int n, int[][] edges, int s1, int s2, int dest) {
        List<List<int[]>> f = graph(n, edges, false);
        long[] d1 = dijkstra(n, f, s1), d2 = dijkstra(n, f, s2);
        long best = INF;
        for (int m = 0; m < n; m++) { long[] dm = dijkstra(n, f, m); best = Math.min(best, d1[m] + d2[m] + dm[dest]); }
        return best >= INF ? -1 : best;
    }

    static long minimumWeight(int n, int[][] edges, int src1, int src2, int dest) {
        List<List<int[]>> fwd = graph(n, edges, false), rev = graph(n, edges, true);
        long[] d1 = dijkstra(n, fwd, src1), d2 = dijkstra(n, fwd, src2), dr = dijkstra(n, rev, dest);
        long best = INF;
        for (int m = 0; m < n; m++) best = Math.min(best, d1[m] + d2[m] + dr[m]);
        return best >= INF ? -1 : best;
    }

    public static void main(String[] args) {
        check("example 1", 9L, minimumWeight(6, new int[][]{{0, 2, 2}, {0, 5, 6}, {1, 0, 3}, {1, 4, 5}, {2, 1, 1}, {2, 3, 3}, {2, 3, 4}, {3, 4, 2}, {4, 5, 1}}, 0, 1, 5));
        check("example 2", -1L, minimumWeight(3, new int[][]{{0, 1, 1}, {2, 1, 1}}, 0, 1, 2));
        Random r = new Random(315);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(6), m = r.nextInt(3 * n);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) { int a = r.nextInt(n), b; do b = r.nextInt(n); while (b == a); e[i] = new int[]{a, b, 1 + r.nextInt(10)}; }
            int s1 = r.nextInt(n), s2, d;
            do s2 = r.nextInt(n); while (s2 == s1);
            do d = r.nextInt(n); while (d == s1 || d == s2);
            same("random", brute(n, e, s1, s2, d), minimumWeight(n, e, s1, s2, d));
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
