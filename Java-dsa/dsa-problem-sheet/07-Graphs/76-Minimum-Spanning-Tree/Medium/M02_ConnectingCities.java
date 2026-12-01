/*
 * ============================================================================
 *  MEDIUM 02 : CONNECTING CITIES WITH MINIMUM COST            LeetCode #1135 (premium)
 *  https://leetcode.com/problems/connecting-cities-with-minimum-cost/
 *  Stage 7 · Pattern 76 · Minimum Spanning Tree
 *  Run:  java M02_ConnectingCities.java
 * ============================================================================
 *
 *  PROBLEM
 *    n cities (1..n), connections [x, y, cost] (undirected). Minimum cost so all cities are
 *    connected, or -1 if impossible.
 *      n 3, [[1,2,5],[1,3,6],[2,3,1]] -> 6       n 4, [[1,2,3],[3,4,4]] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    MST with a connectivity check: Kruskal counts how many edges it accepted; fewer than n - 1 means
 *    disconnected. (Prim alternative in Pattern 77.)
 *
 *  APPROACH 1 · TRY ALL SUBSETS OF n-1 EDGES (tiny)      exponential
 *  APPROACH 2 · KRUSKAL + DSU (best)                     Time O(E log E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sort connections by cost and add each that joins two components. If I end with n − 1 edges the
 *     sum is the answer, otherwise some city can't be reached."
 *
 *  EDGE CASES   duplicate connections; n = 1 -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_ConnectingCities {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }

    static int brute(int n, int[][] c) {
        int m = c.length, best = Integer.MAX_VALUE;
        for (int mask = 0; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
            int cost = 0, joined = 0;
            for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) { int a = find(c[i][0]), b = find(c[i][1]); if (a != b) { parent[a] = b; joined++; } cost += c[i][2]; }
            if (joined == n - 1) best = Math.min(best, cost);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int minimumCost(int n, int[][] connections) {
        int[][] e = connections.clone();
        Arrays.sort(e, (a, b) -> a[2] - b[2]);
        parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
        int total = 0, used = 0;
        for (int[] c : e) { int a = find(c[0]), b = find(c[1]); if (a != b) { parent[a] = b; total += c[2]; used++; } }
        return used == n - 1 ? total : -1;
    }

    public static void main(String[] args) {
        check("example 1", 6, minimumCost(3, new int[][]{{1, 2, 5}, {1, 3, 6}, {2, 3, 1}}));
        check("example 2", -1, minimumCost(4, new int[][]{{1, 2, 3}, {3, 4, 4}}));
        Random r = new Random(327);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5), m = r.nextInt(9);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), 1 + r.nextInt(20)};
            same("random", brute(n, e), minimumCost(n, e));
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
