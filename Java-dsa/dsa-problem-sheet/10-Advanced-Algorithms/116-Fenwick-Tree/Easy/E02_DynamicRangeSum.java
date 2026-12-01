/*
 * ============================================================================
 *  EASY 02 : DYNAMIC RANGE SUM QUERIES                        CSES 1648
 *  https://cses.fi/problemset/task/1648
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java E02_DynamicRangeSum.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Array of n values (<= 2·10^5) and q queries: "1 k u" sets x[k] = u; "2 a b" asks Σ x[a..b] (1-indexed).
 *    Return the answers to type-2 queries.
 *      x [3,2,4,5,1,1,5,3]; queries 2 1 4 / 2 5 6 / 1 3 1 / 2 1 4  ->  14, 2, 11
 *
 *  HOW TO THINK ABOUT IT
 *    Point SET = add (u − current) at k. Fenwick: prefix sums in O(log n) under point updates. Keep a copy of
 *    the current values to compute the delta. Sums need long (2·10^5 · 10^9).
 *
 *  APPROACH 1 · ARRAY + LOOP PER SUM QUERY               Time O(n) per query
 *  APPROACH 2 · FENWICK TREE (best)                      Time O(log n) per operation
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Setting a value is adding the difference. The Fenwick tree keeps block sums so both the update and
 *     the prefix sum touch only log n cells; a range sum is two prefix sums."
 *
 *  EDGE CASES   updates to the same value (delta 0); large sums -> long.
 * ============================================================================
 */

import java.util.*;

public class E02_DynamicRangeSum {

    static List<Long> brute(int[] x, int[][] qs) {
        long[] a = new long[x.length]; for (int i = 0; i < x.length; i++) a[i] = x[i]; List<Long> out = new ArrayList<>();
        for (int[] q : qs) if (q[0] == 1) a[q[1] - 1] = q[2]; else { long s = 0; for (int i = q[1] - 1; i < q[2]; i++) s += a[i]; out.add(s); }
        return out;
    }

    static List<Long> process(int[] x, int[][] queries) {
        int n = x.length; long[] bit = new long[n + 1], cur = new long[n + 1];
        for (int i = 1; i <= n; i++) { cur[i] = x[i - 1]; for (int j = i; j <= n; j += j & -j) bit[j] += x[i - 1]; }
        List<Long> out = new ArrayList<>();
        for (int[] q : queries) {
            if (q[0] == 1) { long d = q[2] - cur[q[1]]; cur[q[1]] = q[2]; for (int j = q[1]; j <= n; j += j & -j) bit[j] += d; }
            else { long s = 0; for (int j = q[2]; j > 0; j -= j & -j) s += bit[j]; for (int j = q[1] - 1; j > 0; j -= j & -j) s -= bit[j]; out.add(s); }
        }
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", List.of(14L, 2L, 11L), process(new int[]{3, 2, 4, 5, 1, 1, 5, 3}, new int[][]{{2, 1, 4}, {2, 5, 6}, {1, 3, 1}, {2, 1, 4}}));
        Random r = new Random(609);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(15); int[] x = randArray(r, n, 1, 100); int[][] qs = new int[10][];
            for (int i = 0; i < 10; i++) { if (r.nextBoolean()) qs[i] = new int[]{1, 1 + r.nextInt(n), 1 + r.nextInt(100)}; else { int a = 1 + r.nextInt(n), b = a + r.nextInt(n - a + 1); qs[i] = new int[]{2, a, b}; } }
            same("random", brute(x, qs), process(x, qs));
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
