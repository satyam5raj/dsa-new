/*
 * ============================================================================
 *  MIXED 08 : SHORTEST CYCLE IN A GRAPH                       LeetCode #2608
 *  https://leetcode.com/problems/shortest-cycle-in-a-graph/
 *  Stage 7 · Mixed Test   ->  PATTERN: BFS from every node (cycle detection)
 *  Run:  java X08_ShortestCycle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected simple graph, n ≤ 1000, E ≤ 1000. Length of the shortest cycle, or -1.
 *      n 7, [[0,1],[1,2],[2,0],[3,4],[4,5],[5,6],[6,3]] -> 3
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Shortest + unweighted + small n -> BFS. From a source s, the first NON-TREE edge (u, v) seen
 *    (v visited, v != parent[u]) closes a cycle of length dist[u] + dist[v] + 1 through or near s. Taking
 *    the minimum over all sources gives the girth (the source on the shortest cycle reports it exactly;
 *    other sources only report values >= some real cycle's length).
 *
 *  APPROACH 1 · FOR EACH EDGE (u, v), REMOVE IT AND BFS u -> v: cycle = dist + 1   Time O(E · (V + E))
 *  APPROACH 2 · BFS FROM EVERY NODE, NON-TREE EDGE CHECK (best)   Time O(V · (V + E))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Edge: "A cycle through edge (u, v) is that edge plus the shortest u–v path avoiding it; minimise
 *           over edges."
 *    BFS:  "BFS from each node with parents; any edge to an already-visited non-parent node closes a
 *           cycle of length dist[u] + dist[v] + 1. The minimum over all starts is the shortest cycle."
 *
 *  EDGE CASES   forest -> -1.
 * ============================================================================
 */

import java.util.*;

public class X08_ShortestCycle {

    static int viaEdgeRemoval(int n, int[][] edges) {
        int best = Integer.MAX_VALUE;
        for (int skip = 0; skip < edges.length; skip++) {
            List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
            for (int i = 0; i < edges.length; i++) if (i != skip) { a.get(edges[i][0]).add(edges[i][1]); a.get(edges[i][1]).add(edges[i][0]); }
            int[] d = new int[n]; Arrays.fill(d, -1); d[edges[skip][0]] = 0;
            Deque<Integer> q = new ArrayDeque<>(List.of(edges[skip][0]));
            while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
            if (d[edges[skip][1]] >= 0) best = Math.min(best, d[edges[skip][1]] + 1);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int findShortestCycle(int n, int[][] edges) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int best = Integer.MAX_VALUE;
        for (int s = 0; s < n; s++) {
            int[] dist = new int[n], parent = new int[n];
            Arrays.fill(dist, -1); dist[s] = 0; parent[s] = -1;
            Deque<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : a.get(u)) {
                    if (dist[v] == -1) { dist[v] = dist[u] + 1; parent[v] = u; q.add(v); }
                    else if (v != parent[u]) best = Math.min(best, dist[u] + dist[v] + 1);   // non-tree edge
                }
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    public static void main(String[] args) {
        check("example 1", 3, findShortestCycle(7, new int[][]{{0, 1}, {1, 2}, {2, 0}, {3, 4}, {4, 5}, {5, 6}, {6, 3}}));
        check("example 2", -1, findShortestCycle(4, new int[][]{{0, 1}, {0, 2}}));
        Random r = new Random(358);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int x = r.nextInt(n), y = r.nextInt(n); if (x != y) s.add(List.of(Math.min(x, y), Math.max(x, y))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", viaEdgeRemoval(n, e), findShortestCycle(n, e));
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
