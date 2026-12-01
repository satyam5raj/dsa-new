/*
 * ============================================================================
 *  MEDIUM 03 : NECESSARY CITIES                               CSES #2077
 *  https://cses.fi/problemset/task/2077
 *  Stage 7 · Pattern 80 · Bridges and Articulation Points
 *  Run:  java M03_NecessaryCities.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n ≤ 10^5 cities, m roads, connected. Find all cities whose removal disconnects the remaining
 *    cities (articulation points), sorted.
 *
 *  HOW TO THINK ABOUT IT
 *    Articulation points with ITERATIVE Tarjan (deep paths). When child v finishes under parent p:
 *      low[p] = min(low[p], low[v]);  if p is not the root and low[v] >= disc[p] -> p is a cut vertex.
 *    Root: cut vertex iff it has >= 2 DFS children.
 *
 *  APPROACH 1 · REMOVE EACH CITY + BFS                    Time O(n · (n + m))
 *  APPROACH 2 · ITERATIVE TARJAN (best)                   Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Low-link articulation points, written iteratively: finishing a child updates the parent's low and
 *     checks low[child] ≥ disc[parent]; the root needs two DFS children."
 *
 *  EDGE CASES   path graph (every inner city); cycle (none); n = 2 (none).
 * ============================================================================
 */

import java.util.*;

public class M03_NecessaryCities {

    static List<List<Integer>> adj(int n, int[][] roads) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] e : roads) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }

    static List<Integer> brute(int n, int[][] roads) {
        List<List<Integer>> a = adj(n, roads); List<Integer> res = new ArrayList<>();
        for (int x = 1; x <= n; x++) {
            int start = x == 1 ? 2 : 1; if (start > n) continue;
            boolean[] seen = new boolean[n + 1]; seen[x] = true; seen[start] = true; int cnt = 1;
            Deque<Integer> st = new ArrayDeque<>(List.of(start));
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; cnt++; st.push(v); }
            if (cnt < n - 1) res.add(x);
        }
        return res;
    }

    static List<Integer> necessaryCities(int n, int[][] roads) {
        List<List<Integer>> a = adj(n, roads);
        int[] d = new int[n + 1], lo = new int[n + 1], par = new int[n + 1], next = new int[n + 1];
        Arrays.fill(d, -1);
        boolean[] cut = new boolean[n + 1];
        int t = 0, rootChildren = 0;
        Deque<Integer> st = new ArrayDeque<>();
        st.push(1); d[1] = lo[1] = t++; par[1] = 0;
        while (!st.isEmpty()) {
            int u = st.peek();
            if (next[u] < a.get(u).size()) {
                int v = a.get(u).get(next[u]++);
                if (v == par[u]) continue;
                if (d[v] == -1) { d[v] = lo[v] = t++; par[v] = u; if (u == 1) rootChildren++; st.push(v); }
                else lo[u] = Math.min(lo[u], d[v]);
            } else {
                st.pop();
                int p = par[u];
                if (p != 0) {
                    lo[p] = Math.min(lo[p], lo[u]);
                    if (p != 1 && lo[u] >= d[p]) cut[p] = true;
                }
            }
        }
        if (rootChildren >= 2) cut[1] = true;
        List<Integer> res = new ArrayList<>();
        for (int v = 1; v <= n; v++) if (cut[v]) res.add(v);
        return res;
    }

    public static void main(String[] args) {
        check("example", List.of(3), necessaryCities(5, new int[][]{{1, 2}, {1, 3}, {2, 3}, {3, 4}, {3, 5}}));
        int n = 100000; int[][] path = new int[n - 1][]; for (int i = 1; i < n; i++) path[i - 1] = new int[]{i, i + 1};
        check("100000-city path: inner cities (iterative)", n - 2, necessaryCities(n, path).size());
        Random r = new Random(345);
        for (int t = 0; t < 300; t++) {
            int m = 2 + r.nextInt(9);
            List<int[]> e = new ArrayList<>();
            for (int v = 2; v <= m; v++) e.add(new int[]{1 + r.nextInt(v - 1), v});
            for (int k = r.nextInt(m); k > 0; k--) { int x = 1 + r.nextInt(m), y = 1 + r.nextInt(m); if (x != y) e.add(new int[]{x, y}); }
            int[][] roads = e.toArray(new int[0][]);
            same("random", brute(m, roads), necessaryCities(m, roads));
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
