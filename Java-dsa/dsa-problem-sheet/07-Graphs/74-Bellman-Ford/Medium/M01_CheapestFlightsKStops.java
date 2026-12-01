/*
 * ============================================================================
 *  MEDIUM 01 : CHEAPEST FLIGHTS WITHIN K STOPS                LeetCode #787
 *  https://leetcode.com/problems/cheapest-flights-within-k-stops/
 *  Stage 7 · Pattern 74 · Bellman-Ford
 *  Run:  java M01_CheapestFlightsKStops.java
 * ============================================================================
 *
 *  PROBLEM
 *    n cities, flights [from, to, price]. Cheapest price src -> dst with AT MOST k stops (k + 1
 *    flights), or -1.
 *      n 4, [[0,1,100],[1,2,100],[2,0,100],[1,3,600],[2,3,200]], src 0, dst 3, k 1 -> 700
 *
 *  HOW TO THINK ABOUT IT
 *    Plain Dijkstra fails: the cheapest route may use too many flights, and a pricier route with
 *    fewer flights is pruned away.
 *    Bellman-Ford with exactly k + 1 rounds: after round i, cost[v] = cheapest with <= i flights.
 *    CRUCIAL: relax from a COPY of the previous round's costs; otherwise one round could chain
 *    several flights and break the limit.
 *    BFS by stop levels (prices as distances, prune when not cheaper) is the same idea.
 *
 *  APPROACH 1 · DFS OVER ALL ROUTES WITH <= k+1 FLIGHTS   exponential
 *  APPROACH 2 · BELLMAN-FORD, k+1 ROUNDS ON A COPY (pattern)   Time O(k · E)
 *  APPROACH 3 · BFS LEVEL BY LEVEL (one level = one flight)    Time O(k · E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Try every route up to k + 1 flights, keep the cheapest."
 *    BF:  "Run k + 1 relaxation rounds. Each round reads last round's prices so it adds at most one
 *          flight to any route."
 *    BFS: "Expand by number of flights; carry the price and only continue when it beats the best
 *          price known for that city."
 *
 *  EDGE CASES   src == dst handled by k rounds (cost 0); no route -> -1.
 * ============================================================================
 */

import java.util.*;

public class M01_CheapestFlightsKStops {

    static int best;
    static int brute(int n, int[][] flights, int src, int dst, int k) {
        best = Integer.MAX_VALUE;
        dfs(flights, src, dst, k + 1, 0);
        return best == Integer.MAX_VALUE ? -1 : best;
    }
    private static void dfs(int[][] f, int u, int dst, int left, int cost) {
        if (cost >= best) return;
        if (u == dst) { best = cost; return; }
        if (left == 0) return;
        for (int[] e : f) if (e[0] == u) dfs(f, e[1], dst, left - 1, cost + e[2]);
    }

    static int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        int[] cost = new int[n]; Arrays.fill(cost, Integer.MAX_VALUE); cost[src] = 0;
        for (int round = 0; round <= k; round++) {
            int[] next = cost.clone();                                 // read last round only
            for (int[] f : flights) if (cost[f[0]] != Integer.MAX_VALUE && cost[f[0]] + f[2] < next[f[1]]) next[f[1]] = cost[f[0]] + f[2];
            cost = next;
        }
        return cost[dst] == Integer.MAX_VALUE ? -1 : cost[dst];
    }

    static int viaBFS(int n, int[][] flights, int src, int dst, int k) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] f : flights) adj.get(f[0]).add(new int[]{f[1], f[2]});
        int[] bestCost = new int[n]; Arrays.fill(bestCost, Integer.MAX_VALUE); bestCost[src] = 0;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{src, 0});
        for (int level = 0; level <= k && !q.isEmpty(); level++)
            for (int s = q.size(); s > 0; s--) {
                int[] p = q.poll();
                for (int[] e : adj.get(p[0])) { int c = p[1] + e[1]; if (c < bestCost[e[0]]) { bestCost[e[0]] = c; q.add(new int[]{e[0], c}); } }
            }
        return bestCost[dst] == Integer.MAX_VALUE ? -1 : bestCost[dst];
    }

    public static void main(String[] args) {
        check("example 1", 700, findCheapestPrice(4, new int[][]{{0, 1, 100}, {1, 2, 100}, {2, 0, 100}, {1, 3, 600}, {2, 3, 200}}, 0, 3, 1));
        check("example 2", 200, findCheapestPrice(3, new int[][]{{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 1));
        check("example 3", 500, findCheapestPrice(3, new int[][]{{0, 1, 100}, {1, 2, 100}, {0, 2, 500}}, 0, 2, 0));
        Random r = new Random(317);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(6);
            Set<List<Integer>> s = new HashSet<>();
            for (int i = r.nextInt(3 * n); i > 0; i--) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(a, b)); }
            int[][] f = s.stream().map(x -> new int[]{x.get(0), x.get(1), 1 + r.nextInt(50)}).toArray(int[][]::new);
            int src = r.nextInt(n), dst; do dst = r.nextInt(n); while (dst == src);
            int k = r.nextInt(n);
            int want = brute(n, f, src, dst, k);
            same("bellman", want, findCheapestPrice(n, f, src, dst, k));
            same("bfs", want, viaBFS(n, f, src, dst, k));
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
