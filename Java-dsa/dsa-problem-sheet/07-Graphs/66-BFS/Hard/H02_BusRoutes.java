/*
 * ============================================================================
 *  HARD 02 : BUS ROUTES                                       LeetCode #815
 *  https://leetcode.com/problems/bus-routes/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java H02_BusRoutes.java
 * ============================================================================
 *
 *  PROBLEM
 *    routes[i] is a bus loop through its stops. Starting at stop `source` (not on a bus),
 *    minimum number of BUSES to take to reach `target`, or -1. Stops up to 10^6, total stops
 *    in routes up to 10^5.
 *      [[1,2,7],[3,6,7]], 1 -> 6 : 2
 *
 *  HOW TO THINK ABOUT IT
 *    Cost counts buses, not stops. Treat each ROUTE as a node: boarding a route costs 1, and you
 *    can transfer between two routes that share a stop.
 *    Build stop -> list of routes. BFS over routes:
 *      level 1 = routes through source; from a route, every stop on it leads to all routes
 *      through that stop (unvisited). Answer = level of the first route containing target.
 *    Mark each STOP processed too, so a busy stop's route list is scanned only once.
 *
 *  APPROACH 1 · BFS OVER (stop) WITH 0/1 COSTS, SCANNING ALL ROUTES PER STOP   O(stops · routes · len)
 *  APPROACH 2 · BFS OVER ROUTES VIA stop -> routes MAP (best)                    O(Σ |route|)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each reached stop, look through every route that contains it — repeated scans."
 *    Best:  "Index routes by stop. BFS where each level is one more bus: from the current buses, every
 *            stop they serve gives the next buses. Visited flags for both routes and stops keep it
 *            linear in the input size."
 *
 *  EDGE CASES   source == target -> 0; source not on any route -> -1.
 * ============================================================================
 */

import java.util.*;

public class H02_BusRoutes {

    static int brute(int[][] routes, int source, int target) {      // BFS over stops; each level = one more bus
        if (source == target) return 0;
        Set<Integer> reached = new HashSet<>(List.of(source));
        boolean[] usedRoute = new boolean[routes.length];
        for (int buses = 1; ; buses++) {
            Set<Integer> next = new HashSet<>();
            for (int i = 0; i < routes.length; i++) {
                if (usedRoute[i]) continue;
                boolean touches = false;
                for (int s : routes[i]) if (reached.contains(s)) { touches = true; break; }
                if (!touches) continue;
                usedRoute[i] = true;
                for (int s : routes[i]) { if (s == target) return buses; next.add(s); }
            }
            if (next.isEmpty()) return -1;
            reached.addAll(next);
        }
    }

    static int numBusesToDestination(int[][] routes, int source, int target) {
        if (source == target) return 0;
        Map<Integer, List<Integer>> byStop = new HashMap<>();
        for (int i = 0; i < routes.length; i++) for (int s : routes[i]) byStop.computeIfAbsent(s, x -> new ArrayList<>()).add(i);
        boolean[] usedRoute = new boolean[routes.length];
        Set<Integer> usedStop = new HashSet<>(List.of(source));
        Deque<Integer> q = new ArrayDeque<>();
        for (int rt : byStop.getOrDefault(source, List.of())) { usedRoute[rt] = true; q.add(rt); }
        for (int buses = 1; !q.isEmpty(); buses++)
            for (int k = q.size(); k > 0; k--) {
                int rt = q.poll();
                for (int s : routes[rt]) {
                    if (s == target) return buses;
                    if (!usedStop.add(s)) continue;
                    for (int nx : byStop.get(s)) if (!usedRoute[nx]) { usedRoute[nx] = true; q.add(nx); }
                }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 2, numBusesToDestination(new int[][]{{1, 2, 7}, {3, 6, 7}}, 1, 6));
        check("example 2", -1, numBusesToDestination(new int[][]{{7, 12}, {4, 5, 15}, {6}, {15, 19}, {9, 12, 13}}, 15, 12));
        Random r = new Random(258);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(6);
            int[][] routes = new int[m][];
            for (int i = 0; i < m; i++) routes[i] = r.ints(1 + r.nextInt(5), 0, 15).distinct().toArray();
            int s = r.nextInt(15), d = r.nextInt(15);
            same("random", brute(routes, s, d), numBusesToDestination(routes, s, d));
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
