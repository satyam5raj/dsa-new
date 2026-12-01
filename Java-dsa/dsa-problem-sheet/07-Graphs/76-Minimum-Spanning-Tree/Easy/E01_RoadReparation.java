/*
 * ============================================================================
 *  EASY 01 : ROAD REPARATION                                  CSES #1675
 *  https://cses.fi/problemset/task/1675
 *  Stage 7 · Pattern 76 · Minimum Spanning Tree
 *  Run:  java E01_RoadReparation.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n cities, m roads with repair costs. Repair a set of roads so every pair of cities is connected,
 *    minimising total cost. Output the cost, or "IMPOSSIBLE" (-1 here).
 *      n 5, roads 1-2:3, 2-3:5, 2-4:2, 3-4:8, 5-1:7, 5-4:4 -> 14
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly the MST. Kruskal: sort by cost, add a road if it connects two different components;
 *    stop at n - 1 roads. If fewer than n - 1 got added, the graph is disconnected.
 *
 *  APPROACH 1 · TRY ALL SUBSETS OF n-1 ROADS (tiny)      Time O(C(m, n-1) · n)
 *  APPROACH 2 · KRUSKAL + DSU (best)                     Time O(m log m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Minimum-cost connection of all cities is an MST. Kruskal sorts roads and keeps the ones that
 *     merge components; if it can't reach n − 1 roads, the network can't be connected."
 *
 *  EDGE CASES   n = 1 -> 0; disconnected -> IMPOSSIBLE; costs sum beyond int (long).
 * ============================================================================
 */

import java.util.*;

public class E01_RoadReparation {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; parent[a] = b; return true; }

    static long brute(int n, int[][] roads) {
        int m = roads.length; long best = Long.MAX_VALUE;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
            long c = 0; int joined = 0;
            for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) { if (union(roads[i][0], roads[i][1])) joined++; c += roads[i][2]; }
            if (joined == n - 1) best = Math.min(best, c);
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    static long roadReparation(int n, int[][] roads) {
        int[][] e = roads.clone();
        Arrays.sort(e, (a, b) -> Integer.compare(a[2], b[2]));
        parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
        long total = 0; int used = 0;
        for (int[] r : e) if (union(r[0], r[1])) { total += r[2]; if (++used == n - 1) break; }
        return used == n - 1 ? total : -1;
    }

    public static void main(String[] args) {
        check("example", 14L, roadReparation(5, new int[][]{{1, 2, 3}, {2, 3, 5}, {2, 4, 2}, {3, 4, 8}, {5, 1, 7}, {5, 4, 4}}));
        check("impossible", -1L, roadReparation(3, new int[][]{{1, 2, 1}}));
        check("n=1", 0L, roadReparation(1, new int[][]{}));
        Random r = new Random(325);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5), m = r.nextInt(9);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), 1 + r.nextInt(20)};
            same("random", brute(n, e), roadReparation(n, e));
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
