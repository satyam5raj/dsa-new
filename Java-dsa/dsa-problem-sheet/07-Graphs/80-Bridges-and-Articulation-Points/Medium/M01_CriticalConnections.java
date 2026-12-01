/*
 * ============================================================================
 *  MEDIUM 01 : CRITICAL CONNECTIONS IN A NETWORK              LeetCode #1192
 *  https://leetcode.com/problems/critical-connections-in-a-network/
 *  Stage 7 · Pattern 80 · Bridges and Articulation Points
 *  Run:  java M01_CriticalConnections.java
 * ============================================================================
 *
 *  PROBLEM
 *    Connected undirected network of n servers (n ≤ 10^5). Return every connection whose removal
 *    disconnects some servers (the bridges), in any order.
 *      n 4, [[0,1],[1,2],[2,0],[1,3]] -> [[1,3]]
 *
 *  HOW TO THINK ABOUT IT
 *    An edge on a cycle is never a bridge; bridges are exactly the edges on no cycle.
 *    Tarjan: tree edge u -> v is a bridge iff low[v] > disc[u] (v's subtree has no back edge to u or
 *    above). Skip the PARENT EDGE by id (robust to parallel edges).
 *
 *  APPROACH 1 · REMOVE EACH EDGE + CONNECTIVITY CHECK     Time O(E · (V + E))
 *  APPROACH 2 · TARJAN BRIDGES (best)                     Time O(V + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Drop each connection and check whether everything is still reachable."
 *    Tarjan: "In the DFS tree, a tree edge is a bridge when the child's subtree can't reach the parent
 *             or anything earlier through a back edge — low[child] > disc[parent]."
 *
 *  EDGE CASES   a tree (every edge is a bridge); a single cycle (none).
 * ============================================================================
 */

import java.util.*;

public class M01_CriticalConnections {

    static boolean connectedWithout(int n, List<List<Integer>> c, int skip) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int i = 0; i < c.size(); i++) if (i != skip) { a.get(c.get(i).get(0)).add(c.get(i).get(1)); a.get(c.get(i).get(1)).add(c.get(i).get(0)); }
        boolean[] seen = new boolean[n]; seen[0] = true; Deque<Integer> st = new ArrayDeque<>(List.of(0)); int cnt = 1;
        while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; cnt++; st.push(v); }
        return cnt == n;
    }
    static List<List<Integer>> brute(int n, List<List<Integer>> c) {
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < c.size(); i++) if (!connectedWithout(n, c, i)) res.add(c.get(i));
        return canon(res);
    }

    static int timer; static int[] disc, low;
    static List<List<Integer>> criticalConnections(int n, List<List<Integer>> connections) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < connections.size(); i++) { int a = connections.get(i).get(0), b = connections.get(i).get(1); adj.get(a).add(new int[]{b, i}); adj.get(b).add(new int[]{a, i}); }
        disc = new int[n]; low = new int[n]; Arrays.fill(disc, -1); timer = 0;
        List<List<Integer>> res = new ArrayList<>();
        dfs(adj, 0, -1, connections, res);
        return canon(res);
    }
    private static void dfs(List<List<int[]>> adj, int u, int parentEdge, List<List<Integer>> c, List<List<Integer>> res) {
        disc[u] = low[u] = timer++;
        for (int[] e : adj.get(u)) {
            if (e[1] == parentEdge) continue;
            if (disc[e[0]] == -1) {
                dfs(adj, e[0], e[1], c, res);
                low[u] = Math.min(low[u], low[e[0]]);
                if (low[e[0]] > disc[u]) res.add(c.get(e[1]));
            } else low[u] = Math.min(low[u], disc[e[0]]);
        }
    }

    static List<List<Integer>> canon(List<List<Integer>> x) { List<List<Integer>> c = new ArrayList<>(); for (List<Integer> e : x) c.add(List.of(Math.min(e.get(0), e.get(1)), Math.max(e.get(0), e.get(1)))); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(1, 3)), criticalConnections(4, List.of(List.of(0, 1), List.of(1, 2), List.of(2, 0), List.of(1, 3))));
        check("example 2", List.of(List.of(0, 1)), criticalConnections(2, List.of(List.of(0, 1))));
        Random r = new Random(343);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            Set<List<Integer>> s = new LinkedHashSet<>();
            for (int v = 1; v < n; v++) s.add(List.of(r.nextInt(v), v));
            for (int k = r.nextInt(n); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            List<List<Integer>> c = new ArrayList<>(s);
            same("random", brute(n, c), criticalConnections(n, c));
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
