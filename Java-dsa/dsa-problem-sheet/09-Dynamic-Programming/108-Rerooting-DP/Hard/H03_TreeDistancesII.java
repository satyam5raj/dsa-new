/*
 * ============================================================================
 *  HARD 03 : TREE DISTANCES II                                CSES 1133
 *  https://cses.fi/problemset/task/1133
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java H03_TreeDistancesII.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Tree with n nodes (<= 2·10^5). For every node, the sum of distances to all other nodes.
 *      n 5, edges (1,2),(1,3),(3,4),(3,5) -> 6 9 5 8 8
 *
 *  HOW TO THINK ABOUT IT
 *    Same as LC 834 at a larger scale: sums reach ~n^2/2 = 2·10^10 -> use long; depth reaches 2·10^5 ->
 *    iterative BFS order for both passes.
 *        down: size[v], sub[v] = Σ (sub[c] + size[c]);   up: ans[c] = ans[p] + n − 2·size[c]
 *
 *  APPROACH 1 · BFS FROM EVERY NODE                      Time O(n^2)
 *  APPROACH 2 · SIZES + REROOT, ITERATIVE, LONG (best)   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Exactly the sum-of-distances reroot: compute for one root with subtree sizes, then shift the root
 *     across each edge with ans[c] = ans[p] + n − 2·size[c]. Longs for the sums, no recursion."
 *
 *  EDGE CASES   n = 1 -> 0; path of 2·10^5 (overflow + depth).
 * ============================================================================
 */

import java.util.*;

public class H03_TreeDistancesII {

    static long[] brute(int n, int[][] e) {
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); }
        long[] ans = new long[n];
        for (int s = 1; s <= n; s++) { int[] d = new int[n + 1]; Arrays.fill(d, -1); d[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); ans[s - 1] += d[u]; for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } }
        return ans;
    }

    static long[] distances(int n, int[][] edges) {
        int[] head = new int[n + 1], next = new int[2 * (n - 1)], to = new int[2 * (n - 1)]; Arrays.fill(head, -1); int ec = 0;
        for (int[] e : edges) { to[ec] = e[1]; next[ec] = head[e[0]]; head[e[0]] = ec++; to[ec] = e[0]; next[ec] = head[e[1]]; head[e[1]] = ec++; }
        int[] parent = new int[n + 1], order = new int[n]; int h = 0, t = 0; order[t++] = 1;
        while (h < t) { int u = order[h++]; for (int x = head[u]; x >= 0; x = next[x]) { int v = to[x]; if (v != parent[u]) { parent[v] = u; order[t++] = v; } } }
        long[] size = new long[n + 1], ans = new long[n + 1];
        for (int k = n - 1; k >= 0; k--) { int v = order[k]; size[v]++; if (parent[v] > 0) { size[parent[v]] += size[v]; ans[parent[v]] += ans[v] + size[v]; } }
        for (int k = 1; k < n; k++) { int c = order[k]; ans[c] = ans[parent[c]] + n - 2 * size[c]; }
        return Arrays.copyOfRange(ans, 1, n + 1);
    }

    public static void main(String[] args) {
        check("CSES sample", "[6, 9, 5, 8, 8]", Arrays.toString(distances(5, new int[][]{{1, 2}, {1, 3}, {3, 4}, {3, 5}})));
        Random r = new Random(547);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(15); int[][] e = new int[n - 1][]; for (int v = 2; v <= n; v++) e[v - 2] = new int[]{1 + r.nextInt(v - 1), v}; same("random", Arrays.toString(brute(n, e)), Arrays.toString(distances(n, e))); }
        int N = 200000; int[][] path = new int[N - 1][]; for (int v = 2; v <= N; v++) path[v - 2] = new int[]{v - 1, v};
        check("path of 2·10^5: end sums to N(N−1)/2", (long) N * (N - 1) / 2, distances(N, path)[0]);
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
