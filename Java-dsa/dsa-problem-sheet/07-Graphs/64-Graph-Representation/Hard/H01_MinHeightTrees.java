/*
 * ============================================================================
 *  HARD 01 : MINIMUM HEIGHT TREES                             LeetCode #310
 *  https://leetcode.com/problems/minimum-height-trees/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java H01_MinHeightTrees.java
 * ============================================================================
 *
 *  PROBLEM
 *    A tree with n nodes (n - 1 edges). Rooting it at node r gives height h(r). Return all
 *    roots with minimum height. n up to 2·10^4.
 *      n 4, [[1,0],[1,2],[1,3]] -> [1]        n 6, [[3,0],[3,1],[3,2],[3,4],[5,4]] -> [3,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: BFS from every node to get its height -> O(n^2).
 *    The best roots are the CENTRE(S) of the longest path (diameter): there are 1 or 2.
 *    Find them by PEELING LEAVES like an onion: repeatedly remove all current leaves
 *    (degree 1), decreasing their neighbours' degrees; the last 1–2 nodes standing are the
 *    centres. Uses only degree counts + adjacency list.
 *
 *        0   2           leaves 0, 2, 3 removed -> node 1 left -> [1]
 *         \ /
 *          1
 *          |
 *          3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. BFS from every node -> O(n^2).
 *    2. Leaf peeling (topological-sort style on degrees) -> O(n).
 *    (Alternative: two BFS to find the diameter path, take its middle.)
 *
 *  APPROACH 1 · BFS FROM EVERY NODE                      Time O(n^2)
 *  APPROACH 2 · PEEL LEAVES LAYER BY LAYER (best)        Time O(n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Removing all leaves shortens every longest path by 2 without changing its middle, so the
 *    centre is what remains — found in one pass over the nodes.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:  "Compute the height from each node by BFS and keep the minimum ones."
 *    Peel: "Put all leaves in a queue. While more than two nodes remain, remove the whole current
 *           layer of leaves, decrementing neighbour degrees and queuing new leaves. The remaining
 *           one or two nodes are the answer."
 *
 *  EDGE CASES   n = 1 -> [0]; n = 2 -> [0, 1]; a path (two centres when n is even).
 * ============================================================================
 */

import java.util.*;

public class H01_MinHeightTrees {

    static List<List<Integer>> adj(int n, int[][] edges) {
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        return a;
    }

    static List<Integer> brute(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        int[] h = new int[n]; int best = Integer.MAX_VALUE;
        for (int s = 0; s < n; s++) {
            int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0;
            Deque<Integer> q = new ArrayDeque<>(List.of(s));
            while (!q.isEmpty()) { int u = q.poll(); h[s] = Math.max(h[s], d[u]); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } }
            best = Math.min(best, h[s]);
        }
        List<Integer> res = new ArrayList<>();
        for (int s = 0; s < n; s++) if (h[s] == best) res.add(s);
        return res;
    }

    static List<Integer> findMinHeightTrees(int n, int[][] edges) {
        if (n == 1) return List.of(0);
        List<List<Integer>> a = adj(n, edges);
        int[] deg = new int[n];
        Deque<Integer> leaves = new ArrayDeque<>();
        for (int v = 0; v < n; v++) { deg[v] = a.get(v).size(); if (deg[v] == 1) leaves.add(v); }
        int remaining = n;
        while (remaining > 2) {
            int layer = leaves.size();
            remaining -= layer;
            for (int k = 0; k < layer; k++) {
                int leaf = leaves.poll();
                for (int nb : a.get(leaf)) if (--deg[nb] == 1) leaves.add(nb);
            }
        }
        List<Integer> res = new ArrayList<>(leaves);
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1), findMinHeightTrees(4, new int[][]{{1, 0}, {1, 2}, {1, 3}}));
        check("example 2", List.of(3, 4), findMinHeightTrees(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}));
        check("n=1", List.of(0), findMinHeightTrees(1, new int[][]{}));
        Random r = new Random(241);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(25);
            int[][] edges = new int[n - 1][];
            for (int v = 1; v < n; v++) edges[v - 1] = new int[]{v, r.nextInt(v)};
            same("random", brute(n, edges), findMinHeightTrees(n, edges));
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
