/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM EDGE REVERSALS SO EVERY NODE IS REACHABLE   LeetCode #2858
 *  https://leetcode.com/problems/minimum-edge-reversals-so-every-node-is-reachable/
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java M02_MinEdgeReversals.java
 * ============================================================================
 *
 *  PROBLEM
 *    n nodes (<= 10^5); directed edges that form a tree when directions are ignored. For EVERY node i:
 *    the minimum number of edge reversals so that all nodes are reachable from i.
 *      n 4, [[2,0],[2,1],[1,3]] -> [1,1,0,2]        n 3, [[1,2],[2,0]] -> [2,0,1]
 *
 *  HOW TO THINK ABOUT IT
 *    From root r, every edge must point AWAY from r. cost(r) = number of edges pointing toward r.
 *    Compute cost(0) with one traversal (store each undirected edge with weight 0 if it points the way we
 *    walk, 1 if against). Moving the root from p to neighbour c flips only the p–c edge's requirement:
 *        cost(c) = cost(p) + (edge is p→c ? +1 : −1)
 *
 *  APPROACH 1 · TRAVERSE FROM EVERY ROOT                 Time O(n^2)
 *  APPROACH 2 · ONE COUNT + REROOT ±1 (best)             Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "For a given root, I need every edge oriented away from it; the cost counts edges oriented toward it.
 *     Moving the root across one edge changes only that edge's verdict, so each neighbour's cost is the
 *     parent's cost plus or minus one."
 *
 *  EDGE CASES   n = 2; star graphs.
 * ============================================================================
 */

import java.util.*;

public class M02_MinEdgeReversals {

    static List<List<int[]>> adj(int n, int[][] edges) {             // {neighbour, cost to walk this way}
        List<List<int[]>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(new int[]{e[1], 0}); a.get(e[1]).add(new int[]{e[0], 1}); }
        return a;
    }

    static int[] brute(int n, int[][] edges) {
        List<List<int[]>> a = adj(n, edges); int[] ans = new int[n];
        for (int s = 0; s < n; s++) { boolean[] seen = new boolean[n]; seen[s] = true; Deque<Integer> st = new ArrayDeque<>(List.of(s)); while (!st.isEmpty()) { int u = st.pop(); for (int[] x : a.get(u)) if (!seen[x[0]]) { seen[x[0]] = true; ans[s] += x[1]; st.push(x[0]); } } }
        return ans;
    }

    static int[] minEdgeReversals(int n, int[][] edges) {
        List<List<int[]>> a = adj(n, edges);
        int[] parent = new int[n], order = new int[n], costToChild = new int[n]; Arrays.fill(parent, -1);
        boolean[] seen = new boolean[n]; seen[0] = true; int h = 0, t = 0; order[t++] = 0; int base = 0;
        while (h < t) { int u = order[h++]; for (int[] x : a.get(u)) if (!seen[x[0]]) { seen[x[0]] = true; parent[x[0]] = u; costToChild[x[0]] = x[1]; base += x[1]; order[t++] = x[0]; } }
        int[] ans = new int[n]; ans[0] = base;
        for (int k = 1; k < n; k++) {
            int c = order[k], p = parent[c];
            ans[c] = ans[p] + (costToChild[c] == 0 ? 1 : -1);          // p→c was free from p; from c it must be reversed
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", "[1, 1, 0, 2]", Arrays.toString(minEdgeReversals(4, new int[][]{{2, 0}, {2, 1}, {1, 3}})));
        check("example 2", "[2, 0, 1]", Arrays.toString(minEdgeReversals(3, new int[][]{{1, 2}, {2, 0}})));
        Random r = new Random(544);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(14); int[][] e = new int[n - 1][];
            for (int v = 1; v < n; v++) { int u = r.nextInt(v); e[v - 1] = r.nextBoolean() ? new int[]{u, v} : new int[]{v, u}; }
            same("random", Arrays.toString(brute(n, e)), Arrays.toString(minEdgeReversals(n, e)));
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
