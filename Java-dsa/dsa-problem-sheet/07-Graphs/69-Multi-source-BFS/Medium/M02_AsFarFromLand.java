/*
 * ============================================================================
 *  MEDIUM 02 : AS FAR FROM LAND AS POSSIBLE                   LeetCode #1162
 *  https://leetcode.com/problems/as-far-from-land-as-possible/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java M02_AsFarFromLand.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid, 1 land, 0 water. Find the water cell whose distance (Manhattan, 4-directional)
 *    to the nearest land is MAXIMAL; return that distance, or -1 if no land or no water.
 *      [[1,0,1],[0,0,0],[1,0,1]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    "Distance to the nearest land" for all water cells -> multi-source BFS from all land cells;
 *    the number of BFS levels needed to cover all water is the answer.
 *    Brute: for every water cell, check every land cell (Manhattan distance), take the min; then
 *    the max over water cells -> O((n^2)^2).
 *
 *  APPROACH 1 · EVERY WATER × EVERY LAND                 Time O(n^4)
 *  APPROACH 2 · MULTI-SOURCE BFS FROM LAND (best)        Time O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Min Manhattan distance to any land per water cell, then the max."
 *    BFS:   "All land cells start the BFS; the last water cell to be reached is the farthest, and
 *            its level is the answer."
 *
 *  EDGE CASES   all land or all water -> -1.
 * ============================================================================
 */

import java.util.*;

public class M02_AsFarFromLand {

    static int brute(int[][] g) {
        int n = g.length, best = -1;
        List<int[]> land = new ArrayList<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g[r][c] == 1) land.add(new int[]{r, c});
        if (land.isEmpty() || land.size() == n * n) return -1;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            if (g[r][c] == 1) continue;
            int d = Integer.MAX_VALUE; for (int[] l : land) d = Math.min(d, Math.abs(l[0] - r) + Math.abs(l[1] - c));
            best = Math.max(best, d);
        }
        return best;
    }

    static int maxDistance(int[][] grid) {
        int n = grid.length;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (grid[r][c] == 1) { seen[r][c] = true; q.add(new int[]{r, c}); }
        if (q.isEmpty() || q.size() == n * n) return -1;
        int dist = -1;
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            dist++;
            for (int k = q.size(); k > 0; k--) {
                int[] p = q.poll();
                for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); } }
            }
        }
        return dist;
    }

    public static void main(String[] args) {
        check("example 1", 2, maxDistance(new int[][]{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}));
        check("example 2", 4, maxDistance(new int[][]{{1, 0, 0}, {0, 0, 0}, {0, 0, 0}}));
        Random r = new Random(280);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(4) == 0 ? 1 : 0;
            same("random", brute(g), maxDistance(g));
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
