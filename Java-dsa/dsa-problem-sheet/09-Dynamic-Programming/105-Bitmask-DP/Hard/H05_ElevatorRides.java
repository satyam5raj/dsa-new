/*
 * ============================================================================
 *  HARD 05 : ELEVATOR RIDES                                   CSES 1653
 *  https://cses.fi/problemset/task/1653
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java H05_ElevatorRides.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n <= 20 people with weights (each <= x), elevator capacity x. Minimum number of rides to bring everyone
 *    up (each ride carries a group with total weight <= x).
 *      n 4, x 10, weights [4,8,6,1] -> 2   ({4,6}, {8,1})
 *
 *  HOW TO THINK ABOUT IT
 *    Same idea as LC 1986 (Work Sessions): dp[mask] = (rides, weight in the last ride), minimised
 *    lexicographically. Add person p: fits -> (rides, last + w); else -> (rides + 1, w).
 *    2^20 · 20 ≈ 2·10^7 transitions.
 *
 *  APPROACH 1 · TRY ALL ORDERS, GREEDY FILL              Time O(n! · n)
 *  APPROACH 2 · dp[mask] = (rides, lastLoad) (best)      Time O(2^n · n)  Space O(2^n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Any packing is some order of people filled greedily into rides. For a given set of people already up,
 *     I keep the fewest rides and, among those, the lightest current ride. Adding a person either fits or
 *     starts a new ride."
 *
 *  EDGE CASES   everyone fits in one ride; everyone needs their own ride.
 * ============================================================================
 */

import java.util.*;

public class H05_ElevatorRides {

    static int bruteOrders(int[] w, int x) { int[] p = new int[w.length]; for (int i = 0; i < p.length; i++) p[i] = i; return perm(w, x, p, 0); }
    private static int perm(int[] w, int x, int[] p, int i) {
        if (i == p.length) { int rides = 1, load = 0; for (int k : p) { if (load + w[k] <= x) load += w[k]; else { rides++; load = w[k]; } } return rides; }
        int best = Integer.MAX_VALUE;
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; best = Math.min(best, perm(w, x, p, i + 1)); t = p[i]; p[i] = p[j]; p[j] = t; }
        return best;
    }

    static int minRides(int[] weight, int x) {
        int n = weight.length, full = (1 << n) - 1;
        int[] rides = new int[1 << n], last = new int[1 << n];
        Arrays.fill(rides, Integer.MAX_VALUE); rides[0] = 1; last[0] = 0;
        for (int mask = 1; mask <= full; mask++)
            for (int p = 0; p < n; p++) {
                if ((mask >> p & 1) == 0) continue;
                int prev = mask ^ 1 << p; if (rides[prev] == Integer.MAX_VALUE) continue;
                int r, l;
                if (last[prev] + weight[p] <= x) { r = rides[prev]; l = last[prev] + weight[p]; }
                else { r = rides[prev] + 1; l = weight[p]; }
                if (r < rides[mask] || (r == rides[mask] && l < last[mask])) { rides[mask] = r; last[mask] = l; }
            }
        return rides[full];
    }

    public static void main(String[] args) {
        check("CSES sample", 2, minRides(new int[]{4, 8, 6, 1}, 10));
        Random r = new Random(530);
        for (int t = 0; t < 200; t++) { int x = 5 + r.nextInt(10); int[] w = randArray(r, 1 + r.nextInt(7), 1, x); same("random", bruteOrders(w, x), minRides(w, x)); }
        int[] big = randArray(new Random(3), 20, 1, 1_000_000_000);
        check("n = 20 (fast)", true, minRides(big, 1_000_000_000) >= 1);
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
