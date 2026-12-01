/*
 * ============================================================================
 *  HARD 01 : OPTIMIZE WATER DISTRIBUTION IN A VILLAGE         LeetCode #1168 (premium)
 *  https://leetcode.com/problems/optimize-water-distribution-in-a-village/
 *  Stage 7 · Pattern 76 · Minimum Spanning Tree
 *  Run:  java H01_OptimizeWater.java
 * ============================================================================
 *
 *  PROBLEM
 *    n houses. Each house i can get water by building a well (cost wells[i-1]) or by a pipe to a
 *    house that has water (pipes [h1, h2, cost], undirected). Minimum total cost so every house has
 *    water.
 *      n 3, wells [1,2,2], pipes [[1,2,1],[2,3,1]] -> 3   (well at 1, pipes 1-2 and 2-3)
 *
 *  HOW TO THINK ABOUT IT
 *    Add a VIRTUAL node 0 = "the water source". A well at house i is an edge 0 - i with cost
 *    wells[i-1]. Now every house must be connected to node 0 -> MST of n + 1 nodes.
 *    Brute: try every subset of houses that get wells; connect the rest with an MST over pipes plus
 *    the well houses merged into one component -> 2^n MSTs.
 *
 *  APPROACH 1 · TRY ALL WELL SUBSETS + MST (tiny n)      Time O(2^n · E log E)
 *  APPROACH 2 · VIRTUAL NODE + KRUSKAL (best)            Time O((n + E) log(n + E))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A well is just a pipe to an imaginary reservoir. With node 0 as the reservoir, the cheapest
 *     way to get water everywhere is the MST on houses plus that node."
 *
 *  EDGE CASES   all wells cheaper than any pipe; parallel pipes.
 * ============================================================================
 */

import java.util.*;

public class H01_OptimizeWater {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }

    static int brute(int n, int[] wells, int[][] pipes) {
        int best = Integer.MAX_VALUE;
        for (int mask = 1; mask < (1 << n); mask++) {
            int cost = 0;
            parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { cost += wells[i]; parent[find(i + 1)] = find(0); }   // well houses join node 0
            int[][] p = pipes.clone(); Arrays.sort(p, (a, b) -> a[2] - b[2]);
            for (int[] e : p) { int a = find(e[0]), b = find(e[1]); if (a != b) { parent[a] = b; cost += e[2]; } }
            boolean all = true; for (int i = 1; i <= n; i++) all &= find(i) == find(0);
            if (all) best = Math.min(best, cost);
        }
        return best;
    }

    static int minCostToSupplyWater(int n, int[] wells, int[][] pipes) {
        List<int[]> edges = new ArrayList<>(Arrays.asList(pipes));
        for (int i = 0; i < n; i++) edges.add(new int[]{0, i + 1, wells[i]});   // virtual reservoir
        edges.sort((a, b) -> a[2] - b[2]);
        parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
        int total = 0, used = 0;
        for (int[] e : edges) { int a = find(e[0]), b = find(e[1]); if (a != b) { parent[a] = b; total += e[2]; if (++used == n) break; } }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 3, minCostToSupplyWater(3, new int[]{1, 2, 2}, new int[][]{{1, 2, 1}, {2, 3, 1}}));
        check("example 2", 2, minCostToSupplyWater(2, new int[]{1, 1}, new int[][]{{1, 2, 1}, {1, 2, 2}}));
        Random r = new Random(328);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6), m = r.nextInt(8);
            int[] wells = randArray(r, n, 1, 20);
            int[][] p = new int[m][];
            for (int i = 0; i < m; i++) { int a = 1 + r.nextInt(n), b; do b = 1 + r.nextInt(n); while (n > 1 && b == a); p[i] = new int[]{a, b, 1 + r.nextInt(20)}; }
            if (n == 1) p = new int[0][];
            same("random", brute(n, wells, p), minCostToSupplyWater(n, wells, p));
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
