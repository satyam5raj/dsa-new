/*
 * ============================================================================
 *  HARD 01 : N-QUEENS                                         LeetCode #51
 *  https://leetcode.com/problems/n-queens/
 *  Stage 4 · Pattern 38 · Backtracking with Constraints
 *  Run:  java H01_NQueens.java
 * ============================================================================
 *
 *  PROBLEM
 *    Place n queens on an n x n board so no two attack each other. Return all boards.
 *      n=4 -> [[".Q..","...Q","Q...","..Q."], ["..Q.","Q...","...Q",".Q.."]]
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly one queen per row -> choose a column for row 0, then row 1, ...
 *    A square (r, c) is attacked if its column, its "\" diagonal (r - c) or its "/"
 *    anti-diagonal (r + c) already holds a queen. Keep three boolean arrays so the
 *    check is O(1):
 *
 *       r-c is constant along \     r+c is constant along /
 *         0 -1 -2 -3                  0 1 2 3
 *         1  0 -1 -2                  1 2 3 4
 *
 *    Bitmask version: cols / diag / anti as int masks; available = ~(cols|d|a) & full;
 *    shift the diagonal masks by one each row.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every permutation of columns (one per row, distinct columns), check the
 *       diagonals at the end -> O(n · n!).
 *    2. Backtracking row by row with O(1) column/diagonal checks.
 *    3. Bitmasks for the sets (fastest constant).
 *
 *  APPROACH 1 · BRUTE FORCE — all column permutations      Time O(n^2 · n!)
 *  APPROACH 2 · BACKTRACKING WITH BOOLEAN SETS (best)      Time O(n!) worst, heavily pruned  Space O(n)
 *  APPROACH 3 · BACKTRACKING WITH BITMASKS                 same, smaller constant
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Conflicts are detected when the queen is PLACED, so a bad row-2 placement doesn't
 *    spawn (n-2)! doomed completions. n=8: 40320 permutations vs ~2000 nodes visited.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "One queen per row and distinct columns is a permutation; test each permutation's
 *            diagonals."
 *    Back:  "Place row by row. A column is allowed if col[c], diag[r−c+n−1] and anti[r+c] are all
 *            free. Mark, recurse, unmark. Record a board when all rows are filled."
 *    Bits:  "Same idea with three integers as sets; free positions = ~(cols | diag | anti) within
 *            n bits; take the lowest set bit each time."
 *
 *  EDGE CASES   n = 1 -> [["Q"]]; n = 2 or 3 -> [].
 * ============================================================================
 */

import java.util.*;

public class H01_NQueens {

    static List<List<String>> solveBrute(int n) {
        List<List<String>> res = new ArrayList<>();
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        perm(p, 0, res);
        return canon(res);
    }
    private static void perm(int[] p, int i, List<List<String>> res) {
        if (i == p.length) {
            for (int a = 0; a < p.length; a++)
                for (int b = a + 1; b < p.length; b++) if (Math.abs(p[a] - p[b]) == b - a) return;   // diagonal clash
            res.add(board(p));
            return;
        }
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; perm(p, i + 1, res); t = p[i]; p[i] = p[j]; p[j] = t; }
    }

    static List<List<String>> solveNQueens(int n) {
        List<List<String>> res = new ArrayList<>();
        place(n, 0, new int[n], new boolean[n], new boolean[2 * n], new boolean[2 * n], res);
        return canon(res);
    }
    private static void place(int n, int r, int[] cols, boolean[] col, boolean[] diag, boolean[] anti, List<List<String>> res) {
        if (r == n) { res.add(board(cols)); return; }
        for (int c = 0; c < n; c++) {
            if (col[c] || diag[r - c + n] || anti[r + c]) continue;          // attacked: prune
            col[c] = diag[r - c + n] = anti[r + c] = true;
            cols[r] = c;
            place(n, r + 1, cols, col, diag, anti, res);
            col[c] = diag[r - c + n] = anti[r + c] = false;
        }
    }

    static int countBits(int n) { return bits(n, 0, 0, 0, 0); }
    private static int bits(int n, int row, int cols, int d, int a) {
        if (row == n) return 1;
        int full = (1 << n) - 1, free = ~(cols | d | a) & full, count = 0;
        while (free != 0) {
            int bit = free & -free;                                          // lowest free column
            free -= bit;
            count += bits(n, row + 1, cols | bit, (d | bit) << 1 & full, (a | bit) >> 1);
        }
        return count;
    }

    static List<String> board(int[] cols) {
        List<String> b = new ArrayList<>();
        for (int c : cols) { char[] row = new char[cols.length]; Arrays.fill(row, '.'); row[c] = 'Q'; b.add(new String(row)); }
        return b;
    }
    static List<List<String>> canon(List<List<String>> x) { List<List<String>> c = new ArrayList<>(x); c.sort(Comparator.comparing(Object::toString)); return c; }

    public static void main(String[] args) {
        check("n=4", canon(List.of(List.of(".Q..", "...Q", "Q...", "..Q."), List.of("..Q.", "Q...", "...Q", ".Q.."))), solveNQueens(4));
        check("n=1", List.of(List.of("Q")), solveNQueens(1));
        check("n=8 count", 92, solveNQueens(8).size());
        check("bitmask n=12 count", 14200, countBits(12));
        for (int n = 1; n <= 8; n++) {
            List<List<String>> want = solveBrute(n);
            same("backtracking n=" + n, want, solveNQueens(n));
            same("bitmask count n=" + n, want.size(), countBits(n));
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
