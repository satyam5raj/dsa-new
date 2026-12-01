/*
 * ============================================================================
 *  EASY 02 : TREE DIAMETER                                    CSES 1131
 *  https://cses.fi/problemset/task/1131
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java E02_TreeDiameter.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    A tree with n nodes (<= 2·10^5) given as n−1 edges (nodes 1..n). Return the diameter: the maximum
 *    number of edges on a path between two nodes.
 *      n 5, edges (1,2),(1,3),(3,4),(3,5) -> 3   (2-1-3-4)
 *
 *  HOW TO THINK ABOUT IT
 *    Two classic methods:
 *      Two BFS: the farthest node from ANY node is an endpoint of a diameter; BFS again from it.
 *      Tree DP: root at 1; down[v] = longest downward path; diameter = max over v of the two largest
 *               (down[child] + 1) values — the bend at v.
 *    Recursion depth can hit 2·10^5 on a path graph -> compute a DFS order iteratively and process it
 *    in reverse (children before parents).
 *
 *  APPROACH 1 · BFS FROM EVERY NODE                      Time O(n^2)
 *  APPROACH 2 · TWO BFS                                  Time O(n)
 *  APPROACH 3 · TREE DP (top two child depths), ITERATIVE   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "At the highest node of the diameter, the path goes down into its two deepest child subtrees. A
 *     post-order pass keeps each node's deepest and second-deepest branch; the best sum is the answer.
 *     I process nodes in reverse BFS order so there's no recursion."
 *
 *  EDGE CASES   n = 1 -> 0; a path graph (deep) -> iterative.
 * ============================================================================
 */

import java.util.*;

public class E02_TreeDiameter {

    static List<List<Integer>> adj(int n, int[][] edges) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }
    static int[] bfs(List<List<Integer>> a, int s) { int[] d = new int[a.size()]; Arrays.fill(d, -1); d[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } return d; }

    static int allBfs(int n, int[][] edges) { List<List<Integer>> a = adj(n, edges); int best = 0; for (int s = 1; s <= n; s++) for (int x : bfs(a, s)) best = Math.max(best, x); return best; }

    static int twoBfs(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges); int[] d = bfs(a, 1); int far = 1;
        for (int v = 1; v <= n; v++) if (d[v] > d[far]) far = v;
        int[] d2 = bfs(a, far); int best = 0; for (int v = 1; v <= n; v++) best = Math.max(best, d2[v]); return best;
    }

    static int diameter(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        int[] parent = new int[n + 1], order = new int[n]; int head = 0, tail = 0;
        order[tail++] = 1; parent[1] = 0;
        while (head < tail) { int u = order[head++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[tail++] = v; } }
        int[] down = new int[n + 1]; int best = 0;
        for (int k = n - 1; k >= 0; k--) {                         // children before parents
            int u = order[k], top1 = 0, top2 = 0;
            for (int v : a.get(u)) if (v != parent[u]) { int len = down[v] + 1; if (len > top1) { top2 = top1; top1 = len; } else if (len > top2) top2 = len; }
            down[u] = top1; best = Math.max(best, top1 + top2);
        }
        return best;
    }

    public static void main(String[] args) {
        int[][] sample = {{1, 2}, {1, 3}, {3, 4}, {3, 5}};
        check("CSES sample", 3, diameter(5, sample));
        check("single node", 0, diameter(1, new int[0][]));
        Random r = new Random(509);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15); int[][] e = new int[n - 1][]; for (int v = 2; v <= n; v++) e[v - 2] = new int[]{v, 1 + r.nextInt(v - 1)};
            int want = allBfs(n, e);
            same("two bfs", want, twoBfs(n, e)); same("dp", want, diameter(n, e));
        }
        int N = 200000; int[][] path = new int[N - 1][]; for (int v = 2; v <= N; v++) path[v - 2] = new int[]{v - 1, v};
        check("path of 2·10^5 (no stack overflow)", N - 1, diameter(N, path));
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
