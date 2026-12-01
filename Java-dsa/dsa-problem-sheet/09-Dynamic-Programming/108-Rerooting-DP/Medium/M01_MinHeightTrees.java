/*
 * ============================================================================
 *  MEDIUM 01 : MINIMUM HEIGHT TREES  (revisited as rerooting)  LeetCode #310
 *  https://leetcode.com/problems/minimum-height-trees/
 *  Stage 9 · Pattern 108 · Rerooting DP
 *  Run:  java M01_MinHeightTrees.java
 *  Full write-up (BFS per root, leaf trimming): 07-Graphs/64-Graph-Representation/Hard/H01_MinHeightTrees.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The height of the tree rooted at v = the farthest distance from v — exactly Tree Distances I (E01).
 *    Rerooting gives every node's height in O(n); the answer is all nodes with the minimum. (Leaf trimming
 *    in the original file is the other O(n) solution.)
 *      n 4, [[1,0],[1,2],[1,3]] -> [1]        n 6, [[3,0],[3,1],[3,2],[3,4],[5,4]] -> [3,4]
 *
 *  APPROACH 1 · BFS FROM EVERY ROOT                      Time O(n^2)
 *  APPROACH 2 · REROOTING (down1/down2/up)               Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A root's height is its eccentricity. I compute every node's eccentricity with one down pass and one
 *     up pass, then return the nodes with the smallest."
 * ============================================================================
 */

import java.util.*;

public class M01_MinHeightTrees {

    static List<List<Integer>> adj(int n, int[][] e) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); } return a; }

    static List<Integer> brute(int n, int[][] e) {
        List<List<Integer>> a = adj(n, e); int[] h = new int[n]; int best = Integer.MAX_VALUE;
        for (int s = 0; s < n; s++) { int[] d = new int[n]; Arrays.fill(d, -1); d[s] = 0; Deque<Integer> q = new ArrayDeque<>(List.of(s)); while (!q.isEmpty()) { int u = q.poll(); h[s] = Math.max(h[s], d[u]); for (int v : a.get(u)) if (d[v] < 0) { d[v] = d[u] + 1; q.add(v); } } best = Math.min(best, h[s]); }
        List<Integer> out = new ArrayList<>(); for (int v = 0; v < n; v++) if (h[v] == best) out.add(v); return out;
    }

    static List<Integer> findMinHeightTrees(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        int[] parent = new int[n], order = new int[n]; Arrays.fill(parent, -1); int h = 0, t = 0; order[t++] = 0;
        while (h < t) { int u = order[h++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[t++] = v; } }
        int[] d1 = new int[n], d2 = new int[n], via = new int[n], up = new int[n];
        Arrays.fill(via, -1);
        for (int k = n - 1; k >= 0; k--) { int v = order[k]; for (int c : a.get(v)) { if (c == parent[v]) continue; int len = d1[c] + 1; if (len > d1[v]) { d2[v] = d1[v]; d1[v] = len; via[v] = c; } else if (len > d2[v]) d2[v] = len; } }
        for (int k = 1; k < n; k++) { int c = order[k], p = parent[c]; up[c] = 1 + Math.max(up[p], via[p] == c ? d2[p] : d1[p]); }
        int best = Integer.MAX_VALUE; int[] height = new int[n];
        for (int v = 0; v < n; v++) { height[v] = Math.max(d1[v], up[v]); best = Math.min(best, height[v]); }
        List<Integer> out = new ArrayList<>(); for (int v = 0; v < n; v++) if (height[v] == best) out.add(v); return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1), findMinHeightTrees(4, new int[][]{{1, 0}, {1, 2}, {1, 3}}));
        check("example 2", List.of(3, 4), findMinHeightTrees(6, new int[][]{{3, 0}, {3, 1}, {3, 2}, {3, 4}, {5, 4}}));
        Random r = new Random(543);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(15); int[][] e = new int[n - 1][]; for (int v = 1; v < n; v++) e[v - 1] = new int[]{v, r.nextInt(v)}; same("random", brute(n, e), findMinHeightTrees(n, e)); }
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
