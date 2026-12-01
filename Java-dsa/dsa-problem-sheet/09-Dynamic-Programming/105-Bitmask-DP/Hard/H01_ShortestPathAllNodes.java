/*
 * ============================================================================
 *  HARD 01 : SHORTEST PATH VISITING ALL NODES                 LeetCode #847
 *  https://leetcode.com/problems/shortest-path-visiting-all-nodes/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java H01_ShortestPathAllNodes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Connected undirected graph with n <= 12 nodes (adjacency list). Length of the shortest walk that
 *    visits every node (start/end anywhere, nodes and edges may be revisited).
 *      [[1,2,3],[0],[0],[0]] -> 4        [[1],[0,2,4],[1,3,4],[2],[1,2]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Walk state = (current node, set of visited nodes). All edges cost 1 -> multi-source BFS over
 *    n · 2^n states, starting from every (i, {i}) at distance 0. First time any state has the full mask,
 *    that's the answer.
 *
 *  APPROACH 1 · ALL-PAIRS BFS DISTANCES + TRY EVERY VISIT ORDER   Time O(n! · n)
 *  APPROACH 2 · MULTI-SOURCE BFS OVER (node, mask) (best)         Time O(n^2 · 2^n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Revisits are allowed, so the walk is a shortest path in a bigger graph whose nodes are (where I am,
 *     what I've seen). BFS from all single-node starts at once; the first state with everything seen
 *     gives the answer."
 *
 *  EDGE CASES   n = 1 -> 0.
 * ============================================================================
 */

import java.util.*;

public class H01_ShortestPathAllNodes {

    static int brute(int[][] g) {
        int n = g.length; int[][] d = new int[n][];
        for (int s = 0; s < n; s++) { d[s] = new int[n]; Arrays.fill(d[s], -1); d[s][s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); for (int v : g[u]) if (d[s][v] < 0) { d[s][v] = d[s][u] + 1; q.add(v); } } }
        int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i;
        return permBest(perm, 0, d);
    }
    private static int permBest(int[] p, int i, int[][] d) {
        if (i == p.length) { int s = 0; for (int k = 1; k < p.length; k++) s += d[p[k - 1]][p[k]]; return s; }
        int best = Integer.MAX_VALUE;
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; best = Math.min(best, permBest(p, i + 1, d)); t = p[i]; p[i] = p[j]; p[j] = t; }
        return best;
    }

    static int shortestPathLength(int[][] graph) {
        int n = graph.length, full = (1 << n) - 1;
        boolean[][] seen = new boolean[n][1 << n];
        Deque<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) { q.add(new int[]{i, 1 << i}); seen[i][1 << i] = true; }
        for (int steps = 0; !q.isEmpty(); steps++)
            for (int k = q.size(); k > 0; k--) {
                int[] cur = q.poll();
                if (cur[1] == full) return steps;
                for (int v : graph[cur[0]]) { int nm = cur[1] | 1 << v; if (!seen[v][nm]) { seen[v][nm] = true; q.add(new int[]{v, nm}); } }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 4, shortestPathLength(new int[][]{{1, 2, 3}, {0}, {0}, {0}}));
        check("example 2", 4, shortestPathLength(new int[][]{{1}, {0, 2, 4}, {1, 3, 4}, {2}, {1, 2}}));
        check("single node", 0, shortestPathLength(new int[][]{{}}));
        Random r = new Random(526);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(7); List<Set<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new TreeSet<>());
            for (int v = 1; v < n; v++) { int u = r.nextInt(v); adj.get(u).add(v); adj.get(v).add(u); }          // spanning tree -> connected
            for (int e = r.nextInt(n + 1); e > 0; e--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) { adj.get(a).add(b); adj.get(b).add(a); } }
            int[][] g = new int[n][]; for (int i = 0; i < n; i++) g[i] = adj.get(i).stream().mapToInt(Integer::intValue).toArray();
            same("random", brute(g), shortestPathLength(g));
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
