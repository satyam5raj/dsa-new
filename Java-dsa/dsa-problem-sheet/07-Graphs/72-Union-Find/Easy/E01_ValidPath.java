/*
 * ============================================================================
 *  EASY 01 : FIND IF PATH EXISTS IN GRAPH  (revisited as union-find)   LeetCode #1971
 *  https://leetcode.com/problems/find-if-path-exists-in-graph/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java E01_ValidPath.java
 *  Full write-up (sweeps, BFS, union-find): 07-Graphs/64-Graph-Representation/Easy/E03_ValidPath.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The simplest DSU use: union every edge, then compare roots. This file shows why the two
 *    optimisations matter by counting pointer hops:
 *      naive DSU (attach a's root under b's root, no compression) can build a chain -> O(n) finds,
 *      union by size + path compression keeps trees flat -> ~O(1).
 *
 *  APPROACH 1 · NAIVE DSU                                Time O(E · n) worst
 *  APPROACH 2 · DSU WITH SIZE + PATH COMPRESSION         Time O(E α(n))
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Union the endpoints of every edge; the nodes are connected iff they share a root. Union by size
 *     bounds tree height by log n, and path compression flattens it further on every find."
 * ============================================================================
 */

import java.util.*;

public class E01_ValidPath {

    static long hops;

    static int[] np;
    static int naiveFind(int x) { while (np[x] != x) { x = np[x]; hops++; } return x; }
    static boolean naive(int n, int[][] edges, int s, int d) {
        np = new int[n]; for (int i = 0; i < n; i++) np[i] = i;
        for (int[] e : edges) np[naiveFind(e[0])] = naiveFind(e[1]);
        return naiveFind(s) == naiveFind(d);
    }

    static int[] parent, size;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; hops++; } return x; }
    static void union(int a, int b) { a = find(a); b = find(b); if (a == b) return; if (size[a] < size[b]) { int t = a; a = b; b = t; } parent[b] = a; size[a] += size[b]; }
    static boolean validPath(int n, int[][] edges, int source, int destination) {
        parent = new int[n]; size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        for (int[] e : edges) union(e[0], e[1]);
        return find(source) == find(destination);
    }

    public static void main(String[] args) {
        check("example 1", true, validPath(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}, 0, 2));
        check("example 2", false, validPath(6, new int[][]{{0, 1}, {0, 2}, {3, 5}, {5, 4}, {4, 3}}, 0, 5));
        int n = 20000; int[][] star = new int[n - 1][];
        for (int i = 1; i < n; i++) star[i - 1] = new int[]{0, i};          // naive: 0's root sinks one level per edge
        hops = 0; naive(n, star, 0, n - 1); long naiveHops = hops;
        hops = 0; validPath(n, star, 0, n - 1); long goodHops = hops;
        System.out.println("  pointer hops, 20000 unions (0, i): naive=" + naiveHops + "  optimized=" + goodHops);
        check("optimized DSU does far less work", true, goodHops * 100 < naiveHops);
        Random r = new Random(299);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(12), k = r.nextInt(2 * m);
            int[][] e = new int[k][]; for (int i = 0; i < k; i++) e[i] = new int[]{r.nextInt(m), r.nextInt(m)};
            int s = r.nextInt(m), d = r.nextInt(m);
            same("random", naive(m, e, s, d), validPath(m, e, s, d));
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
