/*
 * ============================================================================
 *  MEDIUM 01 : FLIGHT ROUTES CHECK                            CSES #1682
 *  https://cses.fi/problemset/task/1682
 *  Stage 7 · Pattern 79 · Strongly Connected Components
 *  Run:  java M01_FlightRoutesCheck.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n cities, m one-way flights. Is it possible to fly from ANY city to ANY other? If yes "YES";
 *    otherwise "NO" and a pair (a, b) such that b can't be reached from a.
 *
 *  HOW TO THINK ABOUT IT
 *    "Every city reaches every city" = the whole graph is ONE SCC. It suffices to check:
 *      - from city 1, BFS forward reaches all  (1 reaches everyone)
 *      - from city 1, BFS on the REVERSED graph reaches all  (everyone reaches 1)
 *    Then any a -> 1 -> b works. If forward misses x: pair (1, x). If reversed misses x: pair (x, 1).
 *
 *  APPROACH 1 · BFS FROM EVERY CITY                      Time O(n · (n + m))
 *  APPROACH 2 · TWO BFS FROM CITY 1 (best)               Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If city 1 reaches everyone and everyone reaches city 1, any trip can route through city 1. So one
 *     BFS on the graph and one on the reversed graph decide it, and a missed city gives the witness."
 *
 *  EDGE CASES   n = 1 -> YES.
 * ============================================================================
 */

import java.util.*;

public class M01_FlightRoutesCheck {

    static boolean[] bfs(int n, int[][] f, int s, boolean rev) {
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i <= n; i++) g.add(new ArrayList<>());
        for (int[] e : f) if (rev) g.get(e[1]).add(e[0]); else g.get(e[0]).add(e[1]);
        boolean[] seen = new boolean[n + 1]; seen[s] = true; Deque<Integer> q = new ArrayDeque<>(List.of(s));
        while (!q.isEmpty()) for (int v : g.get(q.poll())) if (!seen[v]) { seen[v] = true; q.add(v); }
        return seen;
    }

    static boolean bruteAllPairs(int n, int[][] f) {
        for (int a = 1; a <= n; a++) { boolean[] s = bfs(n, f, a, false); for (int b = 1; b <= n; b++) if (!s[b]) return false; }
        return true;
    }

    static int[] flightRoutesCheck(int n, int[][] flights) {           // null = YES, else {a, b} with no route a -> b
        boolean[] fwd = bfs(n, flights, 1, false);
        for (int x = 1; x <= n; x++) if (!fwd[x]) return new int[]{1, x};
        boolean[] back = bfs(n, flights, 1, true);
        for (int x = 1; x <= n; x++) if (!back[x]) return new int[]{x, 1};
        return null;
    }

    public static void main(String[] args) {
        int[] ex = flightRoutesCheck(4, new int[][]{{1, 2}, {2, 3}, {3, 1}, {1, 4}});
        check("example NO", true, ex != null);
        check("witness really unreachable", false, bfs(4, new int[][]{{1, 2}, {2, 3}, {3, 1}, {1, 4}}, ex[0], false)[ex[1]]);
        check("cycle YES", true, flightRoutesCheck(3, new int[][]{{1, 2}, {2, 3}, {3, 1}}) == null);
        Random r = new Random(339);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7), m = r.nextInt(3 * n);
            int[][] f = new int[m][]; for (int i = 0; i < m; i++) f[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n)};
            int[] got = flightRoutesCheck(n, f);
            same("decision", bruteAllPairs(n, f), got == null);
            if (got != null) same("witness valid", false, bfs(n, f, got[0], false)[got[1]]);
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
