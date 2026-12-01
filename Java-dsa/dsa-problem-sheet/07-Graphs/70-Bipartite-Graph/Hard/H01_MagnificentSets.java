/*
 * ============================================================================
 *  HARD 01 : DIVIDE NODES INTO THE MAXIMUM NUMBER OF GROUPS   LeetCode #2493
 *  https://leetcode.com/problems/divide-nodes-into-the-maximum-number-of-groups/
 *  Stage 7 · Pattern 70 · Bipartite Graph
 *  Run:  java H01_MagnificentSets.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 500 nodes, undirected edges. Put nodes into groups numbered 1..m so every edge connects
 *    groups whose numbers differ by EXACTLY 1. Maximise m, or -1 if impossible.
 *      n 6, [[1,2],[1,4],[1,5],[2,6],[2,3],[4,6]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Group numbers along an edge alternate parity -> the graph must be bipartite (odd cycle ->
 *    -1). Within one connected component, choosing a start node s and assigning group =
 *    1 + BFS distance from s is valid (edges join adjacent layers in a bipartite graph), giving
 *    eccentricity(s) + 1 groups. The best for a component is max over s. Components are
 *    independent and their groups can be stacked: answer = Σ over components.
 *    n ≤ 500 -> BFS from every node is O(n · (n + E)).
 *
 *  APPROACH 1 · TRY ALL LABELINGS (tiny n)               exponential
 *  APPROACH 2 · BIPARTITE CHECK + BFS FROM EVERY NODE (best)   Time O(n · (n + E))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try group numbers for every node and check every edge."
 *    BFS:   "Odd cycles make it impossible, so first check bipartiteness. In a component, BFS layers from
 *            any node form a valid grouping; the most groups come from the node with the largest BFS
 *            depth. Add the best depth + 1 of every component."
 *
 *  EDGE CASES   isolated nodes (1 group each); a single odd cycle anywhere -> -1.
 * ============================================================================
 */

import java.util.*;

public class H01_MagnificentSets {

    static int brute(int n, int[][] edges) { return assign(n, edges, 1, new int[n + 1]); }   // try every labelling
    private static int assign(int n, int[][] edges, int i, int[] g) {    // group numbers in 1..n
        if (i > n) {
            for (int[] e : edges) if (Math.abs(g[e[0]] - g[e[1]]) != 1) return -1;
            Set<Integer> used = new HashSet<>(); int max = 0;
            for (int v = 1; v <= n; v++) { used.add(g[v]); max = Math.max(max, g[v]); }
            return used.size() == max ? max : -1;                     // groups must be 1..m, all non-empty
        }
        int best = -1;
        for (int k = 1; k <= n; k++) { g[i] = k; best = Math.max(best, assign(n, edges, i + 1, g)); }
        return best;
    }

    static int magnificentSets(int n, int[][] edges) {
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        int[] comp = new int[n + 1], color = new int[n + 1];
        Arrays.fill(color, -1);
        int comps = 0;
        for (int s = 1; s <= n; s++) {                                // bipartite check + component ids
            if (color[s] != -1) continue;
            comps++; color[s] = 0; comp[s] = comps;
            Deque<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : a.get(u)) {
                    if (color[v] == -1) { color[v] = 1 - color[u]; comp[v] = comps; q.add(v); }
                    else if (color[v] == color[u]) return -1;
                }
            }
        }
        int[] best = new int[comps + 1];
        for (int s = 1; s <= n; s++) {                                // BFS depth from every node
            int[] dist = new int[n + 1]; Arrays.fill(dist, -1); dist[s] = 0;
            Deque<Integer> q = new ArrayDeque<>(List.of(s)); int depth = 0;
            while (!q.isEmpty()) { int u = q.poll(); depth = Math.max(depth, dist[u]); for (int v : a.get(u)) if (dist[v] < 0) { dist[v] = dist[u] + 1; q.add(v); } }
            best[comp[s]] = Math.max(best[comp[s]], depth + 1);
        }
        int total = 0;
        for (int c = 1; c <= comps; c++) total += best[c];
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 4, magnificentSets(6, new int[][]{{1, 2}, {1, 4}, {1, 5}, {2, 6}, {2, 3}, {4, 6}}));
        check("example 2", -1, magnificentSets(3, new int[][]{{1, 2}, {2, 3}, {3, 1}}));
        Random r = new Random(290);
        for (int t = 0; t < 150; t++) {
            int n = 1 + r.nextInt(5);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = r.nextInt(n + 2); k > 0; k--) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", brute(n, e), magnificentSets(n, e));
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
