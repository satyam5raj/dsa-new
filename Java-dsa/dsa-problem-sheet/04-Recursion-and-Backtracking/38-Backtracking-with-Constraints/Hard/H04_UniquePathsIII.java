/*
 * ============================================================================
 *  HARD 04 : UNIQUE PATHS III                                 LeetCode #980
 *  https://leetcode.com/problems/unique-paths-iii/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java H04_UniquePathsIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    1 = start, 2 = end, 0 = empty, -1 = obstacle. Count 4-directional walks from start
 *    to end that visit EVERY non-obstacle square exactly once. R·C <= 20.
 *      [[1,0,0,0],[0,0,0,0],[0,0,2,-1]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Hamiltonian-path counting with backtracking. Count the squares that must be
 *    walked (empties + start + end). DFS from the start, marking visited squares; when
 *    reaching the end, it counts only if every square was visited.
 *
 *      constraint check AT THE END: reaching '2' with remaining > 0 -> not a valid path.
 *      count-based pruning: carry `remaining` instead of re-scanning the grid.
 *
 *    Bitmask memo (R·C <= 20): state = (cell, set of visited cells) -> 20 · 2^20 states.
 *    Different orders reaching the same (cell, visited set) share the count.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: DFS recording the path; at the end cell, re-scan the whole grid to check
 *       all squares were visited -> O(R·C) per arrival.
 *    2. Carry a remaining counter: O(1) check at the end.
 *    3. Memoise on (cell, visitedMask) for a worst-case bound.
 *
 *  APPROACH 1 · DFS + FULL-GRID CHECK AT THE END          Time O(3^N · N)
 *  APPROACH 2 · DFS WITH A REMAINING COUNTER (best)       Time O(3^N)          Space O(N)
 *  APPROACH 3 · MEMO ON (CELL, VISITED MASK)              Time O(N^2 · 2^N)    Space O(N · 2^N)
 *       (N = number of cells)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The counter removes the O(N) re-scan per arrival; memoisation merges paths that
 *    reached the same cell having visited the same set.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Walk every simple path from the start; when I reach the end, check the grid to see
 *            if every free square was used."
 *    Count: "Count the walkable squares first; decrement on each step. At the end square the
 *            path counts only if the counter is zero. Mark squares with −1 while on the path."
 *    Memo:  "dp(cell, visited) = number of ways to finish from cell given the visited set;
 *            cache it in a map keyed by both."
 *
 *  EDGE CASES   start adjacent to end with other squares unvisited -> 0; grid with no empties.
 * ============================================================================
 */

import java.util.*;

public class H04_UniquePathsIII {

    static final int[] DR = {1, -1, 0, 0}, DC = {0, 0, 1, -1};

    static int pathsBrute(int[][] g) {
        int[] s = find(g, 1);
        return bruteDfs(copy(g), s[0], s[1]);
    }
    private static int bruteDfs(int[][] g, int r, int c) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] == -1 || g[r][c] == 3) return 0;
        if (g[r][c] == 2) {                                           // check coverage by scanning
            for (int[] row : g) for (int x : row) if (x == 0) return 0;
            return 1;
        }
        int saved = g[r][c];
        g[r][c] = 3;                                                  // visited
        int total = 0;
        for (int d = 0; d < 4; d++) total += bruteDfs(g, r + DR[d], c + DC[d]);
        g[r][c] = saved;
        return total;
    }

    static int uniquePathsIII(int[][] grid) {
        int[][] g = copy(grid);
        int walkable = 0;
        for (int[] row : g) for (int x : row) if (x != -1) walkable++;
        int[] s = find(g, 1);
        return dfs(g, s[0], s[1], walkable);
    }
    private static int dfs(int[][] g, int r, int c, int remaining) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] == -1) return 0;
        if (g[r][c] == 2) return remaining == 1 ? 1 : 0;              // the end square is the last one
        int saved = g[r][c];
        g[r][c] = -1;                                                 // on the path
        int total = 0;
        for (int d = 0; d < 4; d++) total += dfs(g, r + DR[d], c + DC[d], remaining - 1);
        g[r][c] = saved;
        return total;
    }

    static int pathsMemo(int[][] g) {
        int R = g.length, C = g[0].length;
        int full = 0;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (g[r][c] != -1) full |= 1 << (r * C + c);
        int[] s = find(g, 1);
        return memo(g, s[0] * C + s[1], 1 << (s[0] * C + s[1]), full, new HashMap<>());
    }
    private static int memo(int[][] g, int cell, int mask, int full, Map<Long, Integer> cache) {
        int C = g[0].length, r = cell / C, c = cell % C;
        if (g[r][c] == 2) return mask == full ? 1 : 0;
        long key = (long) cell << 32 | mask;
        Integer hit = cache.get(key);
        if (hit != null) return hit;
        int total = 0;
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr < 0 || nr >= g.length || nc < 0 || nc >= C || g[nr][nc] == -1) continue;
            int bit = 1 << (nr * C + nc);
            if ((mask & bit) != 0) continue;
            total += memo(g, nr * C + nc, mask | bit, full, cache);
        }
        cache.put(key, total);
        return total;
    }

    static int[] find(int[][] g, int v) { for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) if (g[r][c] == v) return new int[]{r, c}; return null; }
    static int[][] copy(int[][] g) { int[][] c = new int[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    public static void main(String[] args) {
        check("example 1", 2, uniquePathsIII(new int[][]{{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 2, -1}}));
        check("example 2", 4, uniquePathsIII(new int[][]{{1, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 2}}));
        check("example 3", 0, uniquePathsIII(new int[][]{{0, 1}, {2, 0}}));
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            if (R * C < 2) C = 2;
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(5) == 0 ? -1 : 0;
            List<int[]> cells = new ArrayList<>();
            for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) cells.add(new int[]{i, j});
            Collections.shuffle(cells, r);
            g[cells.get(0)[0]][cells.get(0)[1]] = 1;
            g[cells.get(1)[0]][cells.get(1)[1]] = 2;
            int want = pathsBrute(g);
            same("counter #" + t, want, uniquePathsIII(g));
            same("memo #" + t, want, pathsMemo(g));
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
