/*
 * ============================================================================
 *  MEDIUM 02 : CHECKING EXISTENCE OF EDGE LENGTH LIMITED PATHS   LeetCode #1697
 *  https://leetcode.com/problems/checking-existence-of-edge-length-limited-paths/
 *  Stage 7 · Pattern 77 · Kruskal and Prim
 *  Run:  java M02_EdgeLengthLimitedPaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected graph (n, edges up to 10^5, multi-edges allowed). Queries [p, q, limit]: is there a
 *    path p -> q using only edges with length STRICTLY less than limit?
 *      n 3, edges [[0,1,2],[1,2,4],[2,0,8],[1,0,16]], queries [[0,1,2],[0,2,5]] -> [false,true]
 *
 *  HOW TO THINK ABOUT IT
 *    Per query BFS over allowed edges -> O(Q · (V + E)) = 10^10. Too slow.
 *    OFFLINE (Kruskal sweep): sort edges by length and queries by limit. For each query in increasing
 *    limit, union every edge with length < limit that hasn't been added yet; answer
 *    find(p) == find(q). Edges are added once overall.
 *
 *  APPROACH 1 · BFS PER QUERY                            Time O(Q · (V + E))
 *  APPROACH 2 · OFFLINE SORT + DSU SWEEP (best)          Time O(E log E + Q log Q + (E + Q) α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:  "For every query, search using only edges under the limit."
 *    Sweep:"Answer queries in increasing limit; as the limit grows I keep unioning newly allowed edges,
 *           so the DSU always reflects exactly the edges below the current limit."
 *
 *  EDGE CASES   strict inequality (edge == limit not allowed); p == q (true).
 * ============================================================================
 */

import java.util.*;

public class M02_EdgeLengthLimitedPaths {

    static boolean[] viaBFS(int n, int[][] edges, int[][] queries) {
        boolean[] res = new boolean[queries.length];
        for (int qi = 0; qi < queries.length; qi++) {
            int[] q = queries[qi];
            List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
            for (int[] e : edges) if (e[2] < q[2]) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
            boolean[] seen = new boolean[n]; seen[q[0]] = true; Deque<Integer> st = new ArrayDeque<>(List.of(q[0]));
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
            res[qi] = seen[q[1]];
        }
        return res;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean[] distanceLimitedPathsExist(int n, int[][] edgeList, int[][] queries) {
        int[][] e = edgeList.clone(); Arrays.sort(e, (a, b) -> a[2] - b[2]);
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> queries[i][2]));
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        boolean[] res = new boolean[queries.length];
        int k = 0;
        for (int qi : order) {
            while (k < e.length && e[k][2] < queries[qi][2]) { parent[find(e[k][0])] = find(e[k][1]); k++; }
            res[qi] = find(queries[qi][0]) == find(queries[qi][1]);
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new boolean[]{false, true}, distanceLimitedPathsExist(3, new int[][]{{0, 1, 2}, {1, 2, 4}, {2, 0, 8}, {1, 0, 16}}, new int[][]{{0, 1, 2}, {0, 2, 5}}));
        check("example 2", new boolean[]{true, false}, distanceLimitedPathsExist(5, new int[][]{{0, 1, 10}, {1, 2, 5}, {2, 3, 9}, {3, 4, 13}}, new int[][]{{0, 4, 14}, {1, 4, 13}}));
        Random r = new Random(332);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8), m = r.nextInt(3 * n);
            int[][] e = new int[m][]; for (int i = 0; i < m; i++) e[i] = new int[]{r.nextInt(n), r.nextInt(n), 1 + r.nextInt(20)};
            int[][] q = new int[6][]; for (int i = 0; i < 6; i++) q[i] = new int[]{r.nextInt(n), r.nextInt(n), 1 + r.nextInt(22)};
            same("random", viaBFS(n, e, q), distanceLimitedPathsExist(n, e, q));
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
