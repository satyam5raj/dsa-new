/*
 * ============================================================================
 *  MEDIUM 02 : VALID SUDOKU                                   LeetCode #36
 *  https://leetcode.com/problems/valid-sudoku/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java M02_ValidSudoku.java
 * ============================================================================
 *
 *  PROBLEM
 *    A 9x9 board with digits '1'-'9' and '.' for empty. Valid if no digit
 *    repeats in any row, any column, or any 3x3 box. (It need not be solvable.)
 *
 *  HOW TO THINK ABOUT IT
 *    Each filled cell belongs to exactly 3 "units": its row r, its column c,
 *    and its box  b = (r/3)*3 + c/3:
 *
 *        c: 0 1 2 | 3 4 5 | 6 7 8
 *           box 0 | box 1 | box 2      r = 0..2
 *           box 3 | box 4 | box 5      r = 3..5
 *           box 6 | box 7 | box 8      r = 6..8
 *
 *    One pass: for each digit, check & record it in its row set, column set
 *    and box set. Any repeat -> invalid.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: three separate passes (rows, columns, boxes), each with a fresh set.
 *    2. One pass with 27 sets (or one set of strings like "5 in row 3").
 *    3. Bitmasks: an int per unit, bit d set when digit d was seen.
 *
 *  APPROACH 1 · BRUTE FORCE — check each unit type separately   Time O(81·3)  Space O(9)
 *  APPROACH 2 · ONE PASS, 27 HASHSETS                          Time O(81)    Space O(81)
 *  APPROACH 3 · ONE PASS, BITMASKS (best constant factor)      Time O(81)    Space O(27 ints)
 *  (The board is fixed-size, so all are O(1) in Big-O; the difference is
 *   passes and allocations — say that, it shows you understand Big-O.)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    One pass reads each cell once instead of three times, and bitmasks replace
 *    hashing with a single AND/OR per check.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check all rows, then all columns, then all boxes, each with a set."
 *    Sets:  "In one pass, every digit goes into its row set, column set and box set,
 *            where box = (r/3)*3 + c/3. A failed add means a duplicate."
 *    Bits:  "Same idea with 9-bit masks per unit: (mask >> d) & 1 tells me if d was
 *            seen. No allocations."
 *
 *  EDGE CASES   an empty board is valid; duplicate only inside a box.
 * ============================================================================
 */

import java.util.*;

public class M02_ValidSudoku {

    // APPROACH 1: rows, then columns, then boxes
    static boolean isValidBrute(char[][] b) {
        for (int i = 0; i < 9; i++) {
            Set<Character> row = new HashSet<>(), col = new HashSet<>(), box = new HashSet<>();
            for (int j = 0; j < 9; j++) {
                char rc = b[i][j], cc = b[j][i], bc = b[3 * (i / 3) + j / 3][3 * (i % 3) + j % 3];
                if (rc != '.' && !row.add(rc)) return false;
                if (cc != '.' && !col.add(cc)) return false;
                if (bc != '.' && !box.add(bc)) return false;
            }
        }
        return true;
    }

    // APPROACH 2: one pass, one HashSet of descriptive strings
    static boolean isValidSets(char[][] b) {
        Set<String> seen = new HashSet<>();
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                char d = b[r][c];
                if (d == '.') continue;
                if (!seen.add(d + " in row " + r) || !seen.add(d + " in col " + c)
                        || !seen.add(d + " in box " + (r / 3 * 3 + c / 3))) return false;
            }
        return true;
    }

    // APPROACH 3: one pass, bitmasks
    static boolean isValidSudoku(char[][] b) {
        int[] rows = new int[9], cols = new int[9], boxes = new int[9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] == '.') continue;
                int bit = 1 << (b[r][c] - '1'), box = r / 3 * 3 + c / 3;
                if ((rows[r] & bit) != 0 || (cols[c] & bit) != 0 || (boxes[box] & bit) != 0) return false;
                rows[r] |= bit; cols[c] |= bit; boxes[box] |= bit;
            }
        return true;
    }

    static char[][] parse(String... rows) { char[][] g = new char[9][]; for (int i = 0; i < 9; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        char[][] valid = parse("53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1", "7...2...6", ".6....28.", "...419..5", "....8..79");
        char[][] invalid = parse("83..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1", "7...2...6", ".6....28.", "...419..5", "....8..79");
        check("LeetCode valid board", true, isValidSudoku(valid));
        check("LeetCode invalid board (8 twice in col 0 / box 0)", false, isValidSudoku(invalid));
        check("empty board", true, isValidSudoku(parse(".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........", ".........")));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            char[][] g = new char[9][9];
            for (char[] row : g) Arrays.fill(row, '.');
            int k = r.nextInt(14);
            for (int i = 0; i < k; i++) g[r.nextInt(9)][r.nextInt(9)] = (char) ('1' + r.nextInt(9));
            boolean want = isValidBrute(g);
            same("sets #" + t, want, isValidSets(g));
            same("bits #" + t, want, isValidSudoku(g));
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
