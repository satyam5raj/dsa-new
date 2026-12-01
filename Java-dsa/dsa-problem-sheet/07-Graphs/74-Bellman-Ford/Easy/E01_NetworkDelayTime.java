/*
 * ============================================================================
 *  EASY 01 : NETWORK DELAY TIME  (revisited as Bellman-Ford)   LeetCode #743
 *  https://leetcode.com/problems/network-delay-time/
 *  Stage 7 · Pattern 74 · Bellman-Ford
 *  Run:  java E01_NetworkDelayTime.java
 *  Full write-up (Bellman-Ford, Dijkstra, Floyd): 07-Graphs/73-Dijkstra/Medium/M01_NetworkDelayTime.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    With non-negative weights Dijkstra is faster, but Bellman-Ford is the general tool. Two
 *    practical improvements:
 *      - EARLY STOP: if a full round changes nothing, all distances are final.
 *      - SPFA: keep a queue of nodes whose distance just improved; only their outgoing edges can
 *        improve anything next.
 *    Relaxation counts are printed to show the difference.
 *
 *  APPROACH 1 · BELLMAN-FORD, ALL V−1 ROUNDS             Time O(V · E)
 *  APPROACH 2 · BELLMAN-FORD WITH EARLY STOP             Time O(rounds · E)
 *  APPROACH 3 · SPFA (QUEUE-BASED)                       Time O(V · E) worst, usually ~O(E)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Bellman-Ford relaxes every edge repeatedly; I can stop as soon as a round changes nothing.
 *     SPFA goes further and only re-examines edges out of nodes that just improved."
 * ============================================================================
 */

import java.util.*;

public class E01_NetworkDelayTime {

    static long relaxations;

    static int answer(int[] d, int n) { int best = 0; for (int v = 1; v <= n; v++) { if (d[v] == Integer.MAX_VALUE) return -1; best = Math.max(best, d[v]); } return best; }

    static int fullRounds(int[][] times, int n, int k) {
        int[] d = new int[n + 1]; Arrays.fill(d, Integer.MAX_VALUE); d[k] = 0;
        for (int it = 1; it < n; it++) for (int[] e : times) { relaxations++; if (d[e[0]] != Integer.MAX_VALUE && d[e[0]] + e[2] < d[e[1]]) d[e[1]] = d[e[0]] + e[2]; }
        return answer(d, n);
    }

    static int networkDelayTime(int[][] times, int n, int k) {           // early stop
        int[] d = new int[n + 1]; Arrays.fill(d, Integer.MAX_VALUE); d[k] = 0;
        for (int it = 1; it < n; it++) {
            boolean changed = false;
            for (int[] e : times) { relaxations++; if (d[e[0]] != Integer.MAX_VALUE && d[e[0]] + e[2] < d[e[1]]) { d[e[1]] = d[e[0]] + e[2]; changed = true; } }
            if (!changed) break;
        }
        return answer(d, n);
    }

    static int spfa(int[][] times, int n, int k) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : times) adj.get(e[0]).add(new int[]{e[1], e[2]});
        int[] d = new int[n + 1]; Arrays.fill(d, Integer.MAX_VALUE); d[k] = 0;
        boolean[] inQ = new boolean[n + 1];
        Deque<Integer> q = new ArrayDeque<>(List.of(k)); inQ[k] = true;
        while (!q.isEmpty()) {
            int u = q.poll(); inQ[u] = false;
            for (int[] e : adj.get(u)) { relaxations++; if (d[u] + e[1] < d[e[0]]) { d[e[0]] = d[u] + e[1]; if (!inQ[e[0]]) { inQ[e[0]] = true; q.add(e[0]); } } }
        }
        return answer(d, n);
    }

    public static void main(String[] args) {
        check("example 1", 2, networkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2));
        check("example 3", -1, networkDelayTime(new int[][]{{1, 2, 1}}, 2, 2));
        Random r = new Random(316);
        long a = 0, b = 0, c = 0;
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(15), m = r.nextInt(4 * n);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) { int u = 1 + r.nextInt(n), v; do v = 1 + r.nextInt(n); while (v == u); e[i] = new int[]{u, v, r.nextInt(101)}; }
            int k = 1 + r.nextInt(n);
            relaxations = 0; int want = fullRounds(e, n, k); a += relaxations;
            relaxations = 0; same("early stop", want, networkDelayTime(e, n, k)); b += relaxations;
            relaxations = 0; same("spfa", want, spfa(e, n, k)); c += relaxations;
        }
        System.out.println("  relaxations: full=" + a + "  early-stop=" + b + "  spfa=" + c);
        check("early stop never does more work", true, b <= a);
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
