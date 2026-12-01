/*
 * ============================================================================
 *  MIXED 01 : REORDER ROUTES TO MAKE ALL PATHS LEAD TO THE CITY ZERO   LeetCode #1466
 *  https://leetcode.com/problems/reorder-routes-to-make-all-paths-lead-to-the-city-zero/
 *  Stage 7 · Mixed Test   ->  PATTERN: DFS from 0 with edge-direction marks
 *  Run:  java X01_ReorderRoutes.java
 * ============================================================================
 *
 *  PROBLEM
 *    n cities, n-1 one-way roads forming a tree (if directions are ignored). Minimum number of roads to
 *    reverse so every city can reach city 0.
 *      n 6, [[0,1],[1,3],[2,3],[4,0],[4,5]] -> 3
 *
 *  SIGNAL YOU SHOULD SPOT
 *    A tree + "everyone reaches the root" -> every edge must point TOWARD 0. Walk the tree from 0;
 *    an edge traversed in its original direction (pointing away from 0) must be flipped.
 *
 *  HOW TO THINK ABOUT IT
 *    Build undirected adjacency, tagging each neighbour with cost 1 if the original edge goes
 *    u -> v (away from the root when we walk u -> v), cost 0 if it goes v -> u. DFS/BFS from 0, sum
 *    the costs of tree edges.
 *
 *  APPROACH 1 · BRUTE: FOR EACH EDGE, CHECK IF ITS "FROM" CITY IS CLOSER TO 0 (BFS depths)   Time O(n)  (two passes)
 *  APPROACH 2 · ONE BFS WITH DIRECTION TAGS (pattern)    Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Depth: "Compute each city's depth from 0 ignoring direction; a road a → b needs flipping iff a is
 *            the parent, i.e. depth[a] < depth[b]."
 *    Tags:  "Store each road both ways with a flag saying whether it's original. Walking out from 0,
 *            every original-direction edge points away from 0 and costs one reversal."
 *
 *  EDGE CASES   all roads already toward 0 -> 0; n = 2.
 * ============================================================================
 */

import java.util.*;

public class X01_ReorderRoutes {

    static int viaDepth(int n, int[][] c) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : c) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int[] depth = new int[n]; Arrays.fill(depth, -1); depth[0] = 0;
        Deque<Integer> q = new ArrayDeque<>(List.of(0));
        while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (depth[v] < 0) { depth[v] = depth[u] + 1; q.add(v); } }
        int cnt = 0; for (int[] e : c) if (depth[e[0]] < depth[e[1]]) cnt++; return cnt;
    }

    static int minReorder(int n, int[][] connections) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : connections) { adj.get(e[0]).add(new int[]{e[1], 1}); adj.get(e[1]).add(new int[]{e[0], 0}); }
        boolean[] seen = new boolean[n]; seen[0] = true;
        Deque<Integer> q = new ArrayDeque<>(List.of(0));
        int flips = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int[] e : adj.get(u)) if (!seen[e[0]]) { seen[e[0]] = true; flips += e[1]; q.add(e[0]); }
        }
        return flips;
    }

    public static void main(String[] args) {
        check("example 1", 3, minReorder(6, new int[][]{{0, 1}, {1, 3}, {2, 3}, {4, 0}, {4, 5}}));
        check("example 2", 2, minReorder(5, new int[][]{{1, 0}, {1, 2}, {3, 2}, {3, 4}}));
        check("example 3", 0, minReorder(3, new int[][]{{1, 0}, {2, 0}}));
        Random r = new Random(351);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(15);
            int[][] c = new int[n - 1][];
            for (int v = 1; v < n; v++) { int u = r.nextInt(v); c[v - 1] = r.nextBoolean() ? new int[]{u, v} : new int[]{v, u}; }
            same("random", viaDepth(n, c), minReorder(n, c));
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
