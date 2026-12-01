/*
 * ============================================================================
 *  MEDIUM 01 : KNIGHT PROBABILITY IN CHESSBOARD               LeetCode #688
 *  https://leetcode.com/problems/knight-probability-in-chessboard/
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java M01_KnightProbability.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n board (n <= 25). A knight at (row, col) makes exactly k (<= 100) moves, each uniformly among its
 *    8 moves (even ones that leave the board; once off, it stays off). Probability it's still on the board.
 *      n 3, k 2, (0,0) -> 0.0625        n 1, k 0, (0,0) -> 1.0
 *
 *  HOW TO THINK ABOUT IT
 *    Forward DP: P[r][c] = probability of standing on (r, c) after t moves. Each step every cell sends
 *    P/8 to each on-board knight move (mass that falls off is simply lost). After k steps sum everything.
 *
 *  APPROACH 1 · ENUMERATE ALL 8^k MOVE SEQUENCES         Time O(8^k)
 *  APPROACH 2 · FORWARD DP ON THE BOARD (best)           Time O(k · n^2 · 8)  Space O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I keep a probability grid. Each move spreads every cell's probability evenly to its 8 targets,
 *     dropping whatever lands off the board. After k rounds the grid's total is the answer."
 *
 *  EDGE CASES   k = 0 -> 1; n < 3 (every move leaves the board).
 * ============================================================================
 */

import java.util.*;

public class M01_KnightProbability {

    static final int[][] MOVES = {{1, 2}, {2, 1}, {-1, 2}, {-2, 1}, {1, -2}, {2, -1}, {-1, -2}, {-2, -1}};

    static double enumerate(int n, int k, int r, int c) {
        if (r < 0 || c < 0 || r >= n || c >= n) return 0;
        if (k == 0) return 1;
        double p = 0; for (int[] m : MOVES) p += enumerate(n, k - 1, r + m[0], c + m[1]) / 8; return p;
    }

    static double knightProbability(int n, int k, int row, int column) {
        double[][] P = new double[n][n]; P[row][column] = 1;
        for (int step = 0; step < k; step++) {
            double[][] Q = new double[n][n];
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                if (P[r][c] == 0) continue;
                for (int[] m : MOVES) { int nr = r + m[0], nc = c + m[1]; if (nr >= 0 && nc >= 0 && nr < n && nc < n) Q[nr][nc] += P[r][c] / 8; }
            }
            P = Q;
        }
        double total = 0; for (double[] row2 : P) for (double x : row2) total += x; return total;
    }

    public static void main(String[] args) {
        check("example 1", 0.0625, knightProbability(3, 2, 0, 0));
        check("example 2", 1.0, knightProbability(1, 0, 0, 0));
        Random r = new Random(538);
        for (int t = 0; t < 200; t++) { int n = 1 + r.nextInt(6), k = r.nextInt(5), row = r.nextInt(n), col = r.nextInt(n); same("random", true, Math.abs(enumerate(n, k, row, col) - knightProbability(n, k, row, col)) < 1e-9); }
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
