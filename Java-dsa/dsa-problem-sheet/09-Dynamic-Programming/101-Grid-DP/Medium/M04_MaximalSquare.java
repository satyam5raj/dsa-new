/*
 * ============================================================================
 *  MEDIUM 04 : MAXIMAL SQUARE                                 LeetCode #221
 *  https://leetcode.com/problems/maximal-square/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java M04_MaximalSquare.java
 * ============================================================================
 *
 *  PROBLEM
 *    Binary matrix of '0'/'1' (<= 300 x 300). Area of the largest square containing only 1s.
 *      [["1","0","1","0","0"],["1","0","1","1","1"],["1","1","1","1","1"],["1","0","0","1","0"]] -> 4
 *      [["0","1"],["1","0"]] -> 1        [["0"]] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    side(r, c) = side of the largest all-1 square whose BOTTOM-RIGHT corner is (r, c):
 *        matrix[r][c] == '1' -> 1 + min(side(r−1, c), side(r, c−1), side(r−1, c−1)) ; else 0
 *    Why the min of three: a k×k square at (r, c) needs (k−1)-squares ending above, left and diagonal.
 *
 *  APPROACH 1 · FOR EVERY CELL AND SIZE, CHECK THE SQUARE    Time O(m·n·min(m,n)^2)
 *  APPROACH 2 · side DP, 2-D                                 Time O(m·n)  Space O(m·n)
 *  APPROACH 3 · side DP, ONE ROW + DIAGONAL (best)           Time O(m·n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If (r, c) is a 1, the square ending there can only be as big as the smallest of the squares ending
 *     just above, just left and diagonally, plus one. Track the maximum side and square it."
 *
 *  EDGE CASES   all zeros -> 0; single row/column.
 * ============================================================================
 */

import java.util.*;

public class M04_MaximalSquare {

    static int brute(char[][] g) {
        int m = g.length, n = g[0].length, best = 0;
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++)
            for (int k = 1; r + k <= m && c + k <= n; k++) { boolean ok = true; for (int i = r; i < r + k && ok; i++) for (int j = c; j < c + k; j++) if (g[i][j] != '1') { ok = false; break; } if (ok) best = Math.max(best, k); else break; }
        return best * best;
    }

    static int twoD(char[][] g) {
        int m = g.length, n = g[0].length, best = 0; int[][] s = new int[m + 1][n + 1];
        for (int r = 1; r <= m; r++) for (int c = 1; c <= n; c++) if (g[r - 1][c - 1] == '1') { s[r][c] = 1 + Math.min(s[r - 1][c - 1], Math.min(s[r - 1][c], s[r][c - 1])); best = Math.max(best, s[r][c]); }
        return best * best;
    }

    static int maximalSquare(char[][] matrix) {
        int n = matrix[0].length, best = 0; int[] dp = new int[n + 1];
        for (char[] row : matrix) {
            int diag = 0;                                      // dp[c−1] of the previous row
            for (int c = 1; c <= n; c++) {
                int up = dp[c];
                dp[c] = row[c - 1] == '1' ? 1 + Math.min(diag, Math.min(up, dp[c - 1])) : 0;
                diag = up;
                best = Math.max(best, dp[c]);
            }
        }
        return best * best;
    }

    public static void main(String[] args) {
        char[][] ex = {"10100".toCharArray(), "10111".toCharArray(), "11111".toCharArray(), "10010".toCharArray()};
        check("example 1", 4, maximalSquare(ex));
        check("example 2", 1, maximalSquare(new char[][]{"01".toCharArray(), "10".toCharArray()}));
        check("example 3", 0, maximalSquare(new char[][]{"0".toCharArray()}));
        Random r = new Random(496);
        for (int t = 0; t < 400; t++) {
            int m = 1 + r.nextInt(7), n = 1 + r.nextInt(7); char[][] g = new char[m][n];
            for (char[] row : g) for (int c = 0; c < n; c++) row[c] = r.nextInt(4) == 0 ? '0' : '1';
            int want = brute(g);
            same("2-D", want, twoD(g)); same("one row", want, maximalSquare(g));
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
