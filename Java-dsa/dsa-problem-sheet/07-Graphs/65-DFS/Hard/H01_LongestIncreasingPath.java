/*
 * ============================================================================
 *  HARD 01 : LONGEST INCREASING PATH IN A MATRIX              LeetCode #329
 *  https://leetcode.com/problems/longest-increasing-path-in-a-matrix/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java H01_LongestIncreasingPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest STRICTLY increasing path moving up/down/left/right.
 *      [[9,9,4],[6,6,8],[2,1,1]] -> 4   (1 -> 2 -> 6 -> 9)
 *
 *  HOW TO THINK ABOUT IT
 *    Strictly increasing moves can never cycle -> the cells form a DAG. So the longest path
 *    starting at a cell is FIXED: memo[r][c] = 1 + max(memo[neighbour] for larger neighbours).
 *    No visited set needed (can't revisit on an increasing path).
 *    Brute: DFS from every cell without memo -> exponential.
 *    Topological peel (Kahn): start from the local PEAKS (no larger neighbour), remove them
 *    layer by layer, each time unlocking smaller neighbours; the number of layers equals the
 *    length of the longest increasing path.
 *
 *  APPROACH 1 · DFS FROM EVERY CELL, NO MEMO             Time exponential worst
 *  APPROACH 2 · DFS + MEMO (pattern, best)               Time O(RC)  Space O(RC)
 *  APPROACH 3 · TOPOLOGICAL LAYERS (Kahn)                Time O(RC)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every increasing path."
 *    Memo:  "Increasing paths can't loop, so the best path from a cell depends only on the cell:
 *            cache it. Each cell is solved once."
 *    Kahn:  "Out-degree = number of larger neighbours. Repeatedly remove cells with out-degree 0
 *            (current peaks) layer by layer; the number of layers is the longest path length."
 *
 *  EDGE CASES   all equal -> 1; single cell.
 * ============================================================================
 */

import java.util.*;

public class H01_LongestIncreasingPath {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int brute(int[][] m) { int best = 0; for (int r = 0; r < m.length; r++) for (int c = 0; c < m[0].length; c++) best = Math.max(best, plain(m, r, c)); return best; }
    private static int plain(int[][] m, int r, int c) {
        int best = 1;
        for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < m.length && b >= 0 && b < m[0].length && m[a][b] > m[r][c]) best = Math.max(best, 1 + plain(m, a, b)); }
        return best;
    }

    static int longestIncreasingPath(int[][] matrix) {
        int[][] memo = new int[matrix.length][matrix[0].length];
        int best = 0;
        for (int r = 0; r < matrix.length; r++) for (int c = 0; c < matrix[0].length; c++) best = Math.max(best, dfs(matrix, r, c, memo));
        return best;
    }
    private static int dfs(int[][] m, int r, int c, int[][] memo) {
        if (memo[r][c] != 0) return memo[r][c];
        int best = 1;
        for (int[] d : D) {
            int a = r + d[0], b = c + d[1];
            if (a >= 0 && a < m.length && b >= 0 && b < m[0].length && m[a][b] > m[r][c]) best = Math.max(best, 1 + dfs(m, a, b, memo));
        }
        return memo[r][c] = best;
    }

    static int viaKahn(int[][] m) {
        int R = m.length, C = m[0].length;
        int[][] out = new int[R][C];
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && m[a][b] > m[r][c]) out[r][c]++; }
            if (out[r][c] == 0) q.add(new int[]{r, c});
        }
        int layers = 0;
        while (!q.isEmpty()) {
            layers++;
            for (int s = q.size(); s > 0; s--) {
                int[] p = q.poll();
                for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && m[a][b] < m[p[0]][p[1]] && --out[a][b] == 0) q.add(new int[]{a, b}); }
            }
        }
        return layers;
    }

    public static void main(String[] args) {
        check("example 1", 4, longestIncreasingPath(new int[][]{{9, 9, 4}, {6, 6, 8}, {2, 1, 1}}));
        check("example 2", 4, longestIncreasingPath(new int[][]{{3, 4, 5}, {3, 2, 6}, {2, 2, 1}}));
        check("example 3", 1, longestIncreasingPath(new int[][]{{1}}));
        Random r = new Random(249);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] m = new int[R][C];
            for (int[] row : m) for (int j = 0; j < C; j++) row[j] = r.nextInt(10);
            int want = brute(m);
            same("memo", want, longestIncreasingPath(m));
            same("kahn", want, viaKahn(m));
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
