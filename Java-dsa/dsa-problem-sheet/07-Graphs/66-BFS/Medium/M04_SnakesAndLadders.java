/*
 * ============================================================================
 *  MEDIUM 04 : SNAKES AND LADDERS                             LeetCode #909
 *  https://leetcode.com/problems/snakes-and-ladders/
 *  Stage 7 · Pattern 66 · BFS
 *  Run:  java M04_SnakesAndLadders.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n board numbered 1..n² in a BOUSTROPHEDON way from the bottom-left (rows alternate
 *    direction). From square s you roll 1..6 to s+1..s+6; if that square has board value != -1
 *    you MUST move to that value (snake/ladder; only one jump per roll). Min rolls to reach n²,
 *    or -1.
 *      [[-1,-1,-1,-1,-1,-1],[-1,-1,-1,-1,-1,-1],[-1,-1,-1,-1,-1,-1],[-1,35,-1,-1,13,-1],
 *       [-1,-1,-1,-1,-1,-1],[-1,15,-1,-1,-1,-1]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Nodes = squares 1..n², each with up to 6 edges (after applying a snake/ladder at the
 *    landing square). Every roll costs 1 -> BFS from 1.
 *    The only tricky part is square -> (row, col):
 *        q = (s - 1) / n, rem = (s - 1) % n
 *        row = n - 1 - q
 *        col = q even ? rem : n - 1 - rem
 *
 *  APPROACH 1 · DFS / ITERATIVE DEEPENING ON ROLLS (tiny boards)   exponential
 *  APPROACH 2 · BFS OVER SQUARES (best)                             Time O(n^2 · 6)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    BFS: "Squares are nodes; from s the six rolls lead to s+1..s+6, redirected by a snake or ladder
 *          if present. BFS from square 1 gives the fewest rolls. A helper converts a square number
 *          to grid coordinates, flipping direction on alternate rows."
 *    Bellman-style alternative: "Relax dist over all squares repeatedly until stable — O(n^4)."
 *
 *  EDGE CASES   a ladder at the final roll; snakes/ladders that chain are NOT followed twice.
 * ============================================================================
 */

import java.util.*;

public class M04_SnakesAndLadders {

    static int[] cell(int s, int n) { int q = (s - 1) / n, rem = (s - 1) % n; return new int[]{n - 1 - q, q % 2 == 0 ? rem : n - 1 - rem}; }
    static int dest(int[][] b, int s) { int[] p = cell(s, b.length); return b[p[0]][p[1]] == -1 ? s : b[p[0]][p[1]]; }

    static int relaxation(int[][] board) {                         // Bellman-Ford-like reference
        int N = board.length * board.length;
        int[] dist = new int[N + 1]; Arrays.fill(dist, Integer.MAX_VALUE); dist[1] = 0;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int s = 1; s <= N; s++) {
                if (dist[s] == Integer.MAX_VALUE) continue;
                for (int k = 1; k <= 6 && s + k <= N; k++) { int t = dest(board, s + k); if (dist[s] + 1 < dist[t]) { dist[t] = dist[s] + 1; changed = true; } }
            }
        }
        return dist[N] == Integer.MAX_VALUE ? -1 : dist[N];
    }

    static int snakesAndLadders(int[][] board) {
        int N = board.length * board.length;
        int[] dist = new int[N + 1]; Arrays.fill(dist, -1); dist[1] = 0;
        Deque<Integer> q = new ArrayDeque<>(List.of(1));
        while (!q.isEmpty()) {
            int s = q.poll();
            if (s == N) return dist[s];
            for (int k = 1; k <= 6 && s + k <= N; k++) {
                int t = dest(board, s + k);
                if (dist[t] < 0) { dist[t] = dist[s] + 1; q.add(t); }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[][] ex = {{-1, -1, -1, -1, -1, -1}, {-1, -1, -1, -1, -1, -1}, {-1, -1, -1, -1, -1, -1}, {-1, 35, -1, -1, 13, -1}, {-1, -1, -1, -1, -1, -1}, {-1, 15, -1, -1, -1, -1}};
        check("example 1", 4, snakesAndLadders(ex));
        check("example 2", 1, snakesAndLadders(new int[][]{{-1, -1}, {-1, 3}}));
        Random r = new Random(256);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(5), N = n * n;
            int[][] b = new int[n][n];
            for (int[] row : b) Arrays.fill(row, -1);
            for (int k = r.nextInt(N / 2 + 1); k > 0; k--) {
                int s = 2 + r.nextInt(N - 2), to = 1 + r.nextInt(N);   // never on square 1 or N
                if (to == s) continue;
                int[] p = cell(s, n); b[p[0]][p[1]] = to;
            }
            same("random", relaxation(b), snakesAndLadders(b));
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
