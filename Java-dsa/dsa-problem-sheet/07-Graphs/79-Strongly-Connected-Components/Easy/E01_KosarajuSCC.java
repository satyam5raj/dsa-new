/*
 * ============================================================================
 *  EASY 01 : STRONGLY CONNECTED COMPONENTS (KOSARAJU'S ALGORITHM)   GeeksforGeeks
 *  https://www.geeksforgeeks.org/problems/strongly-connected-components-kosarajus-algo/1
 *  Stage 7 · Pattern 79 · Strongly Connected Components
 *  Run:  java E01_KosarajuSCC.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    Directed graph with V vertices (0..V-1) and an edge list. Return the number of strongly
 *    connected components.
 *      V 5, edges 1->0, 0->2, 2->1, 0->3, 3->4 -> 3   ({0,1,2}, {3}, {4})
 *
 *  HOW TO THINK ABOUT IT
 *    Kosaraju:
 *      1. DFS the graph; push each node when it FINISHES.
 *      2. Reverse every edge.
 *      3. Pop nodes in reverse finish order; each DFS on the reversed graph from an unvisited node
 *         collects exactly one SCC.
 *    Why: the node finishing last lies in a "source" SCC of the condensation; in the reversed graph
 *    that SCC becomes a sink, so the DFS can't leak into other components.
 *    Tarjan does it in one DFS with low-links.
 *
 *  APPROACH 1 · MUTUAL REACHABILITY FOR EVERY PAIR       Time O(V · (V + E))
 *  APPROACH 2 · KOSARAJU (pattern)                       Time O(V + E)
 *  APPROACH 3 · TARJAN                                   Time O(V + E), one pass
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "BFS from every node; u and v share an SCC iff each reaches the other."
 *    Kosaraju:"Finish order from a first DFS, then DFS the transposed graph in reverse finish order;
 *              every new tree is one component."
 *    Tarjan:  "Track discovery time and the lowest discovery reachable through the DFS subtree; when a
 *              node's low equals its discovery time, pop its whole component off the stack."
 *
 *  EDGE CASES   self-loops; isolated vertices (each its own SCC).
 * ============================================================================
 */

import java.util.*;

public class E01_KosarajuSCC {

    static List<List<Integer>> graph(int V, int[][] edges, boolean rev) { List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < V; i++) g.add(new ArrayList<>()); for (int[] e : edges) if (rev) g.get(e[1]).add(e[0]); else g.get(e[0]).add(e[1]); return g; }

    static int brute(int V, int[][] edges) {
        List<List<Integer>> g = graph(V, edges, false);
        boolean[][] reach = new boolean[V][];
        for (int s = 0; s < V; s++) { boolean[] seen = new boolean[V]; seen[s] = true; Deque<Integer> st = new ArrayDeque<>(List.of(s)); while (!st.isEmpty()) for (int v : g.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); } reach[s] = seen; }
        boolean[] done = new boolean[V]; int count = 0;
        for (int u = 0; u < V; u++) { if (done[u]) continue; count++; for (int v = 0; v < V; v++) if (reach[u][v] && reach[v][u]) done[v] = true; }
        return count;
    }

    static int kosaraju(int V, int[][] edges) {
        List<List<Integer>> g = graph(V, edges, false), rg = graph(V, edges, true);
        boolean[] seen = new boolean[V];
        Deque<Integer> finish = new ArrayDeque<>();
        for (int s = 0; s < V; s++) if (!seen[s]) dfs1(g, s, seen, finish);
        Arrays.fill(seen, false);
        int count = 0;
        while (!finish.isEmpty()) {
            int s = finish.pop();                                        // latest finisher first
            if (seen[s]) continue;
            count++;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) for (int v : rg.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
        }
        return count;
    }
    private static void dfs1(List<List<Integer>> g, int s, boolean[] seen, Deque<Integer> finish) {   // iterative post-order
        Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{s, 0}); seen[s] = true;
        while (!st.isEmpty()) {
            int[] top = st.peek(); int u = top[0];
            if (top[1] < g.get(u).size()) { int v = g.get(u).get(top[1]++); if (!seen[v]) { seen[v] = true; st.push(new int[]{v, 0}); } }
            else { st.pop(); finish.push(u); }
        }
    }

    static int timer, sccs;
    static int[] disc, low; static boolean[] onStack; static Deque<Integer> stack;
    static int tarjan(int V, int[][] edges) {
        List<List<Integer>> g = graph(V, edges, false);
        disc = new int[V]; low = new int[V]; onStack = new boolean[V]; stack = new ArrayDeque<>();
        Arrays.fill(disc, -1); timer = 0; sccs = 0;
        for (int u = 0; u < V; u++) if (disc[u] == -1) strong(g, u);
        return sccs;
    }
    private static void strong(List<List<Integer>> g, int u) {
        disc[u] = low[u] = timer++; stack.push(u); onStack[u] = true;
        for (int v : g.get(u)) {
            if (disc[v] == -1) { strong(g, v); low[u] = Math.min(low[u], low[v]); }
            else if (onStack[v]) low[u] = Math.min(low[u], disc[v]);
        }
        if (low[u] == disc[u]) { sccs++; int x; do { x = stack.pop(); onStack[x] = false; } while (x != u); }
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 0}, {0, 2}, {2, 1}, {0, 3}, {3, 4}};
        check("example kosaraju", 3, kosaraju(5, ex));
        check("example tarjan", 3, tarjan(5, ex));
        Random r = new Random(338);
        for (int t = 0; t < 300; t++) {
            int V = 1 + r.nextInt(10), m = r.nextInt(3 * V);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{r.nextInt(V), r.nextInt(V)};
            int want = brute(V, e);
            same("kosaraju", want, kosaraju(V, e));
            same("tarjan", want, tarjan(V, e));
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
