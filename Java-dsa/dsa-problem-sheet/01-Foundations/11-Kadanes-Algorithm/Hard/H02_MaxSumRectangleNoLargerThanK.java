/*
 * ============================================================================
 *  HARD 02 : MAX SUM OF RECTANGLE NO LARGER THAN K            LeetCode #363
 *  https://leetcode.com/problems/max-sum-of-rectangle-no-larger-than-k/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java H02_MaxSumRectangleNoLargerThanK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the max sum of a rectangle in the matrix such that the sum is <= k.
 *    (An answer is guaranteed.)
 *      [[1,0,1],[0,-2,3]], k = 2 -> 2     (rectangle [[0,1],[-2,3]])
 *
 *  HOW TO THINK ABOUT IT
 *    Step 1 (2D -> 1D, like "max sum rectangle" with Kadane): fix the left and
 *    right COLUMNS, sum each row between them into rowSum[]. Every rectangle
 *    with those columns is a contiguous block of rowSum.
 *
 *    Step 2 (the "<= k" twist): Kadane can't enforce an upper bound. Use prefix
 *    sums: we want pre[j] - pre[i] <= k with the largest value, i.e. the
 *    SMALLEST earlier prefix >= pre[j] - k  ->  TreeSet.ceiling().
 *
 *        rowSum  1  1          (cols 1..2: [0+1], [-2+3])
 *        prefix 0  1  2
 *        j=1: need prefix >= 1-2 = -1 -> 0 -> sum 1
 *        j=2: need prefix >= 2-2 = 0  -> 0 -> sum 2 ✓ (<= k)
 *
 *    Speed-up: Kadane first; if the unconstrained max is already <= k, that's the
 *    answer for this column pair and the TreeSet pass can be skipped.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all rectangles with a 2D prefix sum -> O(r^2 c^2).
 *    2. Fix column pairs, compress rows into a 1D array.
 *    3. 1D "max subarray sum <= k" with prefix sums + TreeSet ceiling -> O(r log r).
 *    4. Iterate the squared loop over the SMALLER dimension.
 *
 *  APPROACH 1 · BRUTE FORCE — every rectangle             Time O(r^2 · c^2)          Space O(rc)
 *  APPROACH 2 · COLUMN PAIRS + PREFIX TREESET (best)      Time O(c^2 · r log r)      Space O(r)
 *       (+ Kadane shortcut when the unconstrained max already fits)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For fixed columns the brute tries r^2 row ranges; the TreeSet finds the best
 *    valid start for each end in O(log r).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "With a 2D prefix sum every rectangle is O(1); enumerating all is O(r²c²)."
 *    Best:  "Fix the left and right columns and collapse rows into a 1D array. Now I need
 *            the largest subarray sum <= k. For each prefix sum P, the best start has the
 *            smallest earlier prefix >= P − k, which a TreeSet gives with ceiling(). That
 *            is O(c²·r log r). If plain Kadane on that array is already <= k, I take it
 *            directly."
 *
 *  EDGE CASES   negative k; all negative matrix; single cell.
 * ============================================================================
 */

import java.util.*;

public class H02_MaxSumRectangleNoLargerThanK {

    static int maxSumSubmatrixBrute(int[][] m, int k) {
        int R = m.length, C = m[0].length, best = Integer.MIN_VALUE;
        int[][] P = new int[R + 1][C + 1];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) P[r + 1][c + 1] = m[r][c] + P[r][c + 1] + P[r + 1][c] - P[r][c];
        for (int r1 = 0; r1 < R; r1++)
            for (int r2 = r1; r2 < R; r2++)
                for (int c1 = 0; c1 < C; c1++)
                    for (int c2 = c1; c2 < C; c2++) {
                        int s = P[r2 + 1][c2 + 1] - P[r1][c2 + 1] - P[r2 + 1][c1] + P[r1][c1];
                        if (s <= k) best = Math.max(best, s);
                    }
        return best;
    }

    static int maxSumSubmatrix(int[][] m, int k) {
        int R = m.length, C = m[0].length, best = Integer.MIN_VALUE;
        for (int left = 0; left < C; left++) {
            int[] rowSum = new int[R];
            for (int right = left; right < C; right++) {
                for (int r = 0; r < R; r++) rowSum[r] += m[r][right];
                // shortcut: unconstrained Kadane
                int cur = rowSum[0], kad = rowSum[0];
                for (int r = 1; r < R; r++) { cur = Math.max(rowSum[r], cur + rowSum[r]); kad = Math.max(kad, cur); }
                if (kad <= k) { best = Math.max(best, kad); continue; }
                // constrained: largest subarray sum <= k via prefix sums + TreeSet
                TreeSet<Integer> prefixes = new TreeSet<>();
                prefixes.add(0);
                int pre = 0;
                for (int r = 0; r < R; r++) {
                    pre += rowSum[r];
                    Integer start = prefixes.ceiling(pre - k);   // smallest earlier prefix >= pre - k
                    if (start != null) best = Math.max(best, pre - start);
                    prefixes.add(pre);
                }
                if (best == k) return k;                          // can't beat k
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("[[1,0,1],[0,-2,3]] k=2", 2, maxSumSubmatrix(new int[][]{{1, 0, 1}, {0, -2, 3}}, 2));
        check("[[2,2,-1]] k=3", 3, maxSumSubmatrix(new int[][]{{2, 2, -1}}, 3));
        check("all negative k=-1", -1, maxSumSubmatrix(new int[][]{{-1, -2}, {-3, -4}}, -1));
        Random r = new Random(8);
        for (int t = 0; t < 400; t++) {
            int R = 1 + r.nextInt(4), C = 1 + r.nextInt(4);
            int[][] g = new int[R][C];
            for (int[] row : g) for (int j = 0; j < C; j++) row[j] = r.nextInt(11) - 5;
            int k = g[r.nextInt(R)][r.nextInt(C)] + r.nextInt(8);       // guarantees some cell <= k
            same("random #" + t, maxSumSubmatrixBrute(g, k), maxSumSubmatrix(g, k));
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
