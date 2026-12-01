/*
 * ============================================================================
 *  MEDIUM 03 : SURROUNDED REGIONS                             LeetCode #130
 *  https://leetcode.com/problems/surrounded-regions/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java M03_SurroundedRegions.java
 * ============================================================================
 *
 *  PROBLEM
 *    Capture every 'O' region that is completely surrounded by 'X' (does not touch the border):
 *    flip it to 'X' in place.
 *      X X X X        X X X X
 *      X O O X   ->   X X X X
 *      X X O X        X X X X
 *      X O X X        X O X X      (bottom 'O' touches the border: kept)
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: for each 'O' region, DFS it and remember whether it touched the border; flip it if
 *    not. Works in O(RC) if each region is explored once, but needs bookkeeping per region.
 *    Reverse thinking: the SAFE cells are exactly those connected to a border 'O'. DFS from
 *    every border 'O', marking them 'S'. Then flip all remaining 'O' -> 'X' and 'S' -> 'O'.
 *
 *  APPROACH 1 · EXPLORE EACH REGION, FLIP IF NO BORDER   Time O(RC)  Space O(RC)
 *  APPROACH 2 · DFS FROM THE BORDER, THEN SWEEP (best)   Time O(RC)  Space O(RC) stack
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Region: "Collect each 'O' region with DFS, note whether any cell is on the border, flip it if not."
 *    Border: "Anything reachable from a border 'O' survives. Mark those from the border inward; every
 *             unmarked 'O' is surrounded and becomes 'X'."
 *
 *  EDGE CASES   1 or 2 rows/columns (everything is border); no 'O'.
 * ============================================================================
 */

import java.util.*;

public class M03_SurroundedRegions {

    static char[][] copy(char[][] g) { char[][] c = new char[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    static void viaRegions(char[][] b) {
        int R = b.length, C = b[0].length;
        boolean[][] seen = new boolean[R][C];
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (b[r][c] != 'O' || seen[r][c]) continue;
            List<int[]> region = new ArrayList<>(); boolean border = false;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c}); seen[r][c] = true;
            while (!st.isEmpty()) {
                int[] p = st.pop(); region.add(p);
                if (p[0] == 0 || p[0] == R - 1 || p[1] == 0 || p[1] == C - 1) border = true;
                int[][] nb = {{p[0] + 1, p[1]}, {p[0] - 1, p[1]}, {p[0], p[1] + 1}, {p[0], p[1] - 1}};
                for (int[] x : nb) if (x[0] >= 0 && x[0] < R && x[1] >= 0 && x[1] < C && b[x[0]][x[1]] == 'O' && !seen[x[0]][x[1]]) { seen[x[0]][x[1]] = true; st.push(x); }
            }
            if (!border) for (int[] p : region) b[p[0]][p[1]] = 'X';
        }
    }

    static void solve(char[][] board) {
        int R = board.length, C = board[0].length;
        for (int r = 0; r < R; r++) { mark(board, r, 0); mark(board, r, C - 1); }
        for (int c = 0; c < C; c++) { mark(board, 0, c); mark(board, R - 1, c); }
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) board[r][c] = board[r][c] == 'S' ? 'O' : 'X';
    }
    private static void mark(char[][] b, int r, int c) {
        if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] != 'O') return;
        b[r][c] = 'S';                                               // safe: connected to the border
        mark(b, r + 1, c); mark(b, r - 1, c); mark(b, r, c + 1); mark(b, r, c - 1);
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        char[][] b = grid("XXXX", "XOOX", "XXOX", "XOXX");
        solve(b);
        check("example 1", Arrays.deepToString(grid("XXXX", "XXXX", "XXXX", "XOXX")), Arrays.deepToString(b));
        char[][] one = grid("X"); solve(one);
        check("example 2", "[[X]]", Arrays.deepToString(one));
        Random r = new Random(246);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(7), C = 1 + r.nextInt(7);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "XO");
            char[][] a1 = grid(rows), a2 = grid(rows);
            viaRegions(a1); solve(a2);
            same("random", Arrays.deepToString(a1), Arrays.deepToString(a2));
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
