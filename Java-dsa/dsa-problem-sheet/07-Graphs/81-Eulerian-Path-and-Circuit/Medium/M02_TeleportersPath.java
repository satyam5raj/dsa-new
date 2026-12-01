/*
 * ============================================================================
 *  MEDIUM 02 : TELEPORTERS PATH                               CSES #1693
 *  https://cses.fi/problemset/task/1693
 *  Stage 7 · Pattern 81 · Eulerian Path and Circuit
 *  Run:  java M02_TeleportersPath.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n levels, m one-way teleporters. Start at level 1, end at level n, use EVERY teleporter exactly
 *    once. Output the levels visited, or "IMPOSSIBLE".
 *
 *  HOW TO THINK ABOUT IT
 *    Directed Euler path from 1 to n:
 *      out(1) - in(1) = 1, in(n) - out(n) = 1, every other level in = out
 *      (if 1 == n would be a circuit; here n ≥ 2)
 *    plus connectivity: Hierholzer from 1 must consume all m edges, and the route must END at n.
 *
 *  APPROACH 1 · BACKTRACKING OVER TELEPORTER ORDERS (tiny)   exponential
 *  APPROACH 2 · DEGREE CHECK + HIERHOLZER (best)             Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Balance in and out degrees with the two required exceptions at levels 1 and n, then run
 *     Hierholzer from level 1. If the route uses all m teleporters it's the answer; otherwise some
 *     teleporters are unreachable."
 *
 *  EDGE CASES   no teleporters (impossible unless n = 1, excluded); unreachable teleporters.
 * ============================================================================
 */

import java.util.*;

public class M02_TeleportersPath {

    static boolean bruteExists(int n, int[][] t) { return bt(n, t, 1, new boolean[t.length], 0); }
    private static boolean bt(int n, int[][] t, int u, boolean[] used, int c) {
        if (c == t.length) return u == n;
        for (int i = 0; i < t.length; i++) if (!used[i] && t[i][0] == u) { used[i] = true; if (bt(n, t, t[i][1], used, c + 1)) return true; used[i] = false; }
        return false;
    }

    static List<Integer> teleportersPath(int n, int[][] tel) {        // empty = IMPOSSIBLE
        int m = tel.length;
        List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        int[] in = new int[n + 1], out = new int[n + 1];
        for (int[] e : tel) { adj.get(e[0]).add(e[1]); out[e[0]]++; in[e[1]]++; }
        for (int v = 1; v <= n; v++) {
            int diff = out[v] - in[v];
            if (v == 1 && diff != 1) return List.of();
            if (v == n && diff != -1) return List.of();
            if (v != 1 && v != n && diff != 0) return List.of();
        }
        int[] ptr = new int[n + 1];
        Deque<Integer> st = new ArrayDeque<>(List.of(1));
        LinkedList<Integer> route = new LinkedList<>();
        while (!st.isEmpty()) {
            int u = st.peek();
            if (ptr[u] < adj.get(u).size()) st.push(adj.get(u).get(ptr[u]++));
            else route.addFirst(st.pop());
        }
        return route.size() == m + 1 && route.getLast() == n ? route : List.of();
    }

    static boolean valid(int n, int[][] t, List<Integer> r) {
        if (r.size() != t.length + 1 || r.get(0) != 1 || r.get(r.size() - 1) != n) return false;
        Map<Long, Integer> avail = new HashMap<>(); for (int[] e : t) avail.merge((long) e[0] * 1000 + e[1], 1, Integer::sum);
        for (int i = 0; i + 1 < r.size(); i++) if (avail.merge((long) r.get(i) * 1000 + r.get(i + 1), -1, Integer::sum) < 0) return false;
        return true;
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2}, {1, 3}, {2, 4}, {3, 1}, {4, 2}, {2, 5}};
        List<Integer> got = teleportersPath(5, ex);
        check("example valid", true, valid(5, ex, got));
        Random r = new Random(349);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(4), m = 1 + r.nextInt(6);
            int[][] tl = new int[m][]; for (int i = 0; i < m; i++) tl[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n)};
            if (r.nextBoolean()) {                                      // build from a random walk 1 -> ... ending at n sometimes
                List<int[]> w = new ArrayList<>(); int cur = 1;
                for (int k = 0; k < m; k++) { int nx = k == m - 1 ? n : 1 + r.nextInt(n); w.add(new int[]{cur, nx}); cur = nx; }
                Collections.shuffle(w, r); tl = w.toArray(new int[0][]);
            }
            List<Integer> res = teleportersPath(n, tl);
            same("exists", bruteExists(n, tl), !res.isEmpty());
            if (!res.isEmpty()) same("valid", true, valid(n, tl, res));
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
