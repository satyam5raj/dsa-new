/*
 * ============================================================================
 *  HARD 02 : REACHABLE NODES IN SUBDIVIDED GRAPH              LeetCode #882
 *  https://leetcode.com/problems/reachable-nodes-in-subdivided-graph/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java H02_ReachableSubdivided.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected edges [u, v, cnt]: the edge is subdivided by cnt new nodes (cnt + 1 unit steps).
 *    Starting at node 0 with maxMoves steps, how many nodes (original + new) are reachable?
 *    cnt up to 10^4, 10^4 edges -> expanding everything = 10^8 nodes.
 *      [[0,1,10],[0,2,1],[1,2,2]], maxMoves 6, n 3 -> 13
 *
 *  HOW TO THINK ABOUT IT
 *    Run Dijkstra on ORIGINAL nodes with edge weight cnt + 1 -> dist[]. Then:
 *      originals reachable: dist[v] <= maxMoves
 *      on edge (u, v, cnt): from u we can walk a = max(0, maxMoves - dist[u]) new nodes, from v
 *        b = max(0, maxMoves - dist[v]); the edge contributes min(cnt, a + b) (don't double count).
 *    Brute (small cnt): build the full subdivided graph and BFS.
 *
 *  APPROACH 1 · EXPAND ALL NEW NODES + BFS               Time O(Σ cnt + E)
 *  APPROACH 2 · DIJKSTRA ON ORIGINALS + EDGE ACCOUNTING (best)   Time O(E log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Materialise every new node and BFS up to maxMoves."
 *    Dijk:  "Shortest distances among original nodes only (weights cnt + 1). Each subdivided edge is
 *            covered from both ends by the leftover moves; cap the sum at cnt."
 *
 *  EDGE CASES   maxMoves 0 -> 1; unreachable original nodes; cnt = 0 edges.
 * ============================================================================
 */

import java.util.*;

public class H02_ReachableSubdivided {

    static int brute(int[][] edges, int maxMoves, int n) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        int id = n;
        for (int[] e : edges) {
            int prev = e[0];
            for (int k = 0; k < e[2]; k++) { a.add(new ArrayList<>()); a.get(prev).add(id); a.get(id).add(prev); prev = id++; }
            a.get(prev).add(e[1]); a.get(e[1]).add(prev);
        }
        int[] d = new int[id]; Arrays.fill(d, -1); d[0] = 0;
        Deque<Integer> q = new ArrayDeque<>(List.of(0)); int count = 0;
        while (!q.isEmpty()) { int u = q.poll(); count++; if (d[u] == maxMoves) continue; for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
        return count;
    }

    static int reachableNodes(int[][] edges, int maxMoves, int n) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2] + 1}); adj.get(e[1]).add(new int[]{e[0], e[2] + 1}); }
        long[] dist = new long[n]; Arrays.fill(dist, Long.MAX_VALUE); dist[0] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((x, y) -> Long.compare(x[0], y[0]));
        pq.add(new long[]{0, 0});
        while (!pq.isEmpty()) {
            long[] top = pq.poll(); int u = (int) top[1];
            if (top[0] > dist[u]) continue;
            for (int[] e : adj.get(u)) { long nd = dist[u] + e[1]; if (nd < dist[e[0]]) { dist[e[0]] = nd; pq.add(new long[]{nd, e[0]}); } }
        }
        int count = 0;
        for (int v = 0; v < n; v++) if (dist[v] <= maxMoves) count++;
        for (int[] e : edges) {
            long a = dist[e[0]] == Long.MAX_VALUE ? 0 : Math.max(0, maxMoves - dist[e[0]]);
            long b = dist[e[1]] == Long.MAX_VALUE ? 0 : Math.max(0, maxMoves - dist[e[1]]);
            count += (int) Math.min(e[2], a + b);
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 13, reachableNodes(new int[][]{{0, 1, 10}, {0, 2, 1}, {1, 2, 2}}, 6, 3));
        check("example 2", 23, reachableNodes(new int[][]{{0, 1, 4}, {1, 2, 6}, {0, 2, 8}, {1, 3, 1}}, 10, 4));
        check("example 3", 1, reachableNodes(new int[][]{{1, 2, 4}, {1, 4, 5}, {1, 3, 1}, {2, 3, 4}, {3, 4, 5}}, 17, 5));
        Random r = new Random(314);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), r.nextInt(6)}).toArray(int[][]::new);
            int moves = r.nextInt(12);
            same("random", brute(e, moves, n), reachableNodes(e, moves, n));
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
