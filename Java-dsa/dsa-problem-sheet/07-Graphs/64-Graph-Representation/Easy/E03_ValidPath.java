/*
 * ============================================================================
 *  EASY 03 : FIND IF PATH EXISTS IN GRAPH                     LeetCode #1971
 *  https://leetcode.com/problems/find-if-path-exists-in-graph/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java E03_ValidPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected graph with n nodes and an edge list. Is there a path source -> destination?
 *      n 3, [[0,1],[1,2],[2,0]], 0 -> 2 : true
 *
 *  HOW TO THINK ABOUT IT
 *    Build an adjacency list, then BFS/DFS from source with a visited array.
 *    Without building a list: repeatedly sweep the edge list spreading "reached" until nothing
 *    changes (Bellman-Ford-like) -> O(V · E).
 *    Union-find: union every edge, answer find(s) == find(d) — no adjacency list at all.
 *
 *  APPROACH 1 · REPEATED EDGE SWEEPS                     Time O(V · E)
 *  APPROACH 2 · ADJACENCY LIST + BFS (pattern)           Time O(V + E)  Space O(V + E)
 *  APPROACH 3 · UNION-FIND                               Time O(E α(V))  Space O(V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sweep: "Mark the source; keep passing over all edges marking the other end of any edge with a
 *            marked end, until a pass changes nothing."
 *    BFS:   "Adjacency list, then BFS from the source with a visited array."
 *    UF:    "Union each edge's endpoints; the two nodes are connected iff they share a root."
 *
 *  EDGE CASES   source == destination; no edges.
 * ============================================================================
 */

import java.util.*;

public class E03_ValidPath {

    static boolean sweeps(int n, int[][] edges, int s, int d) {
        boolean[] reached = new boolean[n]; reached[s] = true;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int[] e : edges) {
                if (reached[e[0]] && !reached[e[1]]) { reached[e[1]] = true; changed = true; }
                if (reached[e[1]] && !reached[e[0]]) { reached[e[0]] = true; changed = true; }
            }
        }
        return reached[d];
    }

    static boolean validPath(int n, int[][] edges, int source, int destination) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>(List.of(source));
        seen[source] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == destination) return true;
            for (int v : adj.get(u)) if (!seen[v]) { seen[v] = true; q.add(v); }
        }
        return false;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean viaUF(int n, int[][] edges, int s, int d) {
        parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int[] e : edges) parent[find(e[0])] = find(e[1]);
        return find(s) == find(d);
    }

    public static void main(String[] args) {
        check("example 1", true, validPath(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0, 2));
        check("example 2", false, validPath(6, new int[][]{{0, 1}, {0, 2}, {3, 5}, {5, 4}, {4, 3}}, 0, 5));
        Random r = new Random(236);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12), m = r.nextInt(n + 2);
            int[][] edges = new int[m][];
            for (int i = 0; i < m; i++) edges[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            int s = r.nextInt(n), d = r.nextInt(n);
            boolean want = sweeps(n, edges, s, d);
            same("bfs", want, validPath(n, edges, s, d));
            same("uf", want, viaUF(n, edges, s, d));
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
