/*
 * ============================================================================
 *  EASY 01 : NUMBER OF PROVINCES                              LeetCode #547
 *  https://leetcode.com/problems/number-of-provinces/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java E01_NumberOfProvinces.java
 * ============================================================================
 *
 *  PROBLEM
 *    isConnected[i][j] = 1 if cities i and j are directly connected (adjacency matrix,
 *    symmetric). Count provinces (connected components).
 *      [[1,1,0],[1,1,0],[0,0,1]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Each unvisited city starts a new province; DFS marks everything reachable from it.
 *    Union-find: union every connected pair, count distinct roots.
 *
 *  APPROACH 1 · DFS ON THE ADJACENCY MATRIX              Time O(n^2)  Space O(n)
 *  APPROACH 2 · UNION-FIND (rank + path compression)     Time O(n^2 α(n))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Loop over cities; an unvisited one is a new province — DFS through matrix row i to mark
 *          all cities it reaches."
 *    UF:  "Start with n sets; each connected pair merges two sets, reducing the count."
 *
 *  EDGE CASES   all isolated -> n; all connected -> 1.
 * ============================================================================
 */

import java.util.*;

public class E01_NumberOfProvinces {

    static int findCircleNum(int[][] isConnected) {
        int n = isConnected.length, count = 0;
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) if (!seen[i]) { count++; dfs(isConnected, i, seen); }
        return count;
    }
    private static void dfs(int[][] m, int u, boolean[] seen) {
        seen[u] = true;
        for (int v = 0; v < m.length; v++) if (m[u][v] == 1 && !seen[v]) dfs(m, v, seen);
    }

    static int[] parent, rank;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean union(int a, int b) {
        a = find(a); b = find(b);
        if (a == b) return false;
        if (rank[a] < rank[b]) { int t = a; a = b; b = t; }
        parent[b] = a; if (rank[a] == rank[b]) rank[a]++;
        return true;
    }
    static int viaUF(int[][] m) {
        int n = m.length, comps = n;
        parent = new int[n]; rank = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (m[i][j] == 1 && union(i, j)) comps--;
        return comps;
    }

    public static void main(String[] args) {
        check("example 1", 2, findCircleNum(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}));
        check("example 2", 3, findCircleNum(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}));
        Random r = new Random(261);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12);
            int[][] m = new int[n][n];
            for (int i = 0; i < n; i++) { m[i][i] = 1; for (int j = i + 1; j < n; j++) if (r.nextInt(5) == 0) m[i][j] = m[j][i] = 1; }
            same("random", findCircleNum(m), viaUF(m));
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
