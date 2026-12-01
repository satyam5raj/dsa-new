/*
 * ============================================================================
 *  MEDIUM 02 : ZIGZAG CONVERSION                              LeetCode #6
 *  https://leetcode.com/problems/zigzag-conversion/
 *  Stage 1 · Pattern 03 · String Manipulation
 *  Run:  java M02_ZigzagConversion.java
 * ============================================================================
 *
 *  PROBLEM
 *    Write s in a zigzag on numRows rows, then read row by row.
 *      s = "PAYPALISHIRING", numRows = 3
 *
 *        P   A   H   N
 *        A P L S I I G        ->  "PAHNAPLSIIGYIR"
 *        Y   I   R
 *
 *  HOW TO THINK ABOUT IT
 *    Characters go down rows 0,1,2 then back up 1, then down again:
 *      row sequence:  0 1 2 1 0 1 2 1 0 ...      (period = 2*numRows - 2)
 *    So: append each char to its row's bucket, bouncing the row index.
 *    Or do pure index math: in a cycle of length k = 2*numRows - 2, row r gets
 *    positions j + r and (for middle rows) j + k - r.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: actually draw it in a 2D char grid, then read rows (lots of
 *       empty cells).
 *    2. Row buckets: numRows StringBuilders, a row pointer that bounces.
 *    3. Index math: write the cycle formula; no buckets at all.
 *
 *  APPROACH 1 · BRUTE FORCE — 2D grid simulation          Time O(rows * n)  Space O(rows * n)
 *  APPROACH 2 · ROW BUCKETS (best to explain)             Time O(n)         Space O(n)
 *  APPROACH 3 · DIRECT INDEX MATH                         Time O(n)         Space O(n) output only
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The grid wastes cells on spaces. Buckets keep only real characters;
 *    index math jumps straight to the characters of each row.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Grid:    "Draw the zigzag in a rows × n grid and read it row by row:
 *              correct but mostly empty."
 *    Buckets: "Keep one StringBuilder per row and a direction flag. Each char goes
 *              to the current row; I flip direction at the top and bottom rows.
 *              Then concatenate rows. O(n)."
 *    Math:    "The pattern repeats every 2·rows−2 characters. Row r takes index
 *              j+r from each cycle, and middle rows also take j+cycle−r."
 *
 *  EDGE CASES   numRows = 1 (cycle length 0!) or numRows >= s.length() -> s itself.
 * ============================================================================
 */

import java.util.*;

public class M02_ZigzagConversion {

    // APPROACH 1: real 2D grid
    static String convertGrid(String s, int numRows) {
        if (numRows == 1) return s;
        char[][] g = new char[numRows][s.length()];
        int r = 0, c = 0;
        boolean down = true;
        for (char ch : s.toCharArray()) {
            g[r][c] = ch;
            if (down) { if (r == numRows - 1) { down = false; r--; c++; } else r++; }
            else { if (r == 0) { down = true; r++; } else { r--; c++; } }
        }
        StringBuilder sb = new StringBuilder();
        for (char[] row : g) for (char ch : row) if (ch != 0) sb.append(ch);
        return sb.toString();
    }

    // APPROACH 2: one StringBuilder per row
    static String convert(String s, int numRows) {
        if (numRows == 1 || numRows >= s.length()) return s;
        StringBuilder[] rows = new StringBuilder[numRows];
        for (int i = 0; i < numRows; i++) rows[i] = new StringBuilder();
        int row = 0, step = 1;
        for (char ch : s.toCharArray()) {
            rows[row].append(ch);
            if (row == 0) step = 1;                     // bounce at the top
            else if (row == numRows - 1) step = -1;     // bounce at the bottom
            row += step;
        }
        StringBuilder out = new StringBuilder();
        for (StringBuilder sb : rows) out.append(sb);
        return out.toString();
    }

    // APPROACH 3: index math, row by row
    static String convertMath(String s, int numRows) {
        if (numRows == 1) return s;
        int n = s.length(), cycle = 2 * numRows - 2;
        StringBuilder out = new StringBuilder();
        for (int r = 0; r < numRows; r++)
            for (int j = 0; j + r < n; j += cycle) {
                out.append(s.charAt(j + r));                                   // the "down" char
                if (r != 0 && r != numRows - 1 && j + cycle - r < n) out.append(s.charAt(j + cycle - r)); // the "up" char
            }
        return out.toString();
    }

    public static void main(String[] args) {
        check("PAYPALISHIRING, 3", "PAHNAPLSIIGYIR", convert("PAYPALISHIRING", 3));
        check("PAYPALISHIRING, 4", "PINALSIGYAHRPI", convert("PAYPALISHIRING", 4));
        check("A, 1", "A", convert("A", 1));
        check("math version, 4", "PINALSIGYAHRPI", convertMath("PAYPALISHIRING", 4));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            String s = randString(r, 1 + r.nextInt(15), "abcdefgh");
            int rows = 1 + r.nextInt(6);
            String want = convertGrid(s, rows);
            same("buckets " + s + "," + rows, want, convert(s, rows));
            same("math " + s + "," + rows, want, convertMath(s, rows));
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
