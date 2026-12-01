/*
 * ============================================================================
 *  MEDIUM 01 : IS GRAPH BIPARTITE?                            LeetCode #785
 *  https://leetcode.com/problems/is-graph-bipartite/
 *  Stage 7 · Pattern 70 · Bipartite Graph
 *  Run:  java M01_IsBipartite.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected graph as adjacency lists (may be disconnected). Bipartite?
 *      [[1,2,3],[0,2],[0,1,3],[0,2]] -> false      [[1,3],[0,2],[1,3],[0,2]] -> true
 *
 *  HOW TO THINK ABOUT IT
 *    BFS 2-colouring per component (don't forget components not containing node 0).
 *    Union-find view: for each node u, all its neighbours must end up on the SAME side, which must
 *    differ from u's side -> union all neighbours of u together; if u is in the same set as any
 *    neighbour, it's not bipartite.
 *
 *  APPROACH 1 · TRY ALL 2^n COLOURINGS                    Time O(2^n · E)
 *  APPROACH 2 · BFS COLOURING (pattern)                   Time O(V + E)
 *  APPROACH 3 · UNION-FIND OF EACH NODE'S NEIGHBOURS      Time O(E α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Colour a start node, alternate along edges; a same-coloured neighbour means an odd cycle."
 *    UF:  "Neighbours of u share a side opposite u, so I union them together and check that u never
 *          lands in their set."
 *
 *  EDGE CASES   isolated nodes; disconnected components.
 * ============================================================================
 */

import java.util.*;

public class M01_IsBipartite {

    static boolean brute(int[][] g) {
        int n = g.length;
        for (int mask = 0; mask < (1 << n); mask++) {
            boolean ok = true;
            for (int u = 0; u < n && ok; u++) for (int v : g[u]) if ((mask >> u & 1) == (mask >> v & 1)) { ok = false; break; }
            if (ok) return true;
        }
        return false;
    }

    static boolean isBipartite(int[][] graph) {
        int n = graph.length;
        int[] color = new int[n];
        Arrays.fill(color, -1);
        for (int s = 0; s < n; s++) {
            if (color[s] != -1) continue;
            color[s] = 0;
            Deque<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : graph[u]) {
                    if (color[v] == -1) { color[v] = 1 - color[u]; q.add(v); }
                    else if (color[v] == color[u]) return false;
                }
            }
        }
        return true;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean viaUF(int[][] g) {
        int n = g.length; parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int u = 0; u < n; u++) {
            for (int v : g[u]) {
                if (find(u) == find(v)) return false;
                parent[find(v)] = find(g[u][0]);                     // all neighbours into one set
            }
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", false, isBipartite(new int[][]{{1, 2, 3}, {0, 2}, {0, 1, 3}, {0, 2}}));
        check("example 2", true, isBipartite(new int[][]{{1, 3}, {0, 2}, {1, 3}, {0, 2}}));
        Random r = new Random(287);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            List<Set<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new TreeSet<>());
            for (int k = r.nextInt(n + 3); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) { adj.get(a).add(b); adj.get(b).add(a); } }
            int[][] g = new int[n][]; for (int i = 0; i < n; i++) g[i] = adj.get(i).stream().mapToInt(Integer::intValue).toArray();
            boolean want = brute(g);
            same("bfs", want, isBipartite(g));
            same("uf", want, viaUF(g));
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
