/*
 * ============================================================================
 *  MEDIUM 03 : MAP OF HIGHEST PEAK                            LeetCode #1765
 *  https://leetcode.com/problems/map-of-highest-peak/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java M03_HighestPeak.java
 * ============================================================================
 *
 *  PROBLEM
 *    isWater[r][c] = 1 for water. Assign non-negative heights: water = 0, adjacent cells differ by
 *    at most 1. Maximise the highest height; return any optimal height map.
 *      [[0,1],[0,0]] -> [[1,0],[2,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Any cell's height is at most its distance to the nearest water (each step can only add 1).
 *    Setting height = that distance satisfies every rule (neighbouring distances differ by <= 1)
 *    and makes every cell as high as possible. -> 01 Matrix with water as the zeros.
 *
 *  APPROACH 1 · NEAREST WATER PER CELL BY SCANNING ALL WATER   Time O((RC)^2)
 *  APPROACH 2 · MULTI-SOURCE BFS FROM WATER (best)            Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Height can't exceed distance to water, and BFS distance from all water cells achieves that
 *     bound while keeping neighbours within 1 — so the BFS distances are an optimal map."
 *
 *  EDGE CASES   at least one water cell is guaranteed.
 * ============================================================================
 */

import java.util.*;

public class M03_HighestPeak {

    static int[][] brute(int[][] w) {
        int R = w.length, C = w[0].length; int[][] h = new int[R][C];
        List<int[]> water = new ArrayList<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (w[r][c] == 1) water.add(new int[]{r, c});
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { int d = Integer.MAX_VALUE; for (int[] x : water) d = Math.min(d, Math.abs(x[0] - r) + Math.abs(x[1] - c)); h[r][c] = d; }
        return h;
    }

    static int[][] highestPeak(int[][] isWater) {
        int R = isWater.length, C = isWater[0].length;
        int[][] h = new int[R][C];
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { if (isWater[r][c] == 1) q.add(new int[]{r, c}); else h[r][c] = -1; }
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && h[a][b] == -1) { h[a][b] = h[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
        }
        return h;
    }

    static boolean valid(int[][] w, int[][] h) {
        for (int r = 0; r < h.length; r++) for (int c = 0; c < h[0].length; c++) {
            if (h[r][c] < 0 || (w[r][c] == 1 && h[r][c] != 0)) return false;
            if (r + 1 < h.length && Math.abs(h[r][c] - h[r + 1][c]) > 1) return false;
            if (c + 1 < h[0].length && Math.abs(h[r][c] - h[r][c + 1]) > 1) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", "[[1, 0], [2, 1]]", Arrays.deepToString(highestPeak(new int[][]{{0, 1}, {0, 0}})));
        check("example 2", "[[1, 1, 0], [0, 1, 1], [1, 2, 2]]", Arrays.deepToString(highestPeak(new int[][]{{0, 0, 1}, {1, 0, 0}, {0, 0, 0}})));
        Random r = new Random(281);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] w = new int[R][C];
            for (int[] row : w) for (int j = 0; j < C; j++) row[j] = r.nextInt(5) == 0 ? 1 : 0;
            w[r.nextInt(R)][r.nextInt(C)] = 1;
            int[][] h = highestPeak(w);
            same("matches distances", Arrays.deepToString(brute(w)), Arrays.deepToString(h));
            same("valid", true, valid(w, h));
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
