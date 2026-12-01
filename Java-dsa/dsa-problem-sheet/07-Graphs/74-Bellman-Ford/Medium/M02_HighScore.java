/*
 * ============================================================================
 *  MEDIUM 02 : HIGH SCORE                                     CSES #1673
 *  https://cses.fi/problemset/task/1673
 *  Stage 7 · Pattern 74 · Bellman-Ford
 *  Run:  java M02_HighScore.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n rooms, m one-way tunnels each adding x (possibly negative) to your score. Start in room 1,
 *    finish in room n, tunnels may be reused. Maximum score, or -1 if it can be made arbitrarily
 *    large. n ≤ 2500, m ≤ 5000.
 *      n 4, tunnels 1-2:3, 2-4:-1, 1-3:-2, 3-4:7 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Longest path = shortest path with negated weights -> Bellman-Ford (negatives allowed).
 *    "Arbitrarily large" = a POSITIVE cycle (negative after negation) that lies on some route from
 *    1 to n: reachable FROM 1 and able to REACH n. Nodes still improving in round n are affected by
 *    such a cycle; it matters only if that node can reach n (and was reached from 1).
 *    So: n-1 rounds; then one more round marking improvable nodes; answer -1 if any marked node is
 *    reachable from 1 and can reach n (reverse-graph DFS from n).
 *
 *  APPROACH 1 · BELLMAN-FORD + "ANY CYCLE AT ALL" CHECK (wrong: cycles off the route don't matter)
 *  APPROACH 2 · BELLMAN-FORD + ROUTE-AWARE CYCLE CHECK (best)   Time O(n · m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Negate scores and run Bellman-Ford from room 1. After n − 1 rounds, any edge that still relaxes
 *     touches a positive-score cycle. If such a node is reachable from 1 and can reach n, the score is
 *     unbounded; otherwise the answer is −dist[n]."
 *
 *  EDGE CASES   positive cycle unreachable from 1 or unable to reach n (ignore it).
 * ============================================================================
 */

import java.util.*;

public class M02_HighScore {

    static final long INF = Long.MAX_VALUE / 4;

    static boolean[] reach(int n, int[][] t, int start, boolean reverse) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : t) if (reverse) a.get(e[1]).add(e[0]); else a.get(e[0]).add(e[1]);
        boolean[] seen = new boolean[n + 1]; seen[start] = true; Deque<Integer> st = new ArrayDeque<>(List.of(start));
        while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
        return seen;
    }

    static long highScore(int n, int[][] tunnels) {                     // Long.MIN_VALUE == "-1" (unbounded)
        long[] d = new long[n + 1]; Arrays.fill(d, INF); d[1] = 0;
        for (int it = 1; it < n; it++) for (int[] e : tunnels) if (d[e[0]] < INF && d[e[0]] - e[2] < d[e[1]]) d[e[1]] = d[e[0]] - e[2];
        boolean[] fromStart = reach(n, tunnels, 1, false), toEnd = reach(n, tunnels, n, true);
        for (int[] e : tunnels)
            if (d[e[0]] < INF && d[e[0]] - e[2] < d[e[1]] && fromStart[e[1]] && toEnd[e[1]]) return Long.MIN_VALUE;
        return -d[n];
    }

    // reference: best score with exactly up to L tunnels via DP; if allowing more tunnels keeps improving
    // the score far beyond the n-tunnel optimum, it's unbounded.
    static long reference(int n, int[][] tunnels) {
        int L = 4 * n + 4;
        long NEG = Long.MIN_VALUE / 4;
        long[] best = new long[n + 1]; Arrays.fill(best, NEG); best[1] = 0;
        long atN = NEG, atLimit = NEG;
        for (int step = 1; step <= L; step++) {
            long[] nx = best.clone();
            for (int[] e : tunnels) if (best[e[0]] > NEG) nx[e[1]] = Math.max(nx[e[1]], best[e[0]] + e[2]);
            best = nx;
            if (step == 2 * n) atN = best[n];
        }
        atLimit = best[n];
        return atLimit > atN ? Long.MIN_VALUE : atN;
    }

    public static void main(String[] args) {
        check("example", 5L, highScore(4, new int[][]{{1, 2, 3}, {2, 4, -1}, {1, 3, -2}, {3, 4, 7}}));
        check("positive cycle on route", Long.MIN_VALUE, highScore(3, new int[][]{{1, 2, 1}, {2, 1, 1}, {2, 3, 0}}));
        check("positive cycle off route", 1L, highScore(4, new int[][]{{1, 4, 1}, {2, 3, 5}, {3, 2, 5}}));
        Random r = new Random(318);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(5), m = 1 + r.nextInt(3 * n);
            int[][] tu = new int[m][];
            for (int i = 0; i < m; i++) tu[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n), r.nextInt(21) - 10};
            tu[0] = new int[]{1, n, r.nextInt(21) - 10};                  // guarantee 1 -> n reachable
            same("random", reference(n, tu), highScore(n, tu));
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
