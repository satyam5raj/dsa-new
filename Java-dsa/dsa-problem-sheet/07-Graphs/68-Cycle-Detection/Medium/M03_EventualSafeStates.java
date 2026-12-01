/*
 * ============================================================================
 *  MEDIUM 03 : FIND EVENTUAL SAFE STATES                      LeetCode #802
 *  https://leetcode.com/problems/find-eventual-safe-states/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java M03_EventualSafeStates.java
 * ============================================================================
 *
 *  PROBLEM
 *    Directed graph (adjacency list). A node is SAFE if every path from it ends at a terminal
 *    node (no outgoing edges) — i.e. it can't reach a cycle. Return safe nodes, sorted.
 *      [[1,2],[2,3],[5],[0],[5],[],[]] -> [2,4,5,6]
 *
 *  HOW TO THINK ABOUT IT
 *    Unsafe = on a cycle or able to reach one.
 *    3-colour DFS: a node is safe iff its DFS finishes (turns black) without meeting grey.
 *    Grey nodes left after a failed DFS are unsafe forever (they lead to the cycle) — keep them
 *    grey so later DFS calls fail fast.
 *    Reverse Kahn: reverse every edge; terminal nodes have out-degree 0 -> start there and peel
 *    nodes whose out-degree drops to 0. Peeled nodes are exactly the safe ones.
 *
 *  APPROACH 1 · DFS FROM EACH NODE, NO MEMO              Time O(V · (V + E))
 *  APPROACH 2 · 3-COLOUR DFS WITH MEMO (pattern)         Time O(V + E)
 *  APPROACH 3 · KAHN ON THE REVERSED GRAPH               Time O(V + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each node explore everything reachable and see if a cycle is hit."
 *    Color: "Grey while exploring, black when proven safe. Hitting grey means a cycle; that node and
 *            everything on the current path stay unsafe."
 *    Kahn:  "Count out-degrees; nodes with out-degree 0 are safe; removing them may make their
 *            predecessors safe (via reversed edges)."
 *
 *  EDGE CASES   self-loops are unsafe; nodes with no edges are safe.
 * ============================================================================
 */

import java.util.*;

public class M03_EventualSafeStates {

    static List<Integer> brute(int[][] g) {
        List<Integer> res = new ArrayList<>();
        for (int s = 0; s < g.length; s++) if (!reachesCycle(g, s)) res.add(s);
        return res;
    }
    static boolean reachesCycle(int[][] g, int s) { return dfs(g, s, new int[g.length]); }
    private static boolean dfs(int[][] g, int u, int[] color) {
        color[u] = 1;
        for (int v : g[u]) { if (color[v] == 1) return true; if (color[v] == 0 && dfs(g, v, color)) return true; }
        color[u] = 2;
        return false;
    }

    static List<Integer> eventualSafeNodes(int[][] graph) {
        int n = graph.length;
        int[] color = new int[n];
        List<Integer> res = new ArrayList<>();
        for (int u = 0; u < n; u++) if (safe(graph, u, color)) res.add(u);
        return res;
    }
    private static boolean safe(int[][] g, int u, int[] color) {
        if (color[u] != 0) return color[u] == 2;
        color[u] = 1;                                                 // grey: stays grey if unsafe
        for (int v : g[u]) if (!safe(g, v, color)) return false;
        color[u] = 2;
        return true;
    }

    static List<Integer> viaKahn(int[][] g) {
        int n = g.length;
        List<List<Integer>> rev = new ArrayList<>(); for (int i = 0; i < n; i++) rev.add(new ArrayList<>());
        int[] out = new int[n];
        for (int u = 0; u < n; u++) { out[u] = g[u].length; for (int v : g[u]) rev.get(v).add(u); }
        Deque<Integer> q = new ArrayDeque<>();
        for (int u = 0; u < n; u++) if (out[u] == 0) q.add(u);
        boolean[] isSafe = new boolean[n];
        while (!q.isEmpty()) { int v = q.poll(); isSafe[v] = true; for (int u : rev.get(v)) if (--out[u] == 0) q.add(u); }
        List<Integer> res = new ArrayList<>();
        for (int u = 0; u < n; u++) if (isSafe[u]) res.add(u);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(2, 4, 5, 6), eventualSafeNodes(new int[][]{{1, 2}, {2, 3}, {5}, {0}, {5}, {}, {}}));
        check("example 2", List.of(4), eventualSafeNodes(new int[][]{{1, 2, 3, 4}, {1, 2}, {3, 4}, {0, 4}, {}}));
        Random r = new Random(273);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9);
            int[][] g = new int[n][];
            for (int u = 0; u < n; u++) g[u] = r.ints(r.nextInt(3), 0, n).distinct().toArray();
            List<Integer> want = brute(g);
            same("colors", want, eventualSafeNodes(g));
            same("kahn", want, viaKahn(g));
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
