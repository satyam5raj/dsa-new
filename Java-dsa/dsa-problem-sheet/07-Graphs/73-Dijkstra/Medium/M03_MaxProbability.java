/*
 * ============================================================================
 *  MEDIUM 03 : PATH WITH MAXIMUM PROBABILITY                  LeetCode #1514
 *  https://leetcode.com/problems/path-with-maximum-probability/
 *  Stage 7 · Pattern 73 · Dijkstra
 *  Run:  java M03_MaxProbability.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected edges with success probabilities in [0, 1]. Maximum probability of a path
 *    start -> end (product of edge probabilities), or 0.
 *      n 3, [[0,1],[1,2],[0,2]], [0.5,0.5,0.2], 0 -> 2 : 0.25
 *
 *  HOW TO THINK ABOUT IT
 *    Multiplying by p <= 1 never INCREASES the value, which mirrors "adding w >= 0 never decreases
 *    distance". So Dijkstra works with a MAX-heap: pop the largest probability, relax with
 *    prob · p. (Equivalently minimise Σ -log p with ordinary Dijkstra.)
 *
 *  APPROACH 1 · BELLMAN-FORD STYLE RELAXATION            Time O(V · E)
 *  APPROACH 2 · MAX-HEAP DIJKSTRA ON PRODUCTS (best)     Time O(E log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BF:  "Relax all edges up to V − 1 times keeping the best product."
 *    Dij: "Probabilities only shrink along a path, so the most probable unsettled node is final when
 *          popped from a max-heap; relax neighbours with the product."
 *
 *  EDGE CASES   no path -> 0; edges with probability 0.
 * ============================================================================
 */

import java.util.*;

public class M03_MaxProbability {

    static double bellman(int n, int[][] edges, double[] p, int s, int t) {
        double[] best = new double[n]; best[s] = 1;
        for (int it = 1; it < n; it++) for (int i = 0; i < edges.length; i++) {
            int a = edges[i][0], b = edges[i][1];
            if (best[a] * p[i] > best[b]) best[b] = best[a] * p[i];
            if (best[b] * p[i] > best[a]) best[a] = best[b] * p[i];
        }
        return best[t];
    }

    static double maxProbability(int n, int[][] edges, double[] succProb, int start_node, int end_node) {
        List<List<double[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < edges.length; i++) { adj.get(edges[i][0]).add(new double[]{edges[i][1], succProb[i]}); adj.get(edges[i][1]).add(new double[]{edges[i][0], succProb[i]}); }
        double[] best = new double[n]; best[start_node] = 1;
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, b) -> Double.compare(b[0], a[0]));   // max-heap
        pq.add(new double[]{1, start_node});
        while (!pq.isEmpty()) {
            double[] top = pq.poll(); int u = (int) top[1];
            if (top[0] < best[u]) continue;
            if (u == end_node) return top[0];
            for (double[] e : adj.get(u)) { int v = (int) e[0]; double np = top[0] * e[1]; if (np > best[v]) { best[v] = np; pq.add(new double[]{np, v}); } }
        }
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 0.25, maxProbability(3, new int[][]{{0, 1}, {1, 2}, {0, 2}}, new double[]{0.5, 0.5, 0.2}, 0, 2));
        check("example 2", 0.3, maxProbability(3, new int[][]{{0, 1}, {1, 2}, {0, 2}}, new double[]{0.5, 0.5, 0.3}, 0, 2));
        check("example 3", 0.0, maxProbability(3, new int[][]{{0, 1}}, new double[]{0.5}, 0, 2));
        Random r = new Random(311);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8), m = r.nextInt(2 * n);
            int[][] e = new int[m][]; double[] p = new double[m];
            for (int i = 0; i < m; i++) { int a = r.nextInt(n), b; do b = r.nextInt(n); while (b == a); e[i] = new int[]{a, b}; p[i] = r.nextInt(11) / 10.0; }
            int s = r.nextInt(n), d; do d = r.nextInt(n); while (d == s);
            same("random", true, Math.abs(bellman(n, e, p, s, d) - maxProbability(n, e, p, s, d)) < 1e-9);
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
