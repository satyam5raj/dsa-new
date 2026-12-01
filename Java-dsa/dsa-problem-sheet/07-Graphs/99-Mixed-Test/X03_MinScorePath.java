/*
 * ============================================================================
 *  MIXED 03 : MINIMUM SCORE OF A PATH BETWEEN TWO CITIES      LeetCode #2492
 *  https://leetcode.com/problems/minimum-score-of-a-path-between-two-cities/
 *  Stage 7 · Mixed Test   ->  PATTERN: Connected components / Union-Find
 *  Run:  java X03_MinScorePath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected roads with distances; 1 and n are connected. A path's score is its MINIMUM road
 *    distance. Paths may revisit cities and roads. Minimum possible score of a path from 1 to n.
 *      n 4, [[1,2,9],[2,3,6],[2,4,5],[1,4,7]] -> 5
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Roads may be reused" -> a path can detour to ANY road in the component of 1 and come back. So
 *    the answer is just the smallest road in 1's connected component — no shortest-path machinery.
 *
 *  APPROACH 1 · DIJKSTRA-STYLE MIN-SCORE SEARCH (unnecessary)   Time O(E log V)
 *  APPROACH 2 · DFS / UNION-FIND, MIN EDGE IN THE COMPONENT (best)   Time O(V + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Since roads can be repeated, from 1 I can walk to any road in my component, use it, and continue
 *     to n (which is in the same component). So the answer is the minimum road weight in that
 *     component."
 *
 *  EDGE CASES   other components with tiny roads must be ignored.
 * ============================================================================
 */

import java.util.*;

public class X03_MinScorePath {

    static int bottleneckSearch(int n, int[][] roads) {             // walks allowed: best "min edge" reachable at n, via relaxation
        int[] best = new int[n + 1]; Arrays.fill(best, Integer.MAX_VALUE);
        boolean changed = true; boolean[] reach = new boolean[n + 1]; reach[1] = true;
        while (changed) {
            changed = false;
            for (int[] e : roads) for (int k = 0; k < 2; k++) {
                int a = k == 0 ? e[0] : e[1], b = k == 0 ? e[1] : e[0];
                if (!reach[a]) continue;
                int v = Math.min(best[a], e[2]);
                if (!reach[b] || v < best[b]) { reach[b] = true; if (v < best[b]) best[b] = v; changed = true; }
            }
        }
        return best[n];
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int minScore(int n, int[][] roads) {
        parent = new int[n + 1]; for (int i = 0; i <= n; i++) parent[i] = i;
        for (int[] e : roads) parent[find(e[0])] = find(e[1]);
        int best = Integer.MAX_VALUE, root = find(1);
        for (int[] e : roads) if (find(e[0]) == root) best = Math.min(best, e[2]);
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 5, minScore(4, new int[][]{{1, 2, 9}, {2, 3, 6}, {2, 4, 5}, {1, 4, 7}}));
        check("example 2", 2, minScore(4, new int[][]{{1, 2, 2}, {1, 3, 4}, {3, 4, 7}}));
        Random r = new Random(353);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(8);
            List<int[]> e = new ArrayList<>(); e.add(new int[]{1, n, 1 + r.nextInt(30)});
            for (int k = r.nextInt(2 * n); k > 0; k--) { int a = 1 + r.nextInt(n), b; do b = 1 + r.nextInt(n); while (b == a); e.add(new int[]{a, b, 1 + r.nextInt(30)}); }
            int[][] roads = e.toArray(new int[0][]);
            same("random", bottleneckSearch(n, roads), minScore(n, roads));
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
