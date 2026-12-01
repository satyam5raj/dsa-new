/*
 * ============================================================================
 *  EASY 01 : FLOOD FILL                                       LeetCode #733
 *  https://leetcode.com/problems/flood-fill/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java E01_FloodFill.java
 * ============================================================================
 *
 *  PROBLEM
 *    Recolour the 4-connected region of pixels that have the same colour as image[sr][sc]
 *    (starting there) to `color`.
 *      [[1,1,1],[1,1,0],[1,0,1]], (1,1), 2 -> [[2,2,2],[2,2,0],[2,0,1]]
 *
 *  HOW TO THINK ABOUT IT
 *    DFS from (sr, sc) over cells with the original colour, painting as you go; painting doubles
 *    as the visited mark. TRAP: if the new colour equals the original, painting doesn't mark
 *    anything -> infinite recursion. Return early in that case.
 *
 *  APPROACH 1 · REPEATED SWEEPS (paint neighbours of painted cells until stable)   O((RC)^2)
 *  APPROACH 2 · RECURSIVE DFS (pattern)                  Time O(RC)  Space O(RC) stack
 *  APPROACH 3 · ITERATIVE STACK                          Time O(RC)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sweep: "Paint the start; keep passing over the grid painting any original-coloured cell next
 *            to a painted one, until a pass changes nothing."
 *    DFS:   "Paint the cell and recurse into the 4 neighbours that still have the old colour."
 *    Stack: "Same with an explicit stack to avoid deep recursion."
 *
 *  EDGE CASES   new colour == old colour (return unchanged); 1x1 image.
 * ============================================================================
 */

import java.util.*;

public class E01_FloodFill {

    static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    static int[][] sweeps(int[][] image, int sr, int sc, int color) {
        int[][] g = copy(image); int old = g[sr][sc];
        if (old == color) return g;
        boolean[][] painted = new boolean[g.length][g[0].length]; painted[sr][sc] = true;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) {
                if (painted[r][c] || g[r][c] != old) continue;
                if ((r > 0 && painted[r - 1][c]) || (r + 1 < g.length && painted[r + 1][c]) || (c > 0 && painted[r][c - 1]) || (c + 1 < g[0].length && painted[r][c + 1])) { painted[r][c] = true; changed = true; }
            }
        }
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) if (painted[r][c]) g[r][c] = color;
        return g;
    }

    static int[][] floodFill(int[][] image, int sr, int sc, int color) {
        int[][] g = copy(image);
        if (g[sr][sc] != color) dfs(g, sr, sc, g[sr][sc], color);
        return g;
    }
    private static void dfs(int[][] g, int r, int c, int old, int color) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] != old) return;
        g[r][c] = color;
        dfs(g, r + 1, c, old, color); dfs(g, r - 1, c, old, color); dfs(g, r, c + 1, old, color); dfs(g, r, c - 1, old, color);
    }

    static int[][] viaStack(int[][] image, int sr, int sc, int color) {
        int[][] g = copy(image); int old = g[sr][sc];
        if (old == color) return g;
        Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{sr, sc}); g[sr][sc] = color;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!st.isEmpty()) {
            int[] p = st.pop();
            for (int[] d : dirs) { int r = p[0] + d[0], c = p[1] + d[1]; if (r >= 0 && r < g.length && c >= 0 && c < g[0].length && g[r][c] == old) { g[r][c] = color; st.push(new int[]{r, c}); } }
        }
        return g;
    }

    public static void main(String[] args) {
        check("example 1", "[[2, 2, 2], [2, 2, 0], [2, 0, 1]]", Arrays.deepToString(floodFill(new int[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}, 1, 1, 2)));
        check("example 2", "[[0, 0, 0], [0, 0, 0]]", Arrays.deepToString(floodFill(new int[][]{{0, 0, 0}, {0, 0, 0}}, 0, 0, 0)));
        Random r = new Random(242);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(3);
            int sr = r.nextInt(R), sc = r.nextInt(C), col = r.nextInt(3);
            String want = Arrays.deepToString(sweeps(g, sr, sc, col));
            same("dfs", want, Arrays.deepToString(floodFill(g, sr, sc, col)));
            same("stack", want, Arrays.deepToString(viaStack(g, sr, sc, col)));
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
