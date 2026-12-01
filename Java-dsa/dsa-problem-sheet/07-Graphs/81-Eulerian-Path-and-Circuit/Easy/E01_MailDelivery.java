/*
 * ============================================================================
 *  EASY 01 : MAIL DELIVERY                                    CSES #1691
 *  https://cses.fi/problemset/task/1691
 *  Stage 7 · Pattern 81 · Eulerian Path and Circuit
 *  Run:  java E01_MailDelivery.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n crossings, m two-way streets. Start and end at crossing 1, walk every street EXACTLY once.
 *    Output the route (crossings in order) or "IMPOSSIBLE".
 *      n 6, streets 1-2 1-3 2-3 2-4 2-6 3-5 3-6 4-5 -> e.g. 1 2 6 3 2 4 5 3 1
 *
 *  HOW TO THINK ABOUT IT
 *    Eulerian CIRCUIT from 1 in an undirected graph exists iff every degree is even and all streets
 *    are reachable from 1. Hierholzer: walk unused streets (mark each street id used — both
 *    directions share the id), pop stuck nodes into the route. If the route has m + 1 crossings, all
 *    streets were used.
 *
 *  APPROACH 1 · BACKTRACKING OVER STREET ORDERS (tiny)   exponential
 *  APPROACH 2 · DEGREE CHECK + HIERHOLZER (best)         Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try streets in every order with backtracking."
 *    Euler: "Each visit to a crossing uses two street ends, so all degrees must be even. Hierholzer's
 *            walk with a used-flag per street id builds the circuit; if it used fewer than m streets,
 *            some streets weren't connected to crossing 1."
 *
 *  EDGE CASES   no streets -> [1]; isolated crossings are fine; odd degree -> IMPOSSIBLE.
 * ============================================================================
 */

import java.util.*;

public class E01_MailDelivery {

    static boolean bruteExists(int n, int[][] s) { return bt(s, 1, new boolean[s.length], 0); }
    private static boolean bt(int[][] s, int u, boolean[] used, int count) {
        if (count == s.length) return u == 1;
        for (int i = 0; i < s.length; i++) if (!used[i] && (s[i][0] == u || s[i][1] == u)) { used[i] = true; if (bt(s, s[i][0] == u ? s[i][1] : s[i][0], used, count + 1)) return true; used[i] = false; }
        return false;
    }

    static List<Integer> mailDelivery(int n, int[][] streets) {      // empty = IMPOSSIBLE
        int m = streets.length;
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        int[] deg = new int[n + 1];
        for (int i = 0; i < m; i++) { adj.get(streets[i][0]).add(new int[]{streets[i][1], i}); adj.get(streets[i][1]).add(new int[]{streets[i][0], i}); deg[streets[i][0]]++; deg[streets[i][1]]++; }
        for (int v = 1; v <= n; v++) if (deg[v] % 2 != 0) return List.of();
        boolean[] used = new boolean[m];
        int[] ptr = new int[n + 1];
        Deque<Integer> st = new ArrayDeque<>(List.of(1));
        LinkedList<Integer> route = new LinkedList<>();
        while (!st.isEmpty()) {
            int u = st.peek();
            while (ptr[u] < adj.get(u).size() && used[adj.get(u).get(ptr[u])[1]]) ptr[u]++;   // skip used streets
            if (ptr[u] < adj.get(u).size()) { int[] e = adj.get(u).get(ptr[u]++); used[e[1]] = true; st.push(e[0]); }
            else route.addFirst(st.pop());
        }
        return route.size() == m + 1 ? route : List.of();
    }

    static boolean validCircuit(int[][] s, List<Integer> route) {
        if (route.isEmpty() || route.get(0) != 1 || route.get(route.size() - 1) != 1 || route.size() != s.length + 1) return false;
        Map<Long, Integer> avail = new HashMap<>();
        for (int[] e : s) avail.merge((long) Math.min(e[0], e[1]) * 1000 + Math.max(e[0], e[1]), 1, Integer::sum);
        for (int i = 0; i + 1 < route.size(); i++) { long k = (long) Math.min(route.get(i), route.get(i + 1)) * 1000 + Math.max(route.get(i), route.get(i + 1)); if (avail.merge(k, -1, Integer::sum) < 0) return false; }
        return true;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {1, 3}, {2, 3}, {2, 4}, {2, 6}, {3, 5}, {3, 6}, {4, 5}};
        check("example valid", true, validCircuit(ex, mailDelivery(6, ex)));
        check("odd degree", List.of(), mailDelivery(3, new int[][]{{1, 2}, {2, 3}}));
        Random r = new Random(347);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(7); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] st = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            List<Integer> got = mailDelivery(n, st);
            same("exists", bruteExists(n, st), !got.isEmpty());
            if (!got.isEmpty()) same("valid", true, validCircuit(st, got));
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
