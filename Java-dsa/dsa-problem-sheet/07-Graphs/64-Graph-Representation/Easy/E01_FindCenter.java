/*
 * ============================================================================
 *  EASY 01 : FIND CENTER OF STAR GRAPH                        LeetCode #1791
 *  https://leetcode.com/problems/find-center-of-star-graph/
 *  Stage 7 · Pattern 64 · Graph Representation
 *  Run:  java E01_FindCenter.java
 * ============================================================================
 *
 *  PROBLEM
 *    An undirected star graph (one centre connected to every other node) is given as n - 1
 *    edges. Return the centre.
 *      [[1,2],[2,3],[4,2]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    The centre has degree n - 1, every other node degree 1 -> count degrees.
 *    Even simpler: the centre is in EVERY edge, so it's the node shared by the first two edges.
 *
 *  APPROACH 1 · DEGREE COUNT                             Time O(n)  Space O(n)
 *  APPROACH 2 · SHARED NODE OF TWO EDGES (best)          Time O(1)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Degree: "Count degrees; the node with degree n − 1 is the centre."
 *    Shared: "Every edge touches the centre, so the endpoint common to edges 0 and 1 is it."
 *
 *  EDGE CASES   n = 3 (two edges).
 * ============================================================================
 */

import java.util.*;

public class E01_FindCenter {

    static int viaDegree(int[][] edges) {
        int n = edges.length + 1;
        int[] deg = new int[n + 1];
        for (int[] e : edges) { deg[e[0]]++; deg[e[1]]++; }
        for (int v = 1; v <= n; v++) if (deg[v] == n - 1) return v;
        return -1;
    }

    static int findCenter(int[][] edges) {
        int a = edges[0][0], b = edges[0][1];
        return a == edges[1][0] || a == edges[1][1] ? a : b;
    }

    public static void main(String[] args) {
        check("example 1", 2, findCenter(new int[][]{{1, 2}, {2, 3}, {4, 2}}));
        check("example 2", 1, findCenter(new int[][]{{1, 2}, {5, 1}, {1, 3}, {1, 4}}));
        Random r = new Random(234);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(20), c = 1 + r.nextInt(n);
            List<int[]> e = new ArrayList<>();
            for (int v = 1; v <= n; v++) if (v != c) e.add(r.nextBoolean() ? new int[]{c, v} : new int[]{v, c});
            Collections.shuffle(e, r);
            int[][] edges = e.toArray(new int[0][]);
            same("random", viaDegree(edges), findCenter(edges));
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
