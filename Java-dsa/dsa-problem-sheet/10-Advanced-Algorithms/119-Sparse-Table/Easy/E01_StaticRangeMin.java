/*
 * ============================================================================
 *  EASY 01 : STATIC RANGE MINIMUM QUERIES  (revisited with a sparse table)   CSES 1647
 *  https://cses.fi/problemset/task/1647
 *  Stage 10 · Pattern 119 · Sparse Table
 *  Run:  java E01_StaticRangeMin.java
 *  Full write-up (brute, iterative segment tree): 10-Advanced-Algorithms/117-Segment-Tree/Easy/E01_StaticRangeMin.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The array never changes and min is idempotent (min(x, x) = x), so overlapping blocks are fine:
 *    any [l, r] = [l, l + 2^k) ∪ (r − 2^k, r] with k = floor(log2(len)). O(n log n) build, O(1) query —
 *    the ideal tool for this exact problem (2·10^5 queries).
 *      x [3,2,4,5,1,1,5,3]; (2,4) -> 2, (5,6) -> 1, (1,8) -> 1, (3,3) -> 4
 *
 *  APPROACH 1 · SEGMENT TREE                             Time O(log n) per query
 *  APPROACH 2 · SPARSE TABLE                             Time O(1) per query, O(n log n) build
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Precompute minima of every power-of-two-length block; a query is the min of two blocks that together
 *     cover the range. Overlap is harmless for min."
 * ============================================================================
 */

import java.util.*;

public class E01_StaticRangeMin {

    static int[] brute(int[] x, int[][] q) { int[] out = new int[q.length]; for (int i = 0; i < q.length; i++) { int m = Integer.MAX_VALUE; for (int j = q[i][0] - 1; j < q[i][1]; j++) m = Math.min(m, x[j]); out[i] = m; } return out; }

    static int[] rangeMins(int[] x, int[][] queries) {
        int n = x.length, K = 32 - Integer.numberOfLeadingZeros(n);
        int[][] st = new int[K][]; st[0] = x.clone();
        for (int k = 1; k < K; k++) { st[k] = new int[n - (1 << k) + 1]; for (int i = 0; i + (1 << k) <= n; i++) st[k][i] = Math.min(st[k - 1][i], st[k - 1][i + (1 << (k - 1))]); }
        int[] out = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int l = queries[q][0] - 1, r = queries[q][1] - 1, k = 31 - Integer.numberOfLeadingZeros(r - l + 1);
            out[q] = Math.min(st[k][l], st[k][r - (1 << k) + 1]);
        }
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", "[2, 1, 1, 4]", Arrays.toString(rangeMins(new int[]{3, 2, 4, 5, 1, 1, 5, 3}, new int[][]{{2, 4}, {5, 6}, {1, 8}, {3, 3}})));
        Random r = new Random(629);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(25); int[] x = randArray(r, n, 1, 50); int[][] q = new int[6][];
            for (int i = 0; i < 6; i++) { int a = 1 + r.nextInt(n), b = a + r.nextInt(n - a + 1); q[i] = new int[]{a, b}; }
            same("random", Arrays.toString(brute(x, q)), Arrays.toString(rangeMins(x, q)));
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
