/*
 * ============================================================================
 *  EASY 01 : ARTICULATION POINT - I                           GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/articulation-point-1/1
 *  Stage 7 · Pattern 80 · Bridges and Articulation Points
 *  Run:  java E01_ArticulationPoints.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    Undirected graph with V vertices (0..V-1), adjacency lists. Return all articulation points in
 *    increasing order, or [-1] if there are none. (A vertex is an articulation point if removing it
 *    increases the number of connected components.)
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: remove each vertex, count components, compare -> O(V · (V + E)).
 *    Tarjan: DFS with disc/low. Non-root u is a cut vertex if some child v has low[v] >= disc[u]
 *    (v's subtree can't reach strictly above u without passing through u). The DFS root is a cut
 *    vertex iff it has >= 2 children in the DFS tree.
 *
 *  APPROACH 1 · REMOVE EACH VERTEX + COUNT COMPONENTS    Time O(V · (V + E))
 *  APPROACH 2 · TARJAN LOW-LINK (best)                   Time O(V + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Delete a vertex, recount components, put it back."
 *    Tarjan: "low[v] is the earliest discovered vertex reachable from v's subtree with one back edge.
 *             If a child's low is not above u, cutting u isolates that subtree. Roots are special:
 *             they're cut vertices only with two or more DFS children."
 *
 *  EDGE CASES   disconnected input (start DFS from every vertex); no articulation points -> [-1].
 * ============================================================================
 */

import java.util.*;

public class E01_ArticulationPoints {

    static int components(int V, List<List<Integer>> adj, int removed) {
        boolean[] seen = new boolean[V]; int c = 0;
        if (removed >= 0) seen[removed] = true;
        for (int s = 0; s < V; s++) {
            if (seen[s]) continue; c++;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) for (int v : adj.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
        }
        return c;
    }
    static List<Integer> brute(int V, List<List<Integer>> adj) {
        int base = components(V, adj, -1);
        List<Integer> res = new ArrayList<>();
        for (int u = 0; u < V; u++) if (components(V, adj, u) > base) res.add(u);     // removing u: base - 1 + pieces
        return res.isEmpty() ? List.of(-1) : res;
    }

    static int timer; static int[] disc, low; static boolean[] isCut;
    static List<Integer> articulationPoints(int V, List<List<Integer>> adj) {
        disc = new int[V]; low = new int[V]; isCut = new boolean[V];
        Arrays.fill(disc, -1); timer = 0;
        for (int s = 0; s < V; s++) if (disc[s] == -1) dfs(adj, s, -1);
        List<Integer> res = new ArrayList<>();
        for (int u = 0; u < V; u++) if (isCut[u]) res.add(u);
        return res.isEmpty() ? List.of(-1) : res;
    }
    private static void dfs(List<List<Integer>> adj, int u, int parent) {
        disc[u] = low[u] = timer++;
        int children = 0;
        for (int v : adj.get(u)) {
            if (v == parent) continue;
            if (disc[v] == -1) {
                children++;
                dfs(adj, v, u);
                low[u] = Math.min(low[u], low[v]);
                if (parent != -1 && low[v] >= disc[u]) isCut[u] = true;
            } else low[u] = Math.min(low[u], disc[v]);
        }
        if (parent == -1 && children >= 2) isCut[u] = true;
    }

    static List<List<Integer>> adj(int V, int[][] edges) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < V; i++) a.add(new ArrayList<>()); for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }

    public static void main(String[] args) {
        check("example 1", List.of(1, 4), articulationPoints(5, adj(5, new int[][]{{0, 1}, {1, 4}, {4, 3}, {4, 2}, {2, 3}})));
        check("example 2 (none)", List.of(-1), articulationPoints(4, adj(4, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}})));
        Random r = new Random(342);
        for (int t = 0; t < 300; t++) {
            int V = 1 + r.nextInt(9);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * V); k > 0; k--) { int a = r.nextInt(V), b = r.nextInt(V); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", brute(V, adj(V, e)), articulationPoints(V, adj(V, e)));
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
