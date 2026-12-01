/*
 * ============================================================================
 *  HARD 01 : CYCLE FINDING                                    CSES #1197
 *  https://cses.fi/problemset/task/1197
 *  Stage 7 · Pattern 74 · Bellman-Ford
 *  Run:  java H01_CycleFinding.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    Directed graph, n ≤ 2500 nodes, m ≤ 5000 edges with (possibly negative) lengths. Is there a
 *    NEGATIVE cycle anywhere? If yes, print one (its nodes in order, first repeated at the end).
 *      n 4, edges 1-2:1, 2-4:1, 3-1:1, 4-1:-3, 4-3:-2 -> e.g. [1,2,4,1]
 *
 *  HOW TO THINK ABOUT IT
 *    Cycles anywhere -> start Bellman-Ford with ALL distances 0 (a virtual source with 0-weight edges
 *    to every node). Track parent[v] for each relaxation. Run n rounds; if the n-th round relaxes
 *    some node x, a negative cycle exists and x is reachable from it.
 *    To land INSIDE the cycle: follow parent n times from x. Then walk parents from there until the
 *    node repeats — that's the cycle (in reverse order).
 *
 *  APPROACH 1 · FLOYD–WARSHALL, CHECK dist[i][i] < 0     Time O(n^3)   (n ≤ 2500 -> too slow; tests only)
 *  APPROACH 2 · BELLMAN-FORD FROM ALL ZEROS + PARENTS (best)   Time O(n · m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Initialise every distance to 0 so cycles anywhere are found. After n rounds, a relaxation in
 *     the last round means a negative cycle. Stepping back through parents n times guarantees I'm on
 *     the cycle; following parents from there until I come back lists it."
 *
 *  EDGE CASES   self-loop with negative weight; several negative cycles (any one is fine).
 * ============================================================================
 */

import java.util.*;

public class H01_CycleFinding {

    static boolean floydHasNegCycle(int n, int[][] edges) {
        long INF = Long.MAX_VALUE / 4; long[][] d = new long[n + 1][n + 1];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 1; i <= n; i++) d[i][i] = 0;
        for (int[] e : edges) d[e[0]][e[1]] = Math.min(d[e[0]][e[1]], e[2]);
        for (int k = 1; k <= n; k++) for (int i = 1; i <= n; i++) for (int j = 1; j <= n; j++) if (d[i][k] < INF && d[k][j] < INF) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        for (int i = 1; i <= n; i++) if (d[i][i] < 0) return true;
        return false;
    }

    static List<Integer> findNegativeCycle(int n, int[][] edges) {    // empty = NO
        long[] d = new long[n + 1];                                   // all zeros: virtual source
        int[] parent = new int[n + 1];
        int x = -1;
        for (int round = 0; round < n; round++) {
            x = -1;
            for (int[] e : edges) if (d[e[0]] + e[2] < d[e[1]]) { d[e[1]] = d[e[0]] + e[2]; parent[e[1]] = e[0]; x = e[1]; }
        }
        if (x == -1) return List.of();
        for (int i = 0; i < n; i++) x = parent[x];                    // now surely on the cycle
        LinkedList<Integer> cycle = new LinkedList<>();
        int v = x;
        do { cycle.addFirst(v); v = parent[v]; } while (v != x);
        cycle.addFirst(x);
        return cycle;
    }

    static boolean isNegativeCycle(int[][] edges, List<Integer> c) {
        if (c.size() < 2 || !c.get(0).equals(c.get(c.size() - 1))) return false;
        long sum = 0;
        for (int i = 0; i + 1 < c.size(); i++) {
            long w = Long.MAX_VALUE;
            for (int[] e : edges) if (e[0] == c.get(i) && e[1] == c.get(i + 1)) w = Math.min(w, e[2]);
            if (w == Long.MAX_VALUE) return false;
            sum += w;
        }
        return sum < 0;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2, 1}, {2, 4, 1}, {3, 1, 1}, {4, 1, -3}, {4, 3, -2}};
        List<Integer> c = findNegativeCycle(4, ex);
        check("example finds a cycle", true, !c.isEmpty());
        check("example cycle is negative", true, isNegativeCycle(ex, c));
        check("no negative cycle", List.of(), findNegativeCycle(3, new int[][]{{1, 2, 1}, {2, 3, 1}, {3, 1, 1}}));
        Random r = new Random(319);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7), m = 1 + r.nextInt(3 * n);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), r.nextInt(15) - 4};
            boolean want = floydHasNegCycle(n, e);
            List<Integer> got = findNegativeCycle(n, e);
            same("exists", want, !got.isEmpty());
            if (want) same("valid negative cycle", true, isNegativeCycle(e, got));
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
