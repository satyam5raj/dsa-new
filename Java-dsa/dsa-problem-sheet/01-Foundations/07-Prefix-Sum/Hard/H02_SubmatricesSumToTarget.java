/*
 * ============================================================================
 *  HARD 02 : NUMBER OF SUBMATRICES THAT SUM TO TARGET         LeetCode #1074
 *  https://leetcode.com/problems/number-of-submatrices-that-sum-to-target/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java H02_SubmatricesSumToTarget.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count non-empty submatrices whose elements sum to target.
 *      [[0,1,0],[1,1,1],[0,1,0]], target 0 -> 4    (the four single 0 cells)
 *
 *  HOW TO THINK ABOUT IT
 *    Fix a TOP row and a BOTTOM row. Collapse the strip between them into one
 *    array: colSum[c] = sum of column c from top to bottom. Every submatrix with
 *    those top/bottom rows is a SUBARRAY of colSum -> "Subarray Sum Equals K"
 *    (LC 560) with a HashMap.
 *
 *        top ─►  0  1  0                colSum for rows 0..1:   1  2  1
 *                1  1  1  ◄─ bottom     count subarrays of [1,2,1] summing to target
 *                0  1  0
 *
 *    Extend bottom one row at a time and add that row into colSum, so building
 *    colSum is O(c) per (top, bottom) pair.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all (r1, c1, r2, c2) with a 2D prefix sum for O(1) sums -> O(r^2 c^2).
 *    2. Reduce a dimension: fix top and bottom, solve the 1D problem with prefix +
 *       HashMap -> O(r^2 · c).
 *    3. If rows > cols, transpose first so the squared dimension is the smaller one.
 *
 *  APPROACH 1 · BRUTE FORCE — every rectangle, 2D prefix   Time O(r^2 · c^2)  Space O(rc)
 *  APPROACH 2 · ROW PAIRS + 1D PREFIX HASHMAP (best)       Time O(r^2 · c)    Space O(c)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For fixed rows, the brute tries all c^2 column pairs; the HashMap counts all
 *    column ranges in one O(c) sweep. That turns 100^4 = 10^8 into 100^3 = 10^6.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "With a 2D prefix sum, every rectangle sum is O(1), so I enumerate all
 *            corner pairs: O(r²c²)."
 *    Best:  "Fix the top and bottom rows and compress the strip into column sums. Now
 *            each submatrix is a subarray of that 1D array, so I count subarrays that
 *            sum to target using prefix sums and a HashMap, like LC 560. O(r²·c), and
 *            I'd iterate over the smaller dimension squared."
 *
 *  EDGE CASES   1x1 matrix; negative values; target 0 with zeros.
 * ============================================================================
 */

import java.util.*;

public class H02_SubmatricesSumToTarget {

    static int numSubmatrixBrute(int[][] m, int target) {
        int R = m.length, C = m[0].length, cnt = 0;
        int[][] P = new int[R + 1][C + 1];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) P[r + 1][c + 1] = m[r][c] + P[r][c + 1] + P[r + 1][c] - P[r][c];
        for (int r1 = 0; r1 < R; r1++)
            for (int r2 = r1; r2 < R; r2++)
                for (int c1 = 0; c1 < C; c1++)
                    for (int c2 = c1; c2 < C; c2++)
                        if (P[r2 + 1][c2 + 1] - P[r1][c2 + 1] - P[r2 + 1][c1] + P[r1][c1] == target) cnt++;
        return cnt;
    }

    static int numSubmatrixSumTarget(int[][] m, int target) {
        int R = m.length, C = m[0].length, cnt = 0;
        for (int top = 0; top < R; top++) {
            int[] colSum = new int[C];
            for (int bottom = top; bottom < R; bottom++) {
                for (int c = 0; c < C; c++) colSum[c] += m[bottom][c];     // extend the strip down one row
                Map<Integer, Integer> seen = new HashMap<>();              // LC 560 on colSum
                seen.put(0, 1);
                int sum = 0;
                for (int c = 0; c < C; c++) {
                    sum += colSum[c];
                    cnt += seen.getOrDefault(sum - target, 0);
                    seen.merge(sum, 1, Integer::sum);
                }
            }
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("example 1", 4, numSubmatrixSumTarget(new int[][]{{0, 1, 0}, {1, 1, 1}, {0, 1, 0}}, 0));
        check("example 2", 5, numSubmatrixSumTarget(new int[][]{{1, -1}, {-1, 1}}, 0));
        check("example 3", 0, numSubmatrixSumTarget(new int[][]{{904}}, 0));
        Random r = new Random(8);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(5) - 2;
            int target = r.nextInt(5) - 2;
            same("random #" + t, numSubmatrixBrute(g, target), numSubmatrixSumTarget(g, target));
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
