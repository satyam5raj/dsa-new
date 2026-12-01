/*
 * ============================================================================
 *  EASY 02 : ROUND TRIP                                       CSES #1669
 *  https://cses.fi/problemset/task/1669
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java E02_RoundTrip.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n cities, m two-way roads (no duplicates, no self-loops). Find a round trip that starts and
 *    ends in the same city, visits at least 2 other cities, and never reuses a road. Output the
 *    route (first city repeated at the end), or "IMPOSSIBLE".
 *      n 5, roads 1-3 1-2 5-3 1-5 2-4 -> e.g. [3, 5, 1, 3]
 *
 *  HOW TO THINK ABOUT IT
 *    Undirected cycle detection: DFS keeping parent[]. Reaching an already-visited neighbour that
 *    is NOT the parent means a back edge u -> v; the cycle is v -> ... -> u (follow parents from
 *    u up to v) -> v. Since there are no multi-edges, such a cycle has >= 3 cities.
 *
 *  APPROACH 1 · FOR EACH EDGE, REMOVE IT AND TEST CONNECTIVITY   Time O(m · (n + m))  (existence only)
 *  APPROACH 2 · DFS WITH PARENTS, REBUILD THE CYCLE (best)       Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "A cycle exists iff some edge's endpoints stay connected without it."
 *    DFS:   "Iterative DFS with parent pointers; the first non-parent visited neighbour closes a cycle,
 *            which I rebuild by walking parents from the current node back to that neighbour."
 *
 *  EDGE CASES   forest -> IMPOSSIBLE; several components (start DFS from every unvisited city).
 * ============================================================================
 */

import java.util.*;

public class E02_RoundTrip {

    static List<List<Integer>> adj(int n, int[][] roads) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] e : roads) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }

    static boolean bruteHasCycle(int n, int[][] roads) {
        for (int skip = 0; skip < roads.length; skip++) {
            List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
            for (int i = 0; i < roads.length; i++) if (i != skip) { a.get(roads[i][0]).add(roads[i][1]); a.get(roads[i][1]).add(roads[i][0]); }
            boolean[] seen = new boolean[n + 1]; Deque<Integer> st = new ArrayDeque<>(List.of(roads[skip][0])); seen[roads[skip][0]] = true;
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
            if (seen[roads[skip][1]]) return true;
        }
        return false;
    }

    static List<Integer> roundTrip(int n, int[][] roads) {
        List<List<Integer>> a = adj(n, roads);
        int[] parent = new int[n + 1];
        boolean[] seen = new boolean[n + 1];
        for (int s = 1; s <= n; s++) {
            if (seen[s]) continue;
            Deque<int[]> st = new ArrayDeque<>();                     // {node, next neighbour index}
            st.push(new int[]{s, 0}); seen[s] = true; parent[s] = 0;
            while (!st.isEmpty()) {
                int[] top = st.peek(); int u = top[0];
                if (top[1] == a.get(u).size()) { st.pop(); continue; }
                int v = a.get(u).get(top[1]++);
                if (v == parent[u]) continue;
                if (seen[v]) {                                        // back edge u - v closes a cycle
                    LinkedList<Integer> cyc = new LinkedList<>();
                    cyc.add(v);
                    for (int x = u; x != v; x = parent[x]) cyc.addFirst(x);
                    cyc.addFirst(v);
                    return cyc;
                }
                seen[v] = true; parent[v] = u; st.push(new int[]{v, 0});
            }
        }
        return List.of();                                            // IMPOSSIBLE
    }

    static boolean validTrip(int n, int[][] roads, List<Integer> trip) {
        if (trip.size() < 4 || !trip.get(0).equals(trip.get(trip.size() - 1))) return false;
        Set<Long> road = new HashSet<>(), used = new HashSet<>();
        for (int[] e : roads) road.add((long) Math.min(e[0], e[1]) * 1000 + Math.max(e[0], e[1]));
        Set<Integer> cities = new HashSet<>();
        for (int i = 0; i + 1 < trip.size(); i++) {
            int a = trip.get(i), b = trip.get(i + 1); long k = (long) Math.min(a, b) * 1000 + Math.max(a, b);
            if (!road.contains(k) || !used.add(k) || !cities.add(a)) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 3}, {1, 2}, {5, 3}, {1, 5}, {2, 4}};
        List<Integer> trip = roundTrip(5, ex);
        check("example valid", true, validTrip(5, ex, trip));
        check("tree -> impossible", List.of(), roundTrip(4, new int[][]{{1, 2}, {2, 3}, {2, 4}}));
        Random r = new Random(270);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(n + 2); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] roads = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            boolean want = bruteHasCycle(n, roads);
            List<Integer> got = roundTrip(n, roads);
            same("exists", want, !got.isEmpty());
            if (want) same("valid", true, validTrip(n, roads, got));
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
