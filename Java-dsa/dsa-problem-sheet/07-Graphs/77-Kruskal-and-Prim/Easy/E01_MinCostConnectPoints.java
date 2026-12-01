/*
 * ============================================================================
 *  EASY 01 : MIN COST TO CONNECT ALL POINTS  (revisited: Kruskal vs Prim)   LeetCode #1584
 *  https://leetcode.com/problems/min-cost-to-connect-all-points/
 *  Stage 7 · Pattern 77 · Kruskal and Prim
 *  Run:  java E01_MinCostConnectPoints.java
 *  Full write-up (Kruskal, heap Prim, array Prim): 07-Graphs/76-Minimum-Spanning-Tree/Medium/M01_MinCostConnectPoints.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Solving one problem both ways makes the trade-off concrete. On a COMPLETE graph of n points:
 *      Kruskal must materialise and sort n²/2 edges (memory + log factor);
 *      array Prim never builds edges: O(n²) time, O(n) memory.
 *    This file times both on 1000 random points.
 *
 *  APPROACH 1 · KRUSKAL (sort all pair distances + DSU)   Time O(n^2 log n)  Space O(n^2)
 *  APPROACH 2 · ARRAY PRIM                                Time O(n^2)        Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Kruskal is natural with an edge list; here the graph is complete, so Prim with plain arrays is
 *     strictly better: no edge list, no sorting."
 * ============================================================================
 */

import java.util.*;

public class E01_MinCostConnectPoints {

    static int dist(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); }
    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }

    static long kruskal(int[][] p) {
        int n = p.length, m = n * (n - 1) / 2, k = 0;
        long[] e = new long[m];                                          // packed: dist << 20 | i << 10 | j
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) e[k++] = ((long) dist(p[i], p[j]) << 20) | ((long) i << 10) | j;
        Arrays.sort(e);
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        long total = 0; int used = 0;
        for (long x : e) { int i = (int) (x >> 10 & 1023), j = (int) (x & 1023); int a = find(i), b = find(j); if (a != b) { parent[a] = b; total += x >> 20; if (++used == n - 1) break; } }
        return total;
    }

    static long prim(int[][] p) {
        int n = p.length; long total = 0;
        int[] best = new int[n]; Arrays.fill(best, Integer.MAX_VALUE); best[0] = 0;
        boolean[] in = new boolean[n];
        for (int s = 0; s < n; s++) {
            int u = -1; for (int v = 0; v < n; v++) if (!in[v] && (u == -1 || best[v] < best[u])) u = v;
            in[u] = true; total += best[u];
            for (int v = 0; v < n; v++) if (!in[v]) best[v] = Math.min(best[v], dist(p[u], p[v]));
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 20L, prim(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}));
        check("example 1 kruskal", 20L, kruskal(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}));
        Random r = new Random(330);
        int[][] big = new int[1000][]; for (int i = 0; i < 1000; i++) big[i] = new int[]{r.nextInt(2_000_001) - 1_000_000, r.nextInt(2_000_001) - 1_000_000};
        long t0 = System.nanoTime(); long a = kruskal(big); long t1 = System.nanoTime(); long b = prim(big); long t2 = System.nanoTime();
        System.out.printf("  n=1000: kruskal %d ms, prim %d ms%n", (t1 - t0) / 1_000_000, (t2 - t1) / 1_000_000);
        check("same MST weight on 1000 points", a, b);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20);
            int[][] p = new int[n][]; for (int i = 0; i < n; i++) p[i] = new int[]{r.nextInt(41) - 20, r.nextInt(41) - 20};
            same("random", kruskal(p), prim(p));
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
