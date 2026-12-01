/*
 * ============================================================================
 *  EASY 01 : FIND IF PATH EXISTS IN GRAPH  (revisited as BFS)   LeetCode #1971
 *  https://leetcode.com/problems/find-if-path-exists-in-graph/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java E01_ValidPath.java
 *  Full write-up (sweeps, BFS, union-find): 07-Graphs/64-Graph-Representation/Easy/E03_ValidPath.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    BFS answers more than yes/no: the ring in which the destination appears is the SHORTEST
 *    number of edges, and a parent array rebuilds that shortest path. This version returns the
 *    path (or empty) and is checked against a DFS that only tests reachability.
 *
 *  APPROACH 1 · DFS REACHABILITY                         Time O(V + E)
 *  APPROACH 2 · BFS WITH DISTANCE + PARENTS              Time O(V + E), gives a shortest path
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "BFS from the source records each node's parent when first discovered. If the destination is
 *     reached, walking parents back gives a path with the fewest edges."
 * ============================================================================
 */

import java.util.*;

public class E01_ValidPath {

    static List<List<Integer>> adj(int n, int[][] edges) {
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        return a;
    }

    static boolean dfs(List<List<Integer>> a, int u, int d, boolean[] seen) {
        if (u == d) return true;
        seen[u] = true;
        for (int v : a.get(u)) if (!seen[v] && dfs(a, v, d, seen)) return true;
        return false;
    }

    static List<Integer> shortestPath(int n, int[][] edges, int s, int d) {
        List<List<Integer>> a = adj(n, edges);
        int[] parent = new int[n]; Arrays.fill(parent, -2); parent[s] = -1;
        Deque<Integer> q = new ArrayDeque<>(List.of(s));
        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == d) break;
            for (int v : a.get(u)) if (parent[v] == -2) { parent[v] = u; q.add(v); }
        }
        if (parent[d] == -2) return List.of();
        LinkedList<Integer> path = new LinkedList<>();
        for (int v = d; v != -1; v = parent[v]) path.addFirst(v);
        return path;
    }

    static int bfsDist(List<List<Integer>> a, int s, int d) {
        int[] dist = new int[a.size()]; Arrays.fill(dist, -1); dist[s] = 0;
        Deque<Integer> q = new ArrayDeque<>(List.of(s));
        while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (dist[v] < 0) { dist[v] = dist[u] + 1; q.add(v); } }
        return dist[d];
    }

    public static void main(String[] args) {
        check("example 1", List.of(0, 2), shortestPath(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0, 2));
        check("example 2", List.of(), shortestPath(6, new int[][]{{0, 1}, {0, 2}, {3, 5}, {5, 4}, {4, 3}}, 0, 5));
        Random r = new Random(251);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12), m = r.nextInt(2 * n);
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++) edges[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            int s = r.nextInt(n), d = r.nextInt(n);
            List<List<Integer>> a = adj(n, edges);
            boolean reach = dfs(a, s, d, new boolean[n]);
            List<Integer> p = shortestPath(n, edges, s, d);
            same("reachable", reach, !p.isEmpty());
            if (reach) same("length is shortest", bfsDist(a, s, d), p.size() - 1);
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
