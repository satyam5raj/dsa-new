/*
 * ============================================================================
 *  MIXED 01 : MINIMUM MOVES TO SPREAD STONES OVER GRID        LeetCode #2850
 *  https://leetcode.com/problems/minimum-moves-to-spread-stones-over-grid/
 *  Stage 4 · Mixed Test   ->  PATTERN: Permutations of an assignment (bitmask DP better)
 *  Run:  java X01_MinMovesSpreadStones.java
 * ============================================================================
 *
 *  PROBLEM
 *    A 3x3 grid holds exactly 9 stones (cells may hold several). One move shifts one
 *    stone to an adjacent cell. Minimum moves so every cell has exactly one stone.
 *      [[1,1,0],[1,1,1],[1,2,1]] -> 3        [[1,3,0],[1,0,0],[1,0,3]] -> 4
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Tiny fixed board, "minimum total moves" = each surplus stone travels to one empty
 *    cell, cost = Manhattan distance (stones never block each other). So it's choosing
 *    the best MATCHING between surplus stones and empty cells -> try every permutation.
 *
 *  HOW TO THINK ABOUT IT
 *      sources (one entry per extra stone):  (2,1)            [cell with 2 has 1 extra]
 *      sinks   (empty cells):                (0,2)
 *      cost = |2-0| + |1-2| = 3
 *
 *    Example 2: sources (0,1),(0,1),(2,2),(2,2) ; sinks (0,2),(1,1),(1,2),(2,1)
 *    try all 4! orders of the sinks -> best total 4.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. BFS over whole-grid states, one stone move per edge: correct but big state space.
 *    2. Reduce to assignment: permutations of the sinks (≤ 8! = 40320).
 *    3. Bitmask DP: dp[mask] = best cost assigning the first popcount(mask) sources to the
 *       sinks in mask -> O(k · 2^k).
 *
 *  APPROACH 1 · BFS OVER GRID STATES                     Time O(states · 24)  (~24k states)
 *  APPROACH 2 · PERMUTATIONS OF SINKS (pattern)          Time O(k! · k)
 *  APPROACH 3 · BITMASK DP ASSIGNMENT (best)             Time O(k · 2^k)   k ≤ 8
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS:   "Each grid configuration is a node; moving a stone is an edge; BFS gives min moves."
 *    Perm:  "Moves don't interact, so the answer is a min-cost matching of extra stones to empty
 *            cells with Manhattan cost. With ≤ 8 of each I permute the sinks and take the best."
 *    DP:    "Process sources in order; the mask says which sinks are taken. dp[mask | bit] =
 *            min(dp[mask] + dist(source #popcount(mask), sink bit))."
 *
 *  EDGE CASES   already one per cell -> 0; all 9 stones in one cell.
 * ============================================================================
 */

import java.util.*;

public class X01_MinMovesSpreadStones {

    static int bfs(int[][] grid) {
        int[] start = new int[9];
        for (int i = 0; i < 9; i++) start[i] = grid[i / 3][i % 3];
        String goal = "111111111";
        Map<String, Integer> dist = new HashMap<>();
        Deque<int[]> q = new ArrayDeque<>();
        dist.put(key(start), 0);
        q.add(start);
        while (!q.isEmpty()) {
            int[] s = q.poll();
            String k = key(s);
            int d = dist.get(k);
            if (k.equals(goal)) return d;
            for (int c = 0; c < 9; c++) {
                if (s[c] <= 1) continue;                            // only move surplus stones
                int r = c / 3, col = c % 3;
                int[][] nb = {{r - 1, col}, {r + 1, col}, {r, col - 1}, {r, col + 1}};
                for (int[] p : nb) {
                    if (p[0] < 0 || p[0] > 2 || p[1] < 0 || p[1] > 2) continue;
                    int[] t = s.clone(); t[c]--; t[p[0] * 3 + p[1]]++;
                    String tk = key(t);
                    if (!dist.containsKey(tk)) { dist.put(tk, d + 1); q.add(t); }
                }
            }
        }
        return -1;
    }
    static String key(int[] s) { StringBuilder sb = new StringBuilder(); for (int x : s) sb.append(x); return sb.toString(); }

    static List<int[]> sources(int[][] g) { List<int[]> l = new ArrayList<>(); for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) for (int k = 1; k < g[r][c]; k++) l.add(new int[]{r, c}); return l; }
    static List<int[]> sinks(int[][] g) { List<int[]> l = new ArrayList<>(); for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) if (g[r][c] == 0) l.add(new int[]{r, c}); return l; }
    static int dist(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); }

    static int minimumMovesPerm(int[][] grid) {
        List<int[]> src = sources(grid), dst = sinks(grid);
        return perm(src, dst, 0, new boolean[dst.size()]);
    }
    private static int perm(List<int[]> src, List<int[]> dst, int i, boolean[] used) {
        if (i == src.size()) return 0;
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < dst.size(); j++) {
            if (used[j]) continue;
            used[j] = true;
            best = Math.min(best, dist(src.get(i), dst.get(j)) + perm(src, dst, i + 1, used));
            used[j] = false;
        }
        return best;
    }

    static int minimumMoves(int[][] grid) {
        List<int[]> src = sources(grid), dst = sinks(grid);
        int k = src.size();
        int[] dp = new int[1 << k];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << k); mask++) {
            if (dp[mask] == Integer.MAX_VALUE) continue;
            int i = Integer.bitCount(mask);                         // next source to place
            if (i == k) continue;
            for (int j = 0; j < k; j++)
                if ((mask >> j & 1) == 0)
                    dp[mask | 1 << j] = Math.min(dp[mask | 1 << j], dp[mask] + dist(src.get(i), dst.get(j)));
        }
        return dp[(1 << k) - 1];
    }

    public static void main(String[] args) {
        check("example 1", 3, minimumMoves(new int[][]{{1, 1, 0}, {1, 1, 1}, {1, 2, 1}}));
        check("example 2", 4, minimumMoves(new int[][]{{1, 3, 0}, {1, 0, 0}, {1, 0, 3}}));
        check("bfs example 2", 4, bfs(new int[][]{{1, 3, 0}, {1, 0, 0}, {1, 0, 3}}));
        Random r = new Random(16);
        for (int t = 0; t < 150; t++) {
            int[][] g = new int[3][3];
            for (int s = 0; s < 9; s++) g[r.nextInt(3)][r.nextInt(3)]++;
            int want = bfs(g);
            same("perm #" + t, want, minimumMovesPerm(g));
            same("dp #" + t, want, minimumMoves(g));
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
