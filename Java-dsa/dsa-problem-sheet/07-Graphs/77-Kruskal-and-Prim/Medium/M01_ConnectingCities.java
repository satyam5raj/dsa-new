/*
 * ============================================================================
 *  MEDIUM 01 : CONNECTING CITIES WITH MINIMUM COST  (revisited with Prim)   LeetCode #1135
 *  https://leetcode.com/problems/connecting-cities-with-minimum-cost/
 *  Stage 7 · Pattern 77 · Kruskal and Prim
 *  Run:  java M01_ConnectingCities.java
 *  Kruskal write-up: 07-Graphs/76-Minimum-Spanning-Tree/Medium/M02_ConnectingCities.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Prim with a heap from city 1: always take the cheapest edge leaving the current tree. The
 *    connectivity check is "did we add all n cities?" — if the heap empties first, return -1.
 *
 *  APPROACH 1 · KRUSKAL + DSU                            Time O(E log E)
 *  APPROACH 2 · PRIM WITH A HEAP                         Time O(E log V)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Start the tree at city 1; a min-heap holds edges leaving the tree; pop the cheapest edge to a new
 *     city, add it, push that city's edges. Fewer than n cities in the end means disconnected."
 * ============================================================================
 */

import java.util.*;

public class M01_ConnectingCities {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int kruskal(int n, int[][] c) {
        int[][] e = c.clone(); Arrays.sort(e, (a, b) -> a[2] - b[2]);
        parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
        int total = 0, used = 0;
        for (int[] x : e) { int a = find(x[0]), b = find(x[1]); if (a != b) { parent[a] = b; total += x[2]; used++; } }
        return used == n - 1 ? total : -1;
    }

    static int minimumCost(int n, int[][] connections) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] c : connections) { adj.get(c[0]).add(new int[]{c[1], c[2]}); adj.get(c[1]).add(new int[]{c[0], c[2]}); }
        boolean[] in = new boolean[n + 1];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, 1});
        int total = 0, taken = 0;
        while (!pq.isEmpty() && taken < n) {
            int[] t = pq.poll();
            if (in[t[1]]) continue;
            in[t[1]] = true; total += t[0]; taken++;
            for (int[] e : adj.get(t[1])) if (!in[e[0]]) pq.add(new int[]{e[1], e[0]});
        }
        return taken == n ? total : -1;
    }

    public static void main(String[] args) {
        check("example 1", 6, minimumCost(3, new int[][]{{1, 2, 5}, {1, 3, 6}, {2, 3, 1}}));
        check("example 2", -1, minimumCost(4, new int[][]{{1, 2, 3}, {3, 4, 4}}));
        Random r = new Random(331);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), m = r.nextInt(3 * n);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), 1 + r.nextInt(20)};
            same("random", kruskal(n, e), minimumCost(n, e));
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
