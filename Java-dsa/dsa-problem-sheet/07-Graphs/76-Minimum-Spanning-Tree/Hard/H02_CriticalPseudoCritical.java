/*
 * ============================================================================
 *  HARD 02 : FIND CRITICAL AND PSEUDO-CRITICAL EDGES IN MST   LeetCode #1489
 *  https://leetcode.com/problems/find-critical-and-pseudo-critical-edges-in-minimum-spanning-tree/
 *  Stage 7 · Pattern 76 · Minimum Spanning Tree
 *  Run:  java H02_CriticalPseudoCritical.java
 * ============================================================================
 *
 *  PROBLEM
 *    Connected weighted graph, n ≤ 100, E ≤ 200. CRITICAL edge: in every MST (removing it raises the
 *    MST weight or disconnects). PSEUDO-CRITICAL: in some but not all MSTs. Return both index lists.
 *      n 5, edges [[0,1,1],[1,2,1],[2,3,2],[0,3,2],[0,4,3],[3,4,3],[1,4,6]] -> [[0,1],[2,3,4,5]]
 *
 *  HOW TO THINK ABOUT IT
 *    base = MST weight. For each edge i:
 *      - Kruskal WITHOUT edge i: weight > base (or disconnected) -> critical.
 *      - else Kruskal FORCING edge i first: weight == base -> pseudo-critical (some MST uses it).
 *    2E + 1 Kruskal runs, each O(E α) after one sort -> O(E^2).
 *    Brute: enumerate all spanning trees (subsets of n-1 edges), keep the minimum ones, check which
 *    edges appear in all / some.
 *
 *  APPROACH 1 · ENUMERATE ALL MINIMUM SPANNING TREES (tiny)   Time O(C(E, n-1) · n)
 *  APPROACH 2 · EXCLUDE / FORCE EACH EDGE + KRUSKAL (best)    Time O(E^2 α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Compute the MST weight once. An edge is critical if the MST without it is heavier or impossible.
 *     Otherwise, if forcing it into the tree still achieves the optimal weight, it's pseudo-critical."
 *
 *  EDGE CASES   equal weights (many MSTs); bridges are always critical.
 * ============================================================================
 */

import java.util.*;

public class H02_CriticalPseudoCritical {

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }

    static List<List<Integer>> brute(int n, int[][] edges) {
        int E = edges.length, best = Integer.MAX_VALUE;
        List<Integer> msts = new ArrayList<>();
        for (int mask = 0; mask < (1 << E); mask++) {
            if (Integer.bitCount(mask) != n - 1) continue;
            parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
            int w = 0, joined = 0;
            for (int i = 0; i < E; i++) if ((mask >> i & 1) == 1) { int a = find(edges[i][0]), b = find(edges[i][1]); if (a != b) { parent[a] = b; joined++; } w += edges[i][2]; }
            if (joined != n - 1) continue;
            if (w < best) { best = w; msts.clear(); }
            if (w == best) msts.add(mask);
        }
        List<Integer> crit = new ArrayList<>(), pseudo = new ArrayList<>();
        for (int i = 0; i < E; i++) {
            int in = 0; for (int m : msts) if ((m >> i & 1) == 1) in++;
            if (in == msts.size()) crit.add(i); else if (in > 0) pseudo.add(i);
        }
        return List.of(crit, pseudo);
    }

    static int kruskal(int n, int[][] e, Integer[] order, int skip, int force) {
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        int w = 0, used = 0;
        if (force >= 0) { parent[find(e[force][0])] = find(e[force][1]); w += e[force][2]; used++; }
        for (int i : order) {
            if (i == skip || i == force) continue;
            int a = find(e[i][0]), b = find(e[i][1]);
            if (a != b) { parent[a] = b; w += e[i][2]; used++; }
        }
        return used == n - 1 ? w : Integer.MAX_VALUE;
    }

    static List<List<Integer>> findCriticalAndPseudoCriticalEdges(int n, int[][] edges) {
        int E = edges.length;
        Integer[] order = new Integer[E];
        for (int i = 0; i < E; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> edges[i][2]));
        int base = kruskal(n, edges, order, -1, -1);
        List<Integer> critical = new ArrayList<>(), pseudo = new ArrayList<>();
        for (int i = 0; i < E; i++) {
            if (kruskal(n, edges, order, i, -1) > base) critical.add(i);
            else if (kruskal(n, edges, order, -1, i) == base) pseudo.add(i);
        }
        return List.of(critical, pseudo);
    }

    public static void main(String[] args) {
        check("example 1", List.of(List.of(0, 1), List.of(2, 3, 4, 5)),
              findCriticalAndPseudoCriticalEdges(5, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 2}, {0, 3, 2}, {0, 4, 3}, {3, 4, 3}, {1, 4, 6}}));
        check("example 2", List.of(List.of(), List.of(0, 1, 2, 3)),
              findCriticalAndPseudoCriticalEdges(4, new int[][]{{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {0, 3, 1}}));
        Random r = new Random(329);
        for (int t = 0; t < 200; t++) {
            int n = 2 + r.nextInt(4);
            Set<List<Integer>> s = new LinkedHashSet<>();
            for (int v = 1; v < n; v++) s.add(List.of(r.nextInt(v), v));       // connected
            for (int k = r.nextInt(5); k > 0; k--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(3)}).toArray(int[][]::new);
            same("random", brute(n, e), findCriticalAndPseudoCriticalEdges(n, e));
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
