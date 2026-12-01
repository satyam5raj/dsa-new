/*
 * ============================================================================
 *  MIXED 07 : NUMBER OF RESTRICTED PATHS FROM FIRST TO LAST NODE   LeetCode #1786
 *  https://leetcode.com/problems/number-of-restricted-paths-from-first-to-last-node/
 *  Stage 7 · Mixed Test   ->  PATTERN: Dijkstra + DP on the distance DAG
 *  Run:  java X07_RestrictedPaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected weighted graph, nodes 1..n. Let d(x) = shortest distance from x to n. A restricted
 *    path 1 = z0, z1, ..., zk = n has d(z_i) > d(z_{i+1}) for every step. Count them mod 1e9+7.
 *      n 5, edges [[1,2,3],[1,3,3],[2,3,1],[1,4,2],[5,2,2],[3,5,1],[5,4,10]] -> 3
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Distance to n strictly decreases along the path" -> (1) Dijkstra FROM n to get d(); (2) edges
 *    u -> v with d(u) > d(v) form a DAG (strictly decreasing values can't cycle); count paths 1 -> n in
 *    that DAG with DP in increasing d order:  ways[n] = 1, ways[u] = Σ ways[v] over neighbours v with
 *    d(v) < d(u).
 *
 *  APPROACH 1 · DFS OVER ALL RESTRICTED PATHS (no memo)   exponential
 *  APPROACH 2 · DIJKSTRA FROM n + DP SORTED BY DISTANCE (best)   Time O(E log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Get distances to n with Dijkstra. Restricted moves always go to a strictly closer node, so they
 *     form a DAG. Processing nodes from closest to farthest, each node's count is the sum of counts
 *     of its strictly closer neighbours; the answer is ways[1]."
 *
 *  EDGE CASES   n = 1 -> 1; modulo.
 * ============================================================================
 */

import java.util.*;

public class X07_RestrictedPaths {

    static final long MOD = 1_000_000_007L;

    static long[] dist(int n, List<List<int[]>> adj) {
        long[] d = new long[n + 1]; Arrays.fill(d, Long.MAX_VALUE); d[n] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0])); pq.add(new long[]{0, n});
        while (!pq.isEmpty()) { long[] t = pq.poll(); int u = (int) t[1]; if (t[0] > d[u]) continue; for (int[] e : adj.get(u)) if (d[u] + e[1] < d[e[0]]) { d[e[0]] = d[u] + e[1]; pq.add(new long[]{d[e[0]], e[0]}); } }
        return d;
    }
    static List<List<int[]>> adj(int n, int[][] edges) { List<List<int[]>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] e : edges) { a.get(e[0]).add(new int[]{e[1], e[2]}); a.get(e[1]).add(new int[]{e[0], e[2]}); } return a; }

    static long brute(int n, int[][] edges) {
        List<List<int[]>> a = adj(n, edges); long[] d = dist(n, a);
        return count(a, d, 1, n) % MOD;
    }
    private static long count(List<List<int[]>> a, long[] d, int u, int n) {
        if (u == n) return 1;
        long s = 0; for (int[] e : a.get(u)) if (d[e[0]] < d[u]) s += count(a, d, e[0], n); return s;
    }

    static int countRestrictedPaths(int n, int[][] edges) {
        List<List<int[]>> a = adj(n, edges);
        long[] d = dist(n, a);
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i + 1;
        Arrays.sort(order, Comparator.comparingLong(v -> d[v]));      // closest to n first
        long[] ways = new long[n + 1];
        ways[n] = 1;
        for (int u : order) {
            if (u == n) continue;
            for (int[] e : a.get(u)) if (d[e[0]] < d[u]) ways[u] = (ways[u] + ways[e[0]]) % MOD;
        }
        return (int) ways[1];
    }

    public static void main(String[] args) {
        check("example 1", 3, countRestrictedPaths(5, new int[][]{{1, 2, 3}, {1, 3, 3}, {2, 3, 1}, {1, 4, 2}, {5, 2, 2}, {3, 5, 1}, {5, 4, 10}}));
        check("example 2", 1, countRestrictedPaths(7, new int[][]{{1, 3, 1}, {4, 1, 2}, {7, 3, 4}, {2, 5, 3}, {5, 6, 1}, {6, 7, 2}, {7, 5, 3}, {2, 6, 4}}));
        Random r = new Random(357);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(7);
            Set<List<Integer>> s = new HashSet<>();
            for (int v = 2; v <= n; v++) s.add(List.of(1 + r.nextInt(v - 1), v));
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(5)}).toArray(int[][]::new);
            same("random", brute(n, e), (long) countRestrictedPaths(n, e));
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
