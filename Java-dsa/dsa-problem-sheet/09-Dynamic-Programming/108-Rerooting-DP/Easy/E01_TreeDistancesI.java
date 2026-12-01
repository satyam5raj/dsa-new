/*
 * ============================================================================
 *  EASY 01 : TREE DISTANCES I                                 CSES 1132
 *  https://cses.fi/problemset/task/1132
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java E01_TreeDistancesI.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Tree with n nodes (<= 2·10^5). For every node, the maximum distance (in edges) to any other node.
 *      n 5, edges (1,2),(1,3),(3,4),(3,5) -> 2 3 2 3 3
 *
 *  HOW TO THINK ABOUT IT
 *    Fact: the farthest node from any v is an endpoint of a diameter (a, b) -> answer = max(dist(a, v),
 *    dist(b, v)): three BFS total.
 *    Rerooting (the general technique): down1[v], down2[v] = best and second-best downward depths through
 *    DIFFERENT children; up[v] = longest path starting at v that goes through its parent:
 *        up[c] = 1 + max(up[p], (down1[p] came through c) ? down2[p] : down1[p])
 *        answer[v] = max(down1[v], up[v])
 *
 *  APPROACH 1 · BFS FROM EVERY NODE                      Time O(n^2)
 *  APPROACH 2 · DIAMETER ENDPOINTS, THREE BFS            Time O(n)
 *  APPROACH 3 · REROOTING WITH TOP-TWO DEPTHS            Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "From any node, the longest path either goes down into its subtree or up through its parent. Down
 *     values come from a post-order pass. The up value for a child is 1 + the best of the parent's up value
 *     and the parent's best downward branch that isn't this child — which is why I keep the top two."
 *
 *  EDGE CASES   n = 1 -> 0; path graph (deep) -> iterative.
 * ============================================================================
 */

import java.util.*;

public class E01_TreeDistancesI {

    static List<List<Integer>> adj(int n, int[][] e) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); } return a; }
    static int[] bfs(List<List<Integer>> a, int s) { int[] d = new int[a.size()]; Arrays.fill(d, -1); d[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } return d; }

    static int[] brute(int n, int[][] e) { List<List<Integer>> a = adj(n, e); int[] ans = new int[n]; for (int s = 1; s <= n; s++) { int m = 0; for (int x : bfs(a, s)) m = Math.max(m, x); ans[s - 1] = m; } return ans; }

    static int[] diameterEnds(int n, int[][] e) {
        List<List<Integer>> a = adj(n, e); int[] d0 = bfs(a, 1); int x = 1; for (int v = 1; v <= n; v++) if (d0[v] > d0[x]) x = v;
        int[] dx = bfs(a, x); int y = x; for (int v = 1; v <= n; v++) if (dx[v] > dx[y]) y = v;
        int[] dy = bfs(a, y); int[] ans = new int[n]; for (int v = 1; v <= n; v++) ans[v - 1] = Math.max(dx[v], dy[v]); return ans;
    }

    static int[] reroot(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        int[] parent = new int[n + 1], order = new int[n]; int h = 0, t = 0; order[t++] = 1;
        while (h < t) { int u = order[h++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[t++] = v; } }
        int[] down1 = new int[n + 1], down2 = new int[n + 1], via = new int[n + 1], up = new int[n + 1];
        for (int k = n - 1; k >= 0; k--) {
            int v = order[k];
            for (int c : a.get(v)) {
                if (c == parent[v]) continue;
                int len = down1[c] + 1;
                if (len > down1[v]) { down2[v] = down1[v]; down1[v] = len; via[v] = c; } else if (len > down2[v]) down2[v] = len;
            }
        }
        for (int k = 1; k < n; k++) {
            int c = order[k], p = parent[c];
            up[c] = 1 + Math.max(up[p], via[p] == c ? down2[p] : down1[p]);
        }
        int[] ans = new int[n]; for (int v = 1; v <= n; v++) ans[v - 1] = Math.max(down1[v], up[v]); return ans;
    }

    public static void main(String[] args) {
        int[][] s = {{1, 2}, {1, 3}, {3, 4}, {3, 5}};
        check("CSES sample", "[2, 3, 2, 3, 3]", Arrays.toString(reroot(5, s)));
        check("CSES sample (diameter)", "[2, 3, 2, 3, 3]", Arrays.toString(diameterEnds(5, s)));
        Random r = new Random(542);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); int[][] e = new int[n - 1][]; for (int v = 2; v <= n; v++) e[v - 2] = new int[]{v, 1 + r.nextInt(v - 1)};
            String want = Arrays.toString(brute(n, e));
            same("diameter", want, Arrays.toString(diameterEnds(n, e))); same("reroot", want, Arrays.toString(reroot(n, e)));
        }
        int N = 200000; int[][] path = new int[N - 1][]; for (int v = 2; v <= N; v++) path[v - 2] = new int[]{v - 1, v};
        check("path of 2·10^5: node 1 sees N−1", N - 1, reroot(N, path)[0]);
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
