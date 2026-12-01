/*
 * ============================================================================
 *  HARD 04 : HAMILTONIAN FLIGHTS                              CSES 1690
 *  https://cses.fi/problemset/task/1690
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java H04_HamiltonianFlights.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n cities (<= 20), m one-way flights (repeated flights count as different routes). Count routes from
 *    city 1 to city n that visit EVERY city exactly once, mod 1e9+7.
 *      my example: n 4, flights 1→2, 2→3, 3→4, 1→3, 3→2, 2→4 -> 2   (1-2-3-4, 1-3-2-4)
 *
 *  HOW TO THINK ABOUT IT
 *    ways[mask][v] = routes starting at city 1, visiting exactly `mask`, currently at v.
 *        ways[mask | bit(u)][u] += ways[mask][v] · cnt[v][u]      for unvisited u
 *    Pruning that matters at n = 20 (2^20 · 20 · 20 = 4·10^8):
 *      - only masks containing city 1;
 *      - city n may only be entered LAST (skip transitions into n unless it completes the mask);
 *      - iterate predecessors via an in-list instead of all n.
 *
 *  APPROACH 1 · DFS OVER ALL SIMPLE PATHS                Time O(n!)
 *  APPROACH 2 · dp[mask][last] (best)                    Time O(2^n · n^2)  Space O(2^n · n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Count Hamiltonian paths with DP over (visited set, current city). The order inside the set doesn't
 *     matter for the future. I only allow city n as the final step, which also cuts the work in half."
 *
 *  EDGE CASES   no route -> 0; multiple identical flights multiply the count.
 * ============================================================================
 */

import java.util.*;

public class H04_HamiltonianFlights {

    static final int MOD = 1_000_000_007;

    static long dfs(int[][] cnt, int n, int v, int mask) {
        if (v == n - 1) return mask == (1 << n) - 1 ? 1 : 0;
        long w = 0;
        for (int u = 0; u < n; u++) if ((mask >> u & 1) == 0 && cnt[v][u] > 0) w += cnt[v][u] * dfs(cnt, n, u, mask | 1 << u);
        return w;
    }

    static int countRoutes(int n, int[][] flights) {
        int[][] cnt = new int[n][n];
        for (int[] f : flights) cnt[f[0] - 1][f[1] - 1]++;
        int full = (1 << n) - 1;
        int[][] ways = new int[1 << n][n];
        ways[1][0] = 1;
        for (int mask = 1; mask <= full; mask += 2) {                       // odd masks only: city 1 (bit 0) visited
            if ((mask >> (n - 1) & 1) == 1 && mask != full) continue;       // reached city n early: dead end
            for (int v = 0; v < n; v++) {
                int w = ways[mask][v]; if (w == 0) continue;
                for (int u = 0; u < n; u++) {
                    if ((mask >> u & 1) == 1 || cnt[v][u] == 0) continue;
                    int nm = mask | 1 << u;
                    if (u == n - 1 && nm != full) continue;                  // n only as the last city
                    ways[nm][u] = (int) ((ways[nm][u] + (long) w * cnt[v][u]) % MOD);
                }
            }
        }
        return ways[full][n - 1];
    }

    public static void main(String[] args) {
        check("my example", 2, countRoutes(4, new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}, {3, 2}, {2, 4}}));
        check("duplicate flights multiply", 2, countRoutes(2, new int[][]{{1, 2}, {1, 2}}));
        Random r = new Random(529);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(6), m = r.nextInt(3 * n); int[][] f = new int[m][];
            for (int i = 0; i < m; i++) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a == b) b = a % n + 1; f[i] = new int[]{a, b}; }
            int[][] cnt = new int[n][n]; for (int[] x : f) cnt[x[0] - 1][x[1] - 1]++;
            same("random", (int) (dfs(cnt, n, 0, 1) % MOD), countRoutes(n, f));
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
