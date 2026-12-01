/*
 * ============================================================================
 *  MIXED 02 : NEAREST EXIT FROM ENTRANCE IN MAZE              LeetCode #1926
 *  https://leetcode.com/problems/nearest-exit-from-entrance-in-maze/
 *  Stage 7 · Mixed Test   ->  PATTERN: BFS
 *  Run:  java X02_NearestExit.java
 * ============================================================================
 *
 *  PROBLEM
 *    Maze of '.' and '+'. From `entrance`, fewest steps to an EXIT: an empty border cell that is not
 *    the entrance itself. -1 if none.
 *      [["+","+",".","+"],[".",".",".","+"],["+","+","+","."]], entrance [1,2] -> 1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Unweighted grid + "fewest steps" -> BFS. The only twist: the entrance doesn't count as an exit
 *    even if it's on the border.
 *
 *  APPROACH 1 · DFS OVER ALL PATHS (tiny)                exponential
 *  APPROACH 2 · BFS (pattern)                            Time O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "BFS from the entrance; the first border cell other than the entrance that I dequeue is the
 *     nearest exit, and its level is the answer."
 *
 *  EDGE CASES   entrance on the border; no exits.
 * ============================================================================
 */

import java.util.*;

public class X02_NearestExit {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int best;
    static int brute(char[][] m, int[] e) { best = Integer.MAX_VALUE; dfs(m, e[0], e[1], 0, e, new boolean[m.length][m[0].length]); return best == Integer.MAX_VALUE ? -1 : best; }
    private static void dfs(char[][] m, int r, int c, int len, int[] e, boolean[][] seen) {
        if (len >= best) return;
        if ((r == 0 || c == 0 || r == m.length - 1 || c == m[0].length - 1) && !(r == e[0] && c == e[1])) { best = len; return; }
        seen[r][c] = true;
        for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < m.length && b >= 0 && b < m[0].length && m[a][b] == '.' && !seen[a][b]) dfs(m, a, b, len + 1, e, seen); }
        seen[r][c] = false;
    }

    static int nearestExit(char[][] maze, int[] entrance) {
        int R = maze.length, C = maze[0].length;
        boolean[][] seen = new boolean[R][C];
        Deque<int[]> q = new ArrayDeque<>(); q.add(entrance); seen[entrance[0]][entrance[1]] = true;
        for (int steps = 0; !q.isEmpty(); steps++)
            for (int k = q.size(); k > 0; k--) {
                int[] p = q.poll();
                boolean border = p[0] == 0 || p[1] == 0 || p[0] == R - 1 || p[1] == C - 1;
                if (border && steps > 0) return steps;
                for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && maze[a][b] == '.' && !seen[a][b]) { seen[a][b] = true; q.add(new int[]{a, b}); } }
            }
        return -1;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("example 1", 1, nearestExit(grid("++.+", "...+", "+++."), new int[]{1, 2}));
        check("example 2", 2, nearestExit(grid("+++", "...", "+++"), new int[]{1, 0}));
        check("example 3", -1, nearestExit(grid(".+"), new int[]{0, 0}));
        Random r = new Random(352);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            String[] rows = new String[R]; for (int i = 0; i < R; i++) rows[i] = randString(r, C, "..+");
            int er = r.nextInt(R), ec = r.nextInt(C);
            char[][] g = grid(rows); g[er][ec] = '.';
            same("random", brute(g, new int[]{er, ec}), nearestExit(g, new int[]{er, ec}));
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
