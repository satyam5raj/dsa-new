/*
 * ============================================================================
 *  HARD 02 : SUDOKU SOLVER                                    LeetCode #37
 *  https://leetcode.com/problems/sudoku-solver/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java H02_SudokuSolver.java
 * ============================================================================
 *
 *  PROBLEM
 *    Fill the empty cells ('.') so every row, column and 3x3 box contains 1-9 exactly
 *    once. Exactly one solution exists; modify the board in place.
 *
 *  HOW TO THINK ABOUT IT
 *    Backtracking: pick an empty cell, try each digit that doesn't conflict, recurse,
 *    undo on failure.
 *
 *    Two big improvements:
 *      1. O(1) conflict checks: rows[r], cols[c], boxes[b] are 9-bit masks of digits
 *         already used; candidates = ~(rows|cols|boxes) & 0x1FF.
 *      2. MOST CONSTRAINED CELL FIRST (MRV): always fill the empty cell with the FEWEST
 *         candidates. A cell with 1 candidate is forced; a cell with 0 means backtrack
 *         now. This shrinks the search tree dramatically.
 *
 *      row 0: 5 3 . . 7 . . . .   cell (0,2): row uses {3,5,7}, col uses {8}, box uses
 *                                  {3,5,6,8,9} -> candidates {1,2,4}
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute backtracking: cells in reading order, check row/col/box by scanning
 *       (O(27) per check).
 *    2. Bitmask candidates (O(1) checks).
 *    3. MRV ordering on top.
 *
 *  APPROACH 1 · BACKTRACKING, SCAN TO CHECK               Time exponential, 27 ops/check
 *  APPROACH 2 · BITMASK CANDIDATES + MRV (best)           Time exponential worst, tiny in practice
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Bitmasks make each check one AND; MRV picks forced moves first and detects dead
 *    ends (0 candidates) at the top of a branch instead of deep inside it.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Go cell by cell; for an empty cell try 1–9, checking row, column and box by scanning;
 *            recurse; undo if the rest fails."
 *    Best:  "Keep a bitmask of used digits per row, column and box. At each step choose the empty
 *            cell with the fewest candidates (popcount of the free mask); if it's zero, backtrack.
 *            Try each candidate bit, update the three masks, recurse, undo."
 *
 *  EDGE CASES   board already full; puzzles requiring deep backtracking.
 * ============================================================================
 */

import java.util.*;

public class H02_SudokuSolver {

    // APPROACH 1: plain backtracking in reading order with scanning checks
    static boolean solveBrute(char[][] b) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] != '.') continue;
                for (char d = '1'; d <= '9'; d++)
                    if (ok(b, r, c, d)) {
                        b[r][c] = d;
                        if (solveBrute(b)) return true;
                        b[r][c] = '.';
                    }
                return false;                                       // no digit fits here
            }
        return true;                                                // no empty cell left
    }
    static boolean ok(char[][] b, int r, int c, char d) {
        for (int i = 0; i < 9; i++)
            if (b[r][i] == d || b[i][c] == d || b[3 * (r / 3) + i / 3][3 * (c / 3) + i % 3] == d) return false;
        return true;
    }

    // APPROACH 2: bitmasks + most constrained cell first
    static int[] rows, cols, boxes;
    static void solveSudoku(char[][] b) {
        rows = new int[9]; cols = new int[9]; boxes = new int[9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (b[r][c] != '.') toggle(r, c, b[r][c] - '1');
        mrv(b);
    }
    static void toggle(int r, int c, int d) { int bit = 1 << d; rows[r] ^= bit; cols[c] ^= bit; boxes[r / 3 * 3 + c / 3] ^= bit; }
    private static boolean mrv(char[][] b) {
        int bestR = -1, bestC = -1, bestMask = 0, bestCount = 10;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] != '.') continue;
                int mask = ~(rows[r] | cols[c] | boxes[r / 3 * 3 + c / 3]) & 0x1FF;
                int cnt = Integer.bitCount(mask);
                if (cnt < bestCount) { bestCount = cnt; bestR = r; bestC = c; bestMask = mask; }
            }
        if (bestR < 0) return true;                                  // solved
        while (bestMask != 0) {                                      // 0 candidates -> loop skipped -> false
            int bit = bestMask & -bestMask;
            bestMask -= bit;
            int d = Integer.numberOfTrailingZeros(bit);
            b[bestR][bestC] = (char) ('1' + d);
            toggle(bestR, bestC, d);
            if (mrv(b)) return true;
            toggle(bestR, bestC, d);
            b[bestR][bestC] = '.';
        }
        return false;
    }

    static boolean validSolved(char[][] b) {
        for (int i = 0; i < 9; i++) {
            Set<Character> r = new HashSet<>(), c = new HashSet<>(), x = new HashSet<>();
            for (int j = 0; j < 9; j++) {
                if (b[i][j] == '.' || !r.add(b[i][j]) || !c.add(b[j][i]) || !x.add(b[3 * (i / 3) + j / 3][3 * (i % 3) + j % 3])) return false;
            }
        }
        return true;
    }
    static char[][] grid(String... rows) { char[][] g = new char[9][]; for (int i = 0; i < 9; i++) g[i] = rows[i].toCharArray(); return g; }
    static char[][] copy(char[][] g) { char[][] c = new char[9][]; for (int i = 0; i < 9; i++) c[i] = g[i].clone(); return c; }

    public static void main(String[] args) {
        String[] lc = {"53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1", "7...2...6", ".6....28.", "...419..5", "....8..79"};
        char[][] a = grid(lc), b = grid(lc);
        solveBrute(a); solveSudoku(b);
        check("LeetCode puzzle solved", true, validSolved(b));
        check("matches brute force", Arrays.deepToString(a), Arrays.deepToString(b));
        check("first row", "534678912", new String(b[0]));
        // random puzzles: blank cells of a solved grid (a valid solution always exists)
        Random r = new Random(6);
        for (int t = 0; t < 40; t++) {
            char[][] solved = copy(b);
            int[] perm = {0, 1, 2, 3, 4, 5, 6, 7, 8};               // relabel digits for variety
            for (int i = 8; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            for (char[] row : solved) for (int c = 0; c < 9; c++) row[c] = (char) ('1' + perm[row[c] - '1']);
            char[][] puzzle = copy(solved);
            for (int k = 0; k < 40 + r.nextInt(15); k++) puzzle[r.nextInt(9)][r.nextInt(9)] = '.';
            char[][] p1 = copy(puzzle), p2 = copy(puzzle);
            solveBrute(p1); solveSudoku(p2);
            same("valid #" + t, true, validSolved(p2));
            boolean keepsGivens = true;
            for (int i = 0; i < 9; i++) for (int j = 0; j < 9; j++) if (puzzle[i][j] != '.' && puzzle[i][j] != p2[i][j]) keepsGivens = false;
            same("keeps givens #" + t, true, keepsGivens);
            same("brute also valid #" + t, true, validSolved(p1));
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
