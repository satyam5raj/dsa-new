/*
 * ============================================================================
 *  HARD 02 : MINIMUM EDGE WEIGHT EQUILIBRIUM QUERIES IN A TREE   LeetCode #2846
 *  https://leetcode.com/problems/minimum-edge-weight-equilibrium-queries-in-a-tree/
 *  Stage 5 · Pattern 48 · Lowest Common Ancestor
 *  Run:  java H02_EdgeWeightEquilibrium.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected tree, n ≤ 10^4 nodes, edge weights 1..26. For each query (a, b): the
 *    minimum number of edge weights on the a–b path to change so all path edges have the
 *    same weight (queries independent). Up to 2·10^4 queries.
 *      n=7, edges [[0,1,1],[1,2,1],[2,3,1],[3,4,2],[4,5,2],[5,6,2]],
 *      queries [[0,3],[3,6],[2,6],[0,6]] -> [0,0,1,3]
 *
 *  HOW TO THINK ABOUT IT
 *    For one path: keep the most frequent weight, change the rest:
 *        answer = pathLength - max_w count_w
 *    Counting per query by walking the path is O(n) each.
 *
 *    Root the tree at 0. cnt[v][w] = number of edges of weight w on root -> v.
 *    For the path a–b with l = LCA(a, b):
 *        count_w(a, b) = cnt[a][w] + cnt[b][w] - 2 · cnt[l][w]
 *        pathLength    = depth[a] + depth[b] - 2 · depth[l]
 *    LCA by binary lifting -> O(log n + 26) per query.
 *
 *        0 -1- 1 -1- 2 -1- 3 -2- 4 -2- 5 -2- 6        query (0,6): counts w1 = 3, w2 = 3
 *                                                     length 6, max 3 -> 3 changes
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Per query: BFS/DFS from a to find the path to b, tally weights -> O(n · q).
 *    2. Prefix counts from the root + LCA (binary lifting) -> O((n + q) · (26 + log n)).
 *
 *  APPROACH 1 · WALK EVERY QUERY PATH                    Time O(q · n)
 *  APPROACH 2 · ROOT PREFIX COUNTS + LCA (best)          Time O(n · 26 + n log n + q · (26 + log n))
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Any path's tally is a combination of three root-path tallies (like prefix sums on an
 *    array, with the LCA playing the role of the left boundary).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Walk: "For each query, find the path by DFS with parent tracking and count the weights."
 *    LCA:  "Root the tree. Each node stores how many edges of every weight lie between it and the
 *           root. The a–b path's counts are cnt[a] + cnt[b] − 2·cnt[lca]. Its length uses depths
 *           the same way. Answer = length − max count. LCA comes from binary lifting."
 *
 *  EDGE CASES   a == b -> 0; a path of one edge -> 0.
 * ============================================================================
 */

import java.util.*;

public class H02_EdgeWeightEquilibrium {

    static List<List<int[]>> graph(int n, int[][] edges) {
        List<List<int[]>> g = new ArrayList<>();
        for (int i = 0; i < n; i++) g.add(new ArrayList<>());
        for (int[] e : edges) { g.get(e[0]).add(new int[]{e[1], e[2]}); g.get(e[1]).add(new int[]{e[0], e[2]}); }
        return g;
    }

    static int[] brute(int n, int[][] edges, int[][] queries) {
        List<List<int[]>> g = graph(n, edges);
        int[] res = new int[queries.length];
        for (int qi = 0; qi < queries.length; qi++) {
            int a = queries[qi][0], b = queries[qi][1];
            int[] par = new int[n], pw = new int[n];
            Arrays.fill(par, -2); par[a] = -1;
            Deque<Integer> st = new ArrayDeque<>(List.of(a));
            while (!st.isEmpty()) { int u = st.pop(); for (int[] e : g.get(u)) if (par[e[0]] == -2) { par[e[0]] = u; pw[e[0]] = e[1]; st.push(e[0]); } }
            int[] cnt = new int[27]; int len = 0, best = 0;
            for (int v = b; v != a; v = par[v]) { len++; best = Math.max(best, ++cnt[pw[v]]); }
            res[qi] = len - best;
        }
        return res;
    }

    static int[] minOperationsQueries(int n, int[][] edges, int[][] queries) {
        List<List<int[]>> g = graph(n, edges);
        int LOG = 1;
        while ((1 << LOG) < n) LOG++;
        int[][] up = new int[LOG + 1][n];
        int[][] cnt = new int[n][27];
        int[] depth = new int[n];
        boolean[] seen = new boolean[n];
        Deque<Integer> q = new ArrayDeque<>(List.of(0));          // BFS from the root: parents first
        seen[0] = true; up[0][0] = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int[] e : g.get(u)) {
                int v = e[0];
                if (seen[v]) continue;
                seen[v] = true;
                up[0][v] = u; depth[v] = depth[u] + 1;
                cnt[v] = cnt[u].clone(); cnt[v][e[1]]++;
                q.add(v);
            }
        }
        for (int j = 1; j <= LOG; j++) for (int v = 0; v < n; v++) up[j][v] = up[j - 1][up[j - 1][v]];
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int a = queries[i][0], b = queries[i][1];
            int l = lca(a, b, up, depth, LOG);
            int len = depth[a] + depth[b] - 2 * depth[l], best = 0;
            for (int w = 1; w <= 26; w++) best = Math.max(best, cnt[a][w] + cnt[b][w] - 2 * cnt[l][w]);
            res[i] = len - best;
        }
        return res;
    }
    static int lca(int a, int b, int[][] up, int[] depth, int LOG) {
        if (depth[a] < depth[b]) { int t = a; a = b; b = t; }
        int diff = depth[a] - depth[b];
        for (int j = 0; j <= LOG; j++) if ((diff >> j & 1) == 1) a = up[j][a];   // lift to the same depth
        if (a == b) return a;
        for (int j = LOG; j >= 0; j--) if (up[j][a] != up[j][b]) { a = up[j][a]; b = up[j][b]; }
        return up[0][a];
    }

    public static void main(String[] args) {
        int[][] e1 = {{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {3, 4, 2}, {4, 5, 2}, {5, 6, 2}};
        check("example 1", new int[]{0, 0, 1, 3}, minOperationsQueries(7, e1, new int[][]{{0, 3}, {3, 6}, {2, 6}, {0, 6}}));
        int[][] e2 = {{1, 2, 6}, {1, 3, 4}, {2, 4, 6}, {2, 5, 3}, {3, 6, 6}, {3, 0, 8}, {7, 0, 2}};
        check("example 2", new int[]{1, 2, 2, 3}, minOperationsQueries(8, e2, new int[][]{{4, 6}, {0, 4}, {6, 5}, {7, 4}}));
        Random r = new Random(105);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(40);
            int[][] edges = new int[n - 1][];
            for (int i = 1; i < n; i++) edges[i - 1] = new int[]{i, r.nextInt(i), 1 + r.nextInt(4)};
            int[][] qs = new int[10][];
            for (int i = 0; i < qs.length; i++) qs[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            same("random", brute(n, edges, qs), minOperationsQueries(n, edges, qs));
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
