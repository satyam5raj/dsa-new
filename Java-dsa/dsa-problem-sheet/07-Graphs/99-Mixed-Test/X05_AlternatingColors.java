/*
 * ============================================================================
 *  MIXED 05 : SHORTEST PATH WITH ALTERNATING COLORS           LeetCode #1129
 *  https://leetcode.com/problems/shortest-path-with-alternating-colors/
 *  Stage 7 · Mixed Test   ->  PATTERN: BFS with (node, last colour) state
 *  Run:  java X05_AlternatingColors.java
 * ============================================================================
 *
 *  PROBLEM
 *    Directed graph with red and blue edges (self-loops / parallel edges allowed). For every node x,
 *    the length of the shortest path from 0 whose edge colours ALTERNATE, or -1.
 *      n 3, red [[0,1],[1,2]], blue [] -> [0,1,-1]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    The allowed next move depends on the previous edge's colour -> the state is (node, colour of
 *    the edge used to arrive). Unweighted -> BFS over 2n states. Answer for x = min over both colours.
 *
 *  APPROACH 1 · DFS OVER ALTERNATING PATHS WITH A LENGTH BOUND (tiny)   exponential
 *  APPROACH 2 · BFS OVER (node, last colour) (pattern)                  Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A node reached by a red edge and the same node reached by a blue edge are different situations,
 *     so I BFS over (node, last colour). From a red-arrival I may only take blue edges and vice versa.
 *     Start at node 0 with both colours allowed."
 *
 *  EDGE CASES   self-loops; node 0 -> 0.
 * ============================================================================
 */

import java.util.*;

public class X05_AlternatingColors {

    static int[] brute(int n, int[][] red, int[][] blue) {
        int[] best = new int[n]; Arrays.fill(best, -1); best[0] = 0;
        for (int L = 1; L <= 2 * n; L++) for (int start = 0; start < 2; start++) walk(0, start, L, 0, red, blue, best);
        return best;
    }
    private static void walk(int u, int colour, int left, int len, int[][] red, int[][] blue, int[] best) {
        if (left == 0) return;
        for (int[] e : colour == 0 ? red : blue) if (e[0] == u) {
            if (best[e[1]] == -1 || len + 1 < best[e[1]]) best[e[1]] = len + 1;
            walk(e[1], 1 - colour, left - 1, len + 1, red, blue, best);
        }
    }

    static int[] shortestAlternatingPaths(int n, int[][] redEdges, int[][] blueEdges) {
        List<List<List<Integer>>> adj = new ArrayList<>();            // adj.get(colour).get(u)
        for (int c = 0; c < 2; c++) { List<List<Integer>> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(new ArrayList<>()); adj.add(l); }
        for (int[] e : redEdges) adj.get(0).get(e[0]).add(e[1]);
        for (int[] e : blueEdges) adj.get(1).get(e[0]).add(e[1]);
        int[][] dist = new int[n][2];                                 // dist[node][colour of arriving edge]
        for (int[] row : dist) Arrays.fill(row, -1);
        dist[0][0] = dist[0][1] = 0;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0}); q.add(new int[]{0, 1});
        while (!q.isEmpty()) {
            int[] s = q.poll(); int u = s[0], next = 1 - s[1];       // must switch colour
            for (int v : adj.get(next).get(u)) if (dist[v][next] == -1) { dist[v][next] = dist[u][s[1]] + 1; q.add(new int[]{v, next}); }
        }
        int[] res = new int[n];
        for (int v = 0; v < n; v++) {
            int a = dist[v][0], b = dist[v][1];
            res[v] = a == -1 ? b : b == -1 ? a : Math.min(a, b);
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{0, 1, -1}, shortestAlternatingPaths(3, new int[][]{{0, 1}, {1, 2}}, new int[][]{}));
        check("example 2", new int[]{0, 1, -1}, shortestAlternatingPaths(3, new int[][]{{0, 1}}, new int[][]{{2, 1}}));
        Random r = new Random(355);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5);
            int[][] red = new int[r.nextInt(5)][], blue = new int[r.nextInt(5)][];
            for (int i = 0; i < red.length; i++) red[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            for (int i = 0; i < blue.length; i++) blue[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            same("random", brute(n, red, blue), shortestAlternatingPaths(n, red, blue));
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
