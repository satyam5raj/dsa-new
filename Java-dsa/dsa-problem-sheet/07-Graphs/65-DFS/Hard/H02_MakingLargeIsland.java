/*
 * ============================================================================
 *  HARD 02 : MAKING A LARGE ISLAND                            LeetCode #827
 *  https://leetcode.com/problems/making-a-large-island/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java H02_MakingLargeIsland.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n binary grid (n ≤ 500). Change AT MOST one 0 to 1. Largest island possible?
 *      [[1,0],[0,1]] -> 3      [[1,1],[1,0]] -> 4      [[1,1],[1,1]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: flip each 0, recompute the largest island -> O((n^2)^2).
 *    Label once: DFS each island, write its ID (2, 3, ...) into the cells, record size[id].
 *    For each 0 cell: the new island = 1 + sum of sizes of the DISTINCT island IDs among its 4
 *    neighbours (a set of up to 4 IDs, so the same island isn't counted twice).
 *    Also consider "no flip" (all ones -> the whole grid).
 *
 *        1 0        islands: A = {(0,0)} size 1, B = {(1,1)} size 1
 *        0 1        flipping (0,1): neighbours carry ids {A, B} -> 1 + 1 + 1 = 3
 *
 *  APPROACH 1 · FLIP EACH ZERO AND RECOUNT               Time O(n^4)
 *  APPROACH 2 · LABEL ISLANDS + DISTINCT NEIGHBOUR IDS (best)   Time O(n^2)  Space O(n^2)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Island sizes don't change when you consider a flip — only which islands get glued — so
 *    compute sizes once and combine them in O(1) per zero cell.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every flip and run a fresh max-area search."
 *    Label: "First pass paints each island with a unique id and stores its size. Second pass, for
 *            each water cell, adds up the sizes of the different ids around it plus one."
 *
 *  EDGE CASES   no zeros (answer n²); no ones (answer 1).
 * ============================================================================
 */

import java.util.*;

public class H02_MakingLargeIsland {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int maxArea(int[][] g) {
        int n = g.length, best = 0; boolean[][] seen = new boolean[n][n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            if (g[r][c] == 0 || seen[r][c]) continue;
            int size = 0; Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c}); seen[r][c] = true;
            while (!st.isEmpty()) { int[] p = st.pop(); size++; for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; st.push(new int[]{a, b}); } } }
            best = Math.max(best, size);
        }
        return best;
    }
    static int brute(int[][] grid) {
        int n = grid.length, best = maxArea(grid);
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (grid[r][c] == 0) { grid[r][c] = 1; best = Math.max(best, maxArea(grid)); grid[r][c] = 0; }
        return best;
    }

    static int largestIsland(int[][] grid) {
        int n = grid.length;
        int[][] g = new int[n][]; for (int i = 0; i < n; i++) g[i] = grid[i].clone();
        List<Integer> size = new ArrayList<>(List.of(0, 0));        // ids start at 2
        int best = 0;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++)
            if (g[r][c] == 1) { int id = size.size(); size.add(paint(g, r, c, id)); best = Math.max(best, size.get(id)); }
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
            if (g[r][c] != 0) continue;
            Set<Integer> ids = new HashSet<>();
            for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && g[a][b] > 1) ids.add(g[a][b]); }
            int total = 1; for (int id : ids) total += size.get(id);
            best = Math.max(best, total);
        }
        return best;
    }
    private static int paint(int[][] g, int r, int c, int id) {
        int n = g.length, count = 0;
        Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c}); g[r][c] = id;
        while (!st.isEmpty()) { int[] p = st.pop(); count++; for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && g[a][b] == 1) { g[a][b] = id; st.push(new int[]{a, b}); } } }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, largestIsland(new int[][]{{1, 0}, {0, 1}}));
        check("example 2", 4, largestIsland(new int[][]{{1, 1}, {1, 0}}));
        check("example 3", 4, largestIsland(new int[][]{{1, 1}, {1, 1}}));
        check("all water", 1, largestIsland(new int[][]{{0, 0}, {0, 0}}));
        Random r = new Random(250);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(2);
            same("random", brute(g), largestIsland(g));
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
