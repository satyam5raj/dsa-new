/*
 * ============================================================================
 *  MEDIUM 01 : FIND THE CITY WITH THE SMALLEST NUMBER OF NEIGHBORS AT A THRESHOLD DISTANCE   #1334
 *  https://leetcode.com/problems/find-the-city-with-the-smallest-number-of-neighbors-at-a-threshold-distance/
 *  Stage 7 · Pattern 75 · Floyd-Warshall
 *  Run:  java M01_FindTheCity.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 100 cities, undirected weighted edges. For each city count other cities within
 *    distanceThreshold. Return the city with the SMALLEST count; ties -> the LARGEST city number.
 *      n 4, [[0,1,3],[1,2,1],[1,3,4],[2,3,1]], threshold 4 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Need all pairwise distances -> Floyd–Warshall (100^3 = 10^6). Then count per city; iterate
 *    cities in increasing order and update on "<=" so the largest index wins ties.
 *
 *  APPROACH 1 · DIJKSTRA FROM EVERY CITY                 Time O(n · E log n)
 *  APPROACH 2 · FLOYD–WARSHALL (best for n ≤ 100)        Time O(n^3)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "All-pairs distances on 100 nodes: Floyd–Warshall is simplest. Then count reachable cities per
 *     city and pick the minimum, preferring the larger index on ties (use ≤ while scanning upward)."
 *
 *  EDGE CASES   disconnected cities count 0; ties broken by larger index.
 * ============================================================================
 */

import java.util.*;

public class M01_FindTheCity {

    static int pick(int n, long[][] d, int th) {
        int best = -1, bestCnt = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            int c = 0; for (int j = 0; j < n; j++) if (i != j && d[i][j] <= th) c++;
            if (c <= bestCnt) { bestCnt = c; best = i; }
        }
        return best;
    }

    static int viaDijkstra(int n, int[][] edges, int th) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        long[][] d = new long[n][];
        for (int s = 0; s < n; s++) {
            long[] ds = new long[n]; Arrays.fill(ds, Long.MAX_VALUE / 4); ds[s] = 0;
            PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0])); pq.add(new long[]{0, s});
            while (!pq.isEmpty()) { long[] t = pq.poll(); int u = (int) t[1]; if (t[0] > ds[u]) continue; for (int[] e : adj.get(u)) if (ds[u] + e[1] < ds[e[0]]) { ds[e[0]] = ds[u] + e[1]; pq.add(new long[]{ds[e[0]], e[0]}); } }
            d[s] = ds;
        }
        return pick(n, d, th);
    }

    static int findTheCity(int n, int[][] edges, int distanceThreshold) {
        long INF = Long.MAX_VALUE / 4;
        long[][] d = new long[n][n];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) { d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]); d[e[1]][e[0]] = d[e[0]][e[1]]; }
        for (int k = 0; k < n; k++) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        return pick(n, d, distanceThreshold);
    }

    public static void main(String[] args) {
        check("example 1", 3, findTheCity(4, new int[][]{{0, 1, 3}, {1, 2, 1}, {1, 3, 4}, {2, 3, 1}}, 4));
        check("example 2", 0, findTheCity(5, new int[][]{{0, 1, 2}, {0, 4, 8}, {1, 2, 3}, {1, 4, 2}, {2, 3, 1}, {3, 4, 1}}, 2));
        Random r = new Random(321);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(10)}).toArray(int[][]::new);
            int th = 1 + r.nextInt(15);
            same("random", viaDijkstra(n, e, th), findTheCity(n, e, th));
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
