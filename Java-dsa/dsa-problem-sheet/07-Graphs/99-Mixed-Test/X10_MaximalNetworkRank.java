/*
 * ============================================================================
 *  MIXED 10 : MAXIMAL NETWORK RANK                            LeetCode #1615
 *  https://leetcode.com/problems/maximal-network-rank/
 *  Stage 7 · Mixed Test   ->  PATTERN: Graph representation (degrees + adjacency set)
 *  Run:  java X10_MaximalNetworkRank.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 100 cities, roads. The network rank of two different cities = number of roads touching
 *    EITHER city (a road between them counts once). Maximum rank over all pairs.
 *      n 4, [[0,1],[0,3],[1,2],[1,3]] -> 4
 *
 *  SIGNAL YOU SHOULD SPOT
 *    No paths involved — only how many roads touch each city -> degrees, plus an O(1) "are a and b
 *    directly connected?" check (adjacency matrix):  rank = deg[a] + deg[b] - connected(a, b).
 *
 *  APPROACH 1 · FOR EACH PAIR, SCAN ALL ROADS            Time O(n^2 · E)
 *  APPROACH 2 · DEGREES + ADJACENCY MATRIX (best)        Time O(n^2 + E)
 *  (O(n + E) is possible by looking only at the top-degree cities; not needed for n ≤ 100.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Count each city's degree and mark direct connections in a matrix. For every pair the rank is the
 *     degree sum minus one if they share a road. Take the maximum."
 *
 *  EDGE CASES   no roads -> 0; disconnected cities still count.
 * ============================================================================
 */

import java.util.*;

public class X10_MaximalNetworkRank {

    static int brute(int n, int[][] roads) {
        int best = 0;
        for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) { int c = 0; for (int[] e : roads) if (e[0] == a || e[1] == a || e[0] == b || e[1] == b) c++; best = Math.max(best, c); }
        return best;
    }

    static int maximalNetworkRank(int n, int[][] roads) {
        int[] deg = new int[n];
        boolean[][] connected = new boolean[n][n];
        for (int[] e : roads) { deg[e[0]]++; deg[e[1]]++; connected[e[0]][e[1]] = connected[e[1]][e[0]] = true; }
        int best = 0;
        for (int a = 0; a < n; a++)
            for (int b = a + 1; b < n; b++) best = Math.max(best, deg[a] + deg[b] - (connected[a][b] ? 1 : 0));
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, maximalNetworkRank(4, new int[][]{{0, 1}, {0, 3}, {1, 2}, {1, 3}}));
        check("example 2", 5, maximalNetworkRank(5, new int[][]{{0, 1}, {0, 3}, {1, 2}, {1, 3}, {2, 3}, {2, 4}}));
        check("example 3", 5, maximalNetworkRank(8, new int[][]{{0, 1}, {1, 2}, {2, 3}, {2, 4}, {5, 6}, {5, 7}}));
        Random r = new Random(360);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(2 * n); k > 0; k--) { int x = r.nextInt(n), y = r.nextInt(n); if (x != y) s.add(List.of(Math.min(x, y), Math.max(x, y))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", brute(n, e), maximalNetworkRank(n, e));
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
