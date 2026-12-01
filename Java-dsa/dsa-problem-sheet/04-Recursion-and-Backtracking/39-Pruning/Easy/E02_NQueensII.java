/*
 * ============================================================================
 *  EASY 02 : N-QUEENS II                                      LeetCode #52
 *  https://leetcode.com/problems/n-queens-ii/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java E02_NQueensII.java
 *  (Board-building version: 38-Backtracking-with-Constraints/Hard/H01_NQueens.java)
 * ============================================================================
 *
 *  PROBLEM
 *    Count the ways to place n non-attacking queens on an n x n board (n ≤ 9).
 *      n=4 -> 2      n=1 -> 1      n=8 -> 92
 *
 *  HOW TO THINK ABOUT IT
 *    Three levels of pruning on the same search:
 *      1. Permutations already prune rows+columns (one queen per row, distinct
 *         columns) but check diagonals only at the end.
 *      2. Backtracking checks diagonals WHILE placing -> dead rows stop immediately.
 *      3. SYMMETRY: the board's mirror image (column c -> n-1-c) is also a solution.
 *         Count solutions with the first queen in the left half and double them; for
 *         odd n add the ones with the first queen in the middle column once.
 *
 *         n=4: first queen in col 0 -> 0 solutions, col 1 -> 1 solution
 *              left half = cols {0,1} -> 1, doubled -> 2 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    "Same as N-Queens but I only need a count, so no boards — bitmasks for columns and
 *     diagonals, and mirror symmetry halves the work."
 *
 *  APPROACH 1 · BRUTE FORCE — all n! column permutations   Time O(n^2 · n!)
 *  APPROACH 2 · BACKTRACKING, O(1) CHECKS                  Time O(n!) worst, pruned
 *  APPROACH 3 · BITMASKS + MIRROR SYMMETRY (best)          about half of approach 2's nodes
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Early diagonal checks remove most permutations; symmetry removes half of what's left.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every permutation is a placement with distinct rows and columns; count those whose
 *            diagonals don't clash."
 *    Back:  "Row by row with sets for columns, r−c and r+c; count when all rows are filled."
 *    Sym:   "Every solution's mirror is a different solution unless the first queen is in the
 *            middle column, so I only try the left half of row 0, double it, and add the middle."
 *
 *  EDGE CASES   n = 1 (middle column only); n = 2, 3 -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_NQueensII {

    static int totalBrute(int n) { int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = i; return perm(p, 0); }
    private static int perm(int[] p, int i) {
        if (i == p.length) {
            for (int a = 0; a < p.length; a++) for (int b = a + 1; b < p.length; b++) if (Math.abs(p[a] - p[b]) == b - a) return 0;
            return 1;
        }
        int cnt = 0;
        for (int j = i; j < p.length; j++) { int t = p[i]; p[i] = p[j]; p[j] = t; cnt += perm(p, i + 1); t = p[i]; p[i] = p[j]; p[j] = t; }
        return cnt;
    }

    static int totalBacktrack(int n) { return place(n, 0, new boolean[n], new boolean[2 * n], new boolean[2 * n]); }
    private static int place(int n, int r, boolean[] col, boolean[] d, boolean[] a) {
        if (r == n) return 1;
        int cnt = 0;
        for (int c = 0; c < n; c++) {
            if (col[c] || d[r - c + n] || a[r + c]) continue;
            col[c] = d[r - c + n] = a[r + c] = true;
            cnt += place(n, r + 1, col, d, a);
            col[c] = d[r - c + n] = a[r + c] = false;
        }
        return cnt;
    }

    static int totalNQueens(int n) {
        int full = (1 << n) - 1, total = 0;
        for (int c = 0; c < n / 2; c++) {                         // left half of row 0, doubled
            int bit = 1 << c;
            total += 2 * bits(n, 1, bit, (bit << 1) & full, bit >> 1);
        }
        if (n % 2 == 1) {                                        // middle column, counted once
            int bit = 1 << (n / 2);
            total += bits(n, 1, bit, (bit << 1) & full, bit >> 1);
        }
        return total;
    }
    private static int bits(int n, int row, int cols, int d, int a) {
        if (row == n) return 1;
        int full = (1 << n) - 1, free = ~(cols | d | a) & full, cnt = 0;
        while (free != 0) {
            int bit = free & -free;
            free -= bit;
            cnt += bits(n, row + 1, cols | bit, ((d | bit) << 1) & full, (a | bit) >> 1);
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("n=4", 2, totalNQueens(4));
        check("n=1", 1, totalNQueens(1));
        check("n=8", 92, totalNQueens(8));
        check("n=9", 352, totalNQueens(9));
        for (int n = 1; n <= 8; n++) {
            int want = totalBrute(n);
            same("backtrack n=" + n, want, totalBacktrack(n));
            same("symmetry n=" + n, want, totalNQueens(n));
        }
        same("n=9 backtrack vs symmetry", totalBacktrack(9), totalNQueens(9));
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
