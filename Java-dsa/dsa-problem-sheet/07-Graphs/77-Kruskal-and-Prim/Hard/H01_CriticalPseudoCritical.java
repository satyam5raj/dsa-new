/*
 * ============================================================================
 *  HARD 01 : CRITICAL AND PSEUDO-CRITICAL EDGES  (revisited with Prim)   LeetCode #1489
 *  https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/
 *  Stage 7 · Pattern 77 · Kruskal and Prim
 *  Run:  java H01_CriticalPseudoCritical.java
 *  Kruskal write-up (with brute force): 07-Graphs/76-Minimum-Spanning-Tree/Hard/H02_CriticalPseudoCritical.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The classification only needs "MST weight of a modified graph": without edge i, and with edge i
 *    forced. Any MST algorithm works. Here the MST weight is computed with array PRIM (n ≤ 100):
 *      - exclude i: build an n x n min-weight matrix skipping edge i, run Prim;
 *      - force i: contract its endpoints (treat them as one node) — equivalently start Prim's tree
 *        with BOTH endpoints and add w_i.
 *    Checked against the Kruskal version.
 *
 *  APPROACH 1 · KRUSKAL PER EDGE (full write-up)         Time O(E^2 α)
 *  APPROACH 2 · ARRAY PRIM PER EDGE                      Time O(E · n^2)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Critical = removing it makes the MST heavier; pseudo-critical = forcing it keeps the MST weight.
 *     Each test is one MST computation; Prim on the adjacency matrix is fine for n ≤ 100."
 * ============================================================================
 */

import java.util.*;

public class H01_CriticalPseudoCritical {

    static final int INF = Integer.MAX_VALUE / 4;

    static int prim(int n, int[][] edges, int skip, int force) {
        int[][] w = new int[n][n];
        for (int[] row : w) Arrays.fill(row, INF);
        for (int i = 0; i < edges.length; i++) if (i != skip) { int a = edges[i][0], b = edges[i][1]; w[a][b] = w[b][a] = Math.min(w[a][b], edges[i][2]); }
        int[] best = new int[n]; Arrays.fill(best, INF);
        boolean[] in = new boolean[n];
        int total = 0, taken;
        if (force >= 0) {                                            // start with both endpoints of the forced edge
            int a = edges[force][0], b = edges[force][1];
            in[a] = in[b] = true; total = edges[force][2]; taken = 2;
            for (int v = 0; v < n; v++) best[v] = Math.min(w[a][v], w[b][v]);
        } else { in[0] = true; taken = 1; for (int v = 0; v < n; v++) best[v] = w[0][v]; }
        while (taken < n) {
            int u = -1; for (int v = 0; v < n; v++) if (!in[v] && (u == -1 || best[v] < best[u])) u = v;
            if (best[u] >= INF) return INF;                          // disconnected
            in[u] = true; total += best[u]; taken++;
            for (int v = 0; v < n; v++) if (!in[v]) best[v] = Math.min(best[v], w[u][v]);
        }
        return total;
    }

    static List<List<Integer>> viaPrim(int n, int[][] edges) {
        int base = prim(n, edges, -1, -1);
        List<Integer> crit = new ArrayList<>(), pseudo = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) {
            if (prim(n, edges, i, -1) > base) crit.add(i);
            else if (prim(n, edges, -1, i) == base) pseudo.add(i);
        }
        return List.of(crit, pseudo);
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int kruskal(int n, int[][] e, Integer[] order, int skip, int force) {
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        int w = 0, used = 0;
        if (force >= 0) { parent[find(e[force][0])] = find(e[force][1]); w += e[force][2]; used++; }
        for (int i : order) { if (i == skip || i == force) continue; int a = find(e[i][0]), b = find(e[i][1]); if (a != b) { parent[a] = b; w += e[i][2]; used++; } }
        return used == n - 1 ? w : Integer.MAX_VALUE;
    }
    static List<List<Integer>> viaKruskal(int n, int[][] edges) {
        Integer[] order = new Integer[edges.length]; for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> edges[i][2]));
        int base = kruskal(n, edges, order, -1, -1);
        List<Integer> crit = new ArrayList<>(), pseudo = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) { if (kruskal(n, edges, order, i, -1) > base) crit.add(i); else if (kruskal(n, edges, order, -1, i) == base) pseudo.add(i); }
        return List.of(crit, pseudo);
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(0, 1), List.of(2, 3, 4, 5)), viaPrim(5, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {0, 3, 2}, {0, 4, 3}, {3, 4, 3}, {1, 4, 6}}));
        Random r = new Random(333);
        for (int t = 0; t < 200; t++) {
            int n = 2 + r.nextInt(6);
            Set<List<Integer>> s = new LinkedHashSet<>();
            for (int v = 1; v < n; v++) s.add(List.of(r.nextInt(v), v));
            for (int k = r.nextInt(8); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(3)}).toArray(int[][]::new);
            same("random", viaKruskal(n, e), viaPrim(n, e));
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
