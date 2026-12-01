/*
 * ============================================================================
 *  HARD 01 : COIN COLLECTOR                                   CSES #1686
 *  https://cses.fi/problemset/task/1686
 *  Stage 7 · Pattern 79 · Strongly Connected Components
 *  Run:  java H01_CoinCollector.java
 * ============================================================================
 *
 *  PROBLEM (in my own words)
 *    n rooms with k_i coins, m one-way tunnels. Start anywhere, walk anywhere (rooms may be revisited),
 *    collect each room's coins the first time you enter. Maximum coins.
 *      n 4, coins [4,5,2,7], tunnels 1->2, 2->1, 1->3, 2->4 -> 16
 *      (rooms 1 and 2 together = 9, then the better branch: room 4 = 7)
 *
 *  HOW TO THINK ABOUT IT
 *    Inside an SCC you can visit every room and come back, so you get ALL its coins. Collapse SCCs
 *    (weight = coin sum); the condensation is a DAG; the answer is the heaviest path in that DAG:
 *        best[c] = weight[c] + max(best[d] for c -> d)
 *    Kosaraju produces components in topological order of the condensation (first found = a source),
 *    so process them in reverse for the DP.
 *
 *  APPROACH 1 · EXPLORE WALKS (state = set of collected rooms) — exponential (tiny n)
 *  APPROACH 2 · SCC CONDENSATION + DAG DP (best)         Time O(n + m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A strongly connected component can be fully collected, so I collapse each into one node worth its
 *     coins. The condensed graph has no cycles, so the best route is a longest path in a DAG, done
 *     with DP in topological order."
 *
 *  EDGE CASES   single room; all rooms in one cycle (take everything).
 * ============================================================================
 */

import java.util.*;

public class H01_CoinCollector {

    static long brute(int n, long[] coins, int[][] tunnels) {          // explore every (room, collected set) state
        List<List<Integer>> g = new ArrayList<>(); for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : tunnels) g.get(e[0] - 1).add(e[1] - 1);
        long best = 0;
        Set<Long> seen = new HashSet<>();
        Deque<long[]> st = new ArrayDeque<>();
        for (int s = 0; s < n; s++) { st.push(new long[]{s, 1L << s}); seen.add(((long) s << 20) | (1L << s)); }
        while (!st.isEmpty()) {
            long[] cur = st.pop(); int u = (int) cur[0]; long mask = cur[1];
            long sum = 0; for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sum += coins[i];
            best = Math.max(best, sum);
            for (int v : g.get(u)) { long nm = mask | (1L << v); long key = ((long) v << 20) | nm; if (seen.add(key)) st.push(new long[]{v, nm}); }
        }
        return best;
    }

    static long maxCoins(int n, long[] coins, int[][] tunnels) {
        List<List<Integer>> g = new ArrayList<>(), rg = new ArrayList<>();
        for (int i = 0; i <= n; i++) { g.add(new ArrayList<>()); rg.add(new ArrayList<>()); }
        for (int[] e : tunnels) { g.get(e[0]).add(e[1]); rg.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n + 1];
        Deque<Integer> finish = new ArrayDeque<>();
        for (int s = 1; s <= n; s++) {
            if (seen[s]) continue;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{s, 0}); seen[s] = true;
            while (!st.isEmpty()) {
                int[] top = st.peek(); int u = top[0];
                if (top[1] < g.get(u).size()) { int v = g.get(u).get(top[1]++); if (!seen[v]) { seen[v] = true; st.push(new int[]{v, 0}); } }
                else { st.pop(); finish.push(u); }
            }
        }
        int[] comp = new int[n + 1]; Arrays.fill(comp, -1);
        List<Long> weight = new ArrayList<>();
        while (!finish.isEmpty()) {                                    // components come out in topological order
            int s = finish.pop();
            if (comp[s] != -1) continue;
            int id = weight.size(); long w = 0;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); comp[s] = id;
            while (!st.isEmpty()) { int u = st.pop(); w += coins[u - 1]; for (int v : rg.get(u)) if (comp[v] == -1) { comp[v] = id; st.push(v); } }
            weight.add(w);
        }
        int C = weight.size();
        List<Set<Integer>> dag = new ArrayList<>(); for (int i = 0; i < C; i++) dag.add(new HashSet<>());
        for (int[] e : tunnels) if (comp[e[0]] != comp[e[1]]) dag.get(comp[e[0]]).add(comp[e[1]]);
        long[] best = new long[C]; long answer = 0;
        for (int c = C - 1; c >= 0; c--) {                             // reverse topological order: successors first
            long nxt = 0; for (int d : dag.get(c)) nxt = Math.max(nxt, best[d]);
            best[c] = weight.get(c) + nxt;
            answer = Math.max(answer, best[c]);
        }
        return answer;
    }

    public static void main(String[] args) {
        check("example", 16L, maxCoins(4, new long[]{4, 5, 2, 7}, new int[][]{{1, 2}, {2, 1}, {1, 3}, {2, 4}}));
        check("chain through all", 18L, maxCoins(4, new long[]{4, 5, 2, 7}, new int[][]{{1, 2}, {2, 1}, {1, 3}, {3, 4}}));
        Random r = new Random(341);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7), m = r.nextInt(2 * n + 1);
            long[] coins = new long[n]; for (int i = 0; i < n; i++) coins[i] = 1 + r.nextInt(10);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{1 + r.nextInt(n), 1 + r.nextInt(n)};
            same("random", brute(n, coins, e), maxCoins(n, coins, e));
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
