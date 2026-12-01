/*
 * ============================================================================
 *  MEDIUM 01 : 01 MATRIX                                      LeetCode #542
 *  https://leetcode.com/problems/01-matrix/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java M01_ZeroOneMatrix.java
 * ============================================================================
 *
 *  PROBLEM
 *    For every cell, the distance (4-directional steps) to the nearest 0.
 *      [[0,0,0],[0,1,0],[1,1,1]] -> [[0,0,0],[0,1,0],[1,2,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: BFS from every 1 until a 0 is found -> O((RC)^2).
 *    Multi-source BFS: all 0s start at distance 0; BFS fills every 1 with its nearest-0 distance.
 *    DP alternative (Manhattan distance with no obstacles): two passes —
 *      top-left -> bottom-right: d = min(d, up + 1, left + 1)
 *      bottom-right -> top-left: d = min(d, down + 1, right + 1)
 *
 *  APPROACH 1 · BFS FROM EVERY 1                         Time O((RC)^2)
 *  APPROACH 2 · MULTI-SOURCE BFS FROM ALL 0s (pattern)   Time O(RC)
 *  APPROACH 3 · TWO-PASS DP                              Time O(RC)  Space O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Search outward from each 1 until a 0 is found."
 *    BFS:   "Queue every 0 at distance 0, mark 1s as unknown, and BFS: each 1 gets its distance the
 *            first time it's reached."
 *    DP:    "A shortest path to the nearest 0 comes from one of the four directions; one forward pass
 *            covers up/left, one backward pass covers down/right."
 *
 *  EDGE CASES   at least one 0 is guaranteed; single row/column.
 * ============================================================================
 */

import java.util.*;

public class M01_ZeroOneMatrix {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int[][] brute(int[][] m) {
        int R = m.length, C = m[0].length; int[][] res = new int[R][C];
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (m[r][c] == 0) continue;
            int[][] dist = new int[R][C]; for (int[] row : dist) Arrays.fill(row, -1); dist[r][c] = 0;
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c});
            while (!q.isEmpty()) {
                int[] p = q.poll();
                if (m[p[0]][p[1]] == 0) { res[r][c] = dist[p[0]][p[1]]; break; }
                for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && dist[a][b] < 0) { dist[a][b] = dist[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
            }
        }
        return res;
    }

    static int[][] updateMatrix(int[][] mat) {
        int R = mat.length, C = mat[0].length;
        int[][] dist = new int[R][C];
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) { if (mat[r][c] == 0) q.add(new int[]{r, c}); else dist[r][c] = -1; }
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : D) {
                int a = p[0] + d[0], b = p[1] + d[1];
                if (a >= 0 && a < R && b >= 0 && b < C && dist[a][b] == -1) { dist[a][b] = dist[p[0]][p[1]] + 1; q.add(new int[]{a, b}); }
            }
        }
        return dist;
    }

    static int[][] twoPass(int[][] mat) {
        int R = mat.length, C = mat[0].length, INF = R + C;
        int[][] d = new int[R][C];
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            d[r][c] = mat[r][c] == 0 ? 0 : INF;
            if (r > 0) d[r][c] = Math.min(d[r][c], d[r - 1][c] + 1);
            if (c > 0) d[r][c] = Math.min(d[r][c], d[r][c - 1] + 1);
        }
        for (int r = R - 1; r >= 0; r--) for (int c = C - 1; c >= 0; c--) {
            if (r + 1 < R) d[r][c] = Math.min(d[r][c], d[r + 1][c] + 1);
            if (c + 1 < C) d[r][c] = Math.min(d[r][c], d[r][c + 1] + 1);
        }
        return d;
    }

    public static void main(String[] args) {
        check("example 1", "[[0, 0, 0], [0, 1, 0], [0, 0, 0]]", Arrays.deepToString(updateMatrix(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}})));
        check("example 2", "[[0, 0, 0], [0, 1, 0], [1, 2, 1]]", Arrays.deepToString(updateMatrix(new int[][]{{0, 0, 0}, {0, 1, 0}, {1, 1, 1}})));
        Random r = new Random(279);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] m = new int[R][C];
            for (int[] row : m) for (int j = 0; j < C; j++) row[j] = r.nextInt(3) == 0 ? 0 : 1;
            m[r.nextInt(R)][r.nextInt(C)] = 0;
            String want = Arrays.deepToString(brute(m));
            same("bfs", want, Arrays.deepToString(updateMatrix(m)));
            same("dp", want, Arrays.deepToString(twoPass(m)));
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
