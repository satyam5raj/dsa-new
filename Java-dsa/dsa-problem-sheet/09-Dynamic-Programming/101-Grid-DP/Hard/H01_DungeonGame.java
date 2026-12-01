/*
 * ============================================================================
 *  HARD 01 : DUNGEON GAME                                     LeetCode #174
 *  https://leetcode.com/problems/dungeon-game/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java H01_DungeonGame.java
 * ============================================================================
 *
 *  PROBLEM
 *    The knight starts top-left and moves right/down to the princess at bottom-right. Each cell adds its
 *    value to HP (negative = damage). HP must stay >= 1 at all times (including after the first and last
 *    cells). Minimum initial HP.
 *      [[-2,-3,3],[-5,-10,1],[10,30,-5]] -> 7 (RIGHT, RIGHT, DOWN, DOWN)        [[0]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Forward DP fails: at a cell you'd need to know BOTH the HP so far and the lowest point so far, and the
 *    best choice depends on what's ahead (lots of HP now vs. a safer minimum).
 *    Go BACKWARDS: need(r, c) = minimum HP when ENTERING (r, c) to survive to the end.
 *        need(r, c) = max(1, min(need(r+1, c), need(r, c+1)) − dungeon[r][c])
 *        beyond the princess: the knight just needs 1 after her cell -> need = 1 "below/right" of the end.
 *
 *  APPROACH 1 · ENUMERATE ALL PATHS, NEED PER PATH       Time exponential
 *  APPROACH 2 · BINARY SEARCH ON HP + FORWARD max-HP DP  Time O(m·n·log(range))
 *  APPROACH 3 · BACKWARD DP (best)                       Time O(m·n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The requirement at a cell depends on the future, not the past, so I compute from the princess
 *     backwards: what I need entering a cell is what the better next cell needs, minus this cell's value,
 *     but never less than 1."
 *
 *  EDGE CASES   all positive -> 1; huge damage -> large answer (fits in int at LC limits).
 * ============================================================================
 */

import java.util.*;

public class H01_DungeonGame {

    // Brute: over every path, track the running sum and its lowest point L; that path needs max(1, 1 − L).
    static int brute(int[][] d, int r, int c, int sum, int lowest) {
        sum += d[r][c]; lowest = Math.min(lowest, sum);
        if (r == d.length - 1 && c == d[0].length - 1) return Math.max(1, 1 - lowest);
        int best = Integer.MAX_VALUE;
        if (r + 1 < d.length) best = Math.min(best, brute(d, r + 1, c, sum, lowest));
        if (c + 1 < d[0].length) best = Math.min(best, brute(d, r, c + 1, sum, lowest));
        return best;
    }

    static int binarySearch(int[][] d) {
        int lo = 1, hi = 1; for (int[] row : d) for (int x : row) hi += Math.max(0, -x);
        while (lo < hi) { int mid = (lo + hi) >>> 1; if (survives(d, mid)) hi = mid; else lo = mid + 1; }
        return lo;
    }
    private static boolean survives(int[][] d, int start) {                 // max HP reachable at each cell while staying >= 1
        int m = d.length, n = d[0].length; int[][] best = new int[m][n];
        for (int[] row : best) Arrays.fill(row, Integer.MIN_VALUE);
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) {
            int in = r == 0 && c == 0 ? start : Math.max(r > 0 ? best[r - 1][c] : Integer.MIN_VALUE, c > 0 ? best[r][c - 1] : Integer.MIN_VALUE);
            if (in == Integer.MIN_VALUE) continue;
            int hp = in + d[r][c];
            if (hp >= 1) best[r][c] = hp;
        }
        return best[m - 1][n - 1] != Integer.MIN_VALUE;
    }

    static int calculateMinimumHP(int[][] dungeon) {
        int m = dungeon.length, n = dungeon[0].length; int[] need = new int[n + 1];
        Arrays.fill(need, Integer.MAX_VALUE); need[n - 1] = 1;                     // virtual cell right of / below the end
        for (int r = m - 1; r >= 0; r--) {
            for (int c = n - 1; c >= 0; c--) {
                int next = Math.min(need[c], need[c + 1]);                         // need[c] = below, need[c+1] = right
                need[c] = Math.max(1, next - dungeon[r][c]);
            }
        }
        return need[0];
    }

    public static void main(String[] args) {
        check("example 1", 7, calculateMinimumHP(new int[][]{{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}));
        check("example 2", 1, calculateMinimumHP(new int[][]{{0}}));
        Random r = new Random(498);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(5), n = 1 + r.nextInt(5); int[][] d = new int[m][]; for (int i = 0; i < m; i++) d[i] = randArray(r, n, -10, 8);
            int want = brute(d, 0, 0, 0, Integer.MAX_VALUE);
            same("binary search", want, binarySearch(d)); same("backward dp", want, calculateMinimumHP(d));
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
