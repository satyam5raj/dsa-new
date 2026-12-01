/*
 * ============================================================================
 *  MEDIUM 01 : MIN COST TO CONNECT ALL POINTS                 LeetCode #1584
 *  https://leetcode.com/problems/min-cost-to-connect-all-points/
 *  Stage 7 · Pattern 76 · Minimum Spanning Tree
 *  Run:  java M01_MinCostConnectPoints.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 1000 points; connecting two costs their Manhattan distance. Minimum cost to connect all.
 *      [[0,0],[2,2],[3,10],[5,2],[7,0]] -> 20
 *
 *  HOW TO THINK ABOUT IT
 *    MST of the COMPLETE graph: n(n-1)/2 ≈ 5·10^5 edges.
 *    Kruskal: build all edges, sort, DSU -> O(n^2 log n), heavy memory.
 *    Prim with ARRAYS (no heap): keep best[v] = cheapest connection of v to the tree; each step pick
 *    the unvisited v with the smallest best[v] (O(n) scan), add it, update best[] with distances
 *    from v (O(n)). Total O(n^2), no edge list at all — ideal for dense graphs.
 *
 *  APPROACH 1 · KRUSKAL ON ALL n^2 EDGES                 Time O(n^2 log n)  Space O(n^2)
 *  APPROACH 2 · PRIM WITH A HEAP OF EDGES                Time O(n^2 log n)
 *  APPROACH 3 · ARRAY PRIM (best for complete graphs)    Time O(n^2)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Kruskal: "Generate every pair's distance, sort, union-find."
 *    Prim:    "Grow the tree from point 0. Keep for each outside point its cheapest link to the tree;
 *              repeatedly take the cheapest outside point and refresh links using it. On a complete
 *              graph, scanning arrays beats a heap."
 *
 *  EDGE CASES   one point -> 0.
 * ============================================================================
 */

import java.util.*;

public class M01_MinCostConnectPoints {

    static int dist(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int kruskal(int[][] p) {
        int n = p.length; List<int[]> e = new ArrayList<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) e.add(new int[]{dist(p[i], p[j]), i, j});
        e.sort((a, b) -> a[0] - b[0]);
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        int total = 0, used = 0;
        for (int[] x : e) { int a = find(x[1]), b = find(x[2]); if (a != b) { parent[a] = b; total += x[0]; if (++used == n - 1) break; } }
        return total;
    }

    static int heapPrim(int[][] p) {
        int n = p.length, total = 0; boolean[] in = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); pq.add(new int[]{0, 0});
        while (!pq.isEmpty()) {
            int[] t = pq.poll(); if (in[t[1]]) continue;
            in[t[1]] = true; total += t[0];
            for (int v = 0; v < n; v++) if (!in[v]) pq.add(new int[]{dist(p[t[1]], p[v]), v});
        }
        return total;
    }

    static int minCostConnectPoints(int[][] points) {
        int n = points.length, total = 0;
        int[] best = new int[n];
        Arrays.fill(best, Integer.MAX_VALUE);
        boolean[] in = new boolean[n];
        best[0] = 0;
        for (int step = 0; step < n; step++) {
            int u = -1;
            for (int v = 0; v < n; v++) if (!in[v] && (u == -1 || best[v] < best[u])) u = v;
            in[u] = true; total += best[u];
            for (int v = 0; v < n; v++) if (!in[v]) best[v] = Math.min(best[v], dist(points[u], points[v]));
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 20, minCostConnectPoints(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}));
        check("example 2", 18, minCostConnectPoints(new int[][]{{3, 12}, {-2, 5}, {-4, 1}}));
        Random r = new Random(326);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15);
            int[][] p = new int[n][]; for (int i = 0; i < n; i++) p[i] = new int[]{r.nextInt(41) - 20, r.nextInt(41) - 20};
            int want = kruskal(p);
            same("heap prim", want, heapPrim(p));
            same("array prim", want, minCostConnectPoints(p));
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
