/*
 * ============================================================================
 *  EASY 01 : STATIC RANGE MINIMUM QUERIES                     CSES 1647
 *  https://cses.fi/problemset/task/1647
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java E01_StaticRangeMin.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Array of n values (<= 2·10^5) and q queries (a, b), 1-indexed: minimum of x[a..b]. No updates.
 *      x [3,2,4,5,1,1,5,3]; (2,4) -> 2, (5,6) -> 1, (1,8) -> 1, (3,3) -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Segment tree with min: query visits O(log n) nodes. (Without updates a sparse table answers in O(1) —
 *    that's Pattern 119; this file is the segment-tree baseline.) Iterative bottom-up layout: leaves at
 *    [n, 2n), parent i = min(2i, 2i+1); query by climbing from both ends.
 *
 *  APPROACH 1 · LOOP OVER EACH RANGE                     Time O(n · q)
 *  APPROACH 2 · ITERATIVE SEGMENT TREE (min)             Time O(n + q log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Leaves hold the values, each parent the min of its children. A range is covered by O(log n) nodes,
 *     which I collect by walking both boundaries upward."
 *
 *  EDGE CASES   single-element ranges; whole array.
 * ============================================================================
 */

import java.util.*;

public class E01_StaticRangeMin {

    static int[] brute(int[] x, int[][] q) { int[] out = new int[q.length]; for (int i = 0; i < q.length; i++) { int m = Integer.MAX_VALUE; for (int j = q[i][0] - 1; j < q[i][1]; j++) m = Math.min(m, x[j]); out[i] = m; } return out; }

    static int[] rangeMins(int[] x, int[][] queries) {
        int n = x.length; int[] t = new int[2 * n];
        System.arraycopy(x, 0, t, n, n);
        for (int i = n - 1; i >= 1; i--) t[i] = Math.min(t[2 * i], t[2 * i + 1]);
        int[] out = new int[queries.length];
        for (int k = 0; k < queries.length; k++) {
            int res = Integer.MAX_VALUE;
            for (int l = queries[k][0] - 1 + n, r = queries[k][1] + n; l < r; l >>= 1, r >>= 1) {   // [l, r)
                if ((l & 1) == 1) res = Math.min(res, t[l++]);
                if ((r & 1) == 1) res = Math.min(res, t[--r]);
            }
            out[k] = res;
        }
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", "[2, 1, 1, 4]", Arrays.toString(rangeMins(new int[]{3, 2, 4, 5, 1, 1, 5, 3}, new int[][]{{2, 4}, {5, 6}, {1, 8}, {3, 3}})));
        Random r = new Random(616);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20); int[] x = randArray(r, n, 1, 50); int[][] q = new int[6][];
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
