/*
 * ============================================================================
 *  MEDIUM 02 : NECESSARY ROADS                                CSES #2076
 *  https://cses.fi/problemset/task/2076
 *  Stage 7 · Pattern 80 · Bridges and Articulation Points
 *  Run:  java M02_NecessaryRoads.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n ≤ 10^5 cities, m ≤ 2·10^5 two-way roads, connected. Find every road whose removal makes some
 *    cities unreachable (bridges).
 *
 *  HOW TO THINK ABOUT IT
 *    Same as LC 1192, but CSES graphs can be a 10^5-long path: recursive DFS overflows Java's stack.
 *    -> ITERATIVE Tarjan: an explicit stack of (node, parent edge, next neighbour index); when a node
 *    is popped (all neighbours done), push its low value into its parent and test the bridge condition
 *    on that tree edge.
 *
 *  APPROACH 1 · RECURSIVE TARJAN                          Time O(n + m), stack depth O(n) (risky)
 *  APPROACH 2 · ITERATIVE TARJAN (best for big inputs)    Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Bridges via low-link, but with an explicit stack: when I finish a child I update the parent's low
 *     and check low[child] > disc[parent]. That avoids recursion depth limits on long paths."
 *
 *  EDGE CASES   path of 10^5 cities (every road necessary); parallel roads are never bridges.
 * ============================================================================
 */

import java.util.*;

public class M02_NecessaryRoads {

    static int timer; static int[] disc, low;
    static List<int[]> recursive(int n, int[][] roads) {
        List<List<int[]>> adj = adj(n, roads);
        disc = new int[n + 1]; low = new int[n + 1]; Arrays.fill(disc, -1); timer = 0;
        List<int[]> res = new ArrayList<>(); rec(adj, 1, -1, roads, res); return canon(res);
    }
    private static void rec(List<List<int[]>> adj, int u, int pe, int[][] roads, List<int[]> res) {
        disc[u] = low[u] = timer++;
        for (int[] e : adj.get(u)) { if (e[1] == pe) continue; if (disc[e[0]] == -1) { rec(adj, e[0], e[1], roads, res); low[u] = Math.min(low[u], low[e[0]]); if (low[e[0]] > disc[u]) res.add(roads[e[1]]); } else low[u] = Math.min(low[u], disc[e[0]]); }
    }
    static List<List<int[]>> adj(int n, int[][] roads) { List<List<int[]>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int i = 0; i < roads.length; i++) { a.get(roads[i][0]).add(new int[]{roads[i][1], i}); a.get(roads[i][1]).add(new int[]{roads[i][0], i}); } return a; }

    static List<int[]> necessaryRoads(int n, int[][] roads) {
        List<List<int[]>> adj = adj(n, roads);
        int[] d = new int[n + 1], lo = new int[n + 1], parentEdge = new int[n + 1], next = new int[n + 1];
        Arrays.fill(d, -1);
        List<int[]> res = new ArrayList<>();
        int t = 0;
        Deque<Integer> st = new ArrayDeque<>();
        st.push(1); d[1] = lo[1] = t++; parentEdge[1] = -1;
        while (!st.isEmpty()) {
            int u = st.peek();
            if (next[u] < adj.get(u).size()) {
                int[] e = adj.get(u).get(next[u]++);
                if (e[1] == parentEdge[u]) continue;
                if (d[e[0]] == -1) { d[e[0]] = lo[e[0]] = t++; parentEdge[e[0]] = e[1]; st.push(e[0]); }
                else lo[u] = Math.min(lo[u], d[e[0]]);
            } else {
                st.pop();
                if (parentEdge[u] >= 0) {
                    int[] pr = roads[parentEdge[u]]; int p = pr[0] == u ? pr[1] : pr[0];
                    lo[p] = Math.min(lo[p], lo[u]);
                    if (lo[u] > d[p]) res.add(pr);
                }
            }
        }
        return canon(res);
    }

    static List<int[]> canon(List<int[]> x) { List<int[]> c = new ArrayList<>(); for (int[] e : x) c.add(new int[]{Math.min(e[0], e[1]), Math.max(e[0], e[1])}); c.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]); return c; }

    public static void main(String[] args) {
        check("example", "[[3, 4], [3, 5]]", Arrays.deepToString(necessaryRoads(5, new int[][]{{1, 2}, {1, 3}, {2, 3}, {3, 4}, {3, 5}}).toArray(new int[0][])));
        int n = 100000; int[][] path = new int[n - 1][]; for (int i = 1; i < n; i++) path[i - 1] = new int[]{i, i + 1};
        check("100000-city path: all roads necessary (iterative)", n - 1, necessaryRoads(n, path).size());
        Random r = new Random(344);
        for (int t = 0; t < 300; t++) {
            int m = 2 + r.nextInt(9);
            List<int[]> e = new ArrayList<>();
            for (int v = 2; v <= m; v++) e.add(new int[]{1 + r.nextInt(v - 1), v});
            for (int k = r.nextInt(m); k > 0; k--) { int a = 1 + r.nextInt(m), b = 1 + r.nextInt(m); if (a != b) e.add(new int[]{a, b}); }
            int[][] roads = e.toArray(new int[0][]);
            same("random", Arrays.deepToString(recursive(m, roads).toArray(new int[0][])), Arrays.deepToString(necessaryRoads(m, roads).toArray(new int[0][])));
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
