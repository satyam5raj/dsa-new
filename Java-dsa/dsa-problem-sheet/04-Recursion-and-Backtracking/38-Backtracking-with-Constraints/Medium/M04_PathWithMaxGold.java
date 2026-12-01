/*
 * ============================================================================
 *  MEDIUM 04 : PATH WITH MAXIMUM GOLD                         LeetCode #1219
 *  https://leetcode.com/problems/path-with-maximum-gold/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java M04_PathWithMaxGold.java
 * ============================================================================
 *
 *  PROBLEM
 *    Grid of gold amounts (0 = no gold, can't step there). Start anywhere with gold,
 *    move up/down/left/right, never revisit a cell, collect all gold you step on.
 *    Maximum total. At most 25 cells contain gold.
 *      [[0,6,0],[5,8,7],[0,9,0]] -> 24   (9 -> 8 -> 7)
 *
 *  HOW TO THINK ABOUT IT
 *    Try every gold cell as a start; DFS over simple paths, taking the best continuation.
 *    Constraints: in bounds, gold > 0, not on the current path.
 *    Mark the cell by setting it to 0 while it's on the path, restore after.
 *
 *          0  6  0
 *          5  8  7          from 9: 9 -> 8 -> 7 = 24 (or 9 -> 8 -> 6 = 23, 9 -> 8 -> 5 = 22)
 *          0  9  0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. DFS from every cell with a separate visited set copied per path -> lots of
 *       allocation.
 *    2. DFS with in-place marking (cell = 0) and restore.
 *    3. Shortcut: if no cell has more than... (paths are bounded by 25 gold cells), the
 *       backtracking is fast enough; also if a path collects ALL gold, stop early.
 *
 *  APPROACH 1 · DFS WITH A COPIED VISITED SET             Time O(G · 3^G)  plus copying
 *  APPROACH 2 · IN-PLACE MARKING BACKTRACKING (best)      Time O(G · 3^G)  Space O(G) stack
 *       (G = gold cells; after the first step each cell has at most 3 new directions)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Marking the grid itself avoids allocating sets per path; the early exit when all
 *    gold is collected skips the remaining starts.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Copy: "DFS from each gold cell with a visited set copied for each branch."
 *    Best: "DFS returns the best gold collectable from (r, c). I take the cell's gold, set it to 0
 *           so the path can't reuse it, explore the 4 neighbours, then restore it. The answer is
 *           the best over all starting cells; if I ever collect all gold I stop."
 *
 *  EDGE CASES   no gold -> 0; a single gold cell; snake-like paths.
 * ============================================================================
 */

import java.util.*;

public class M04_PathWithMaxGold {

    static final int[] DR = {1, -1, 0, 0}, DC = {0, 0, 1, -1};

    static int maxGoldCopy(int[][] g) {
        int best = 0;
        for (int r = 0; r < g.length; r++)
            for (int c = 0; c < g[0].length; c++)
                if (g[r][c] > 0) best = Math.max(best, copyDfs(g, r, c, new HashSet<>()));
        return best;
    }
    private static int copyDfs(int[][] g, int r, int c, Set<Integer> seen) {
        Set<Integer> mine = new HashSet<>(seen);                 // copy per call
        mine.add(r * 100 + c);
        int best = 0;
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nr < g.length && nc >= 0 && nc < g[0].length && g[nr][nc] > 0 && !mine.contains(nr * 100 + nc))
                best = Math.max(best, copyDfs(g, nr, nc, mine));
        }
        return g[r][c] + best;
    }

    static int getMaximumGold(int[][] grid) {
        int total = 0, best = 0;
        for (int[] row : grid) for (int x : row) total += x;
        for (int r = 0; r < grid.length; r++)
            for (int c = 0; c < grid[0].length; c++)
                if (grid[r][c] > 0) {
                    best = Math.max(best, dfs(grid, r, c));
                    if (best == total) return best;               // collected everything
                }
        return best;
    }
    private static int dfs(int[][] g, int r, int c) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] == 0) return 0;
        int gold = g[r][c];
        g[r][c] = 0;                                             // on the path
        int best = 0;
        for (int d = 0; d < 4; d++) best = Math.max(best, dfs(g, r + DR[d], c + DC[d]));
        g[r][c] = gold;                                          // restore
        return gold + best;
    }

    public static void main(String[] args) {
        check("example 1", 24, getMaximumGold(new int[][]{{0, 6, 0}, {5, 8, 7}, {0, 9, 0}}));
        check("example 2", 28, getMaximumGold(new int[][]{{1, 0, 7}, {2, 0, 6}, {3, 4, 5}, {0, 3, 0}, {9, 0, 20}}));
        check("no gold", 0, getMaximumGold(new int[][]{{0, 0}, {0, 0}}));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(4) == 0 ? 0 : r.nextInt(10);
            int want = maxGoldCopy(g);
            same("random #" + t, want, getMaximumGold(g));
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
