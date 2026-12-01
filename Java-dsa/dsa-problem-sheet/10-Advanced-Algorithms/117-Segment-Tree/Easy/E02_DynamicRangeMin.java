/*
 * ============================================================================
 *  EASY 02 : DYNAMIC RANGE MINIMUM QUERIES                    CSES 1649
 *  https://cses.fi/problemset/task/1649
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java E02_DynamicRangeMin.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Array of n values and q operations (1-indexed): "1 k u" sets x[k] = u; "2 a b" asks min of x[a..b].
 *      x [3,2,4,5,1,1,5,3]; 2 1 4 / 2 5 6 / 1 2 3 / 2 1 4  ->  2, 1, 3
 *
 *  HOW TO THINK ABOUT IT
 *    Same tree as E01 plus point updates: set the leaf, then recompute ancestors i = i/2 up to the root.
 *    A Fenwick tree can't do this directly — min has no inverse for "prefix(b) − prefix(a−1)".
 *
 *  APPROACH 1 · ARRAY, LOOP PER QUERY                    Time O(n) per query
 *  APPROACH 2 · SEGMENT TREE (best)                      Time O(log n) per operation
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "An update changes one leaf and the log n nodes above it; a query combines log n nodes. That's why the
 *     segment tree handles min/max with updates, which prefix-sum tricks can't."
 *
 *  EDGE CASES   updating to a larger value (the min may move elsewhere — recomputation handles it).
 * ============================================================================
 */

import java.util.*;

public class E02_DynamicRangeMin {

    static List<Integer> brute(int[] x, int[][] qs) { int[] a = x.clone(); List<Integer> out = new ArrayList<>(); for (int[] q : qs) if (q[0] == 1) a[q[1] - 1] = q[2]; else { int m = Integer.MAX_VALUE; for (int i = q[1] - 1; i < q[2]; i++) m = Math.min(m, a[i]); out.add(m); } return out; }

    static List<Integer> process(int[] x, int[][] ops) {
        int n = x.length; int[] t = new int[2 * n]; System.arraycopy(x, 0, t, n, n);
        for (int i = n - 1; i >= 1; i--) t[i] = Math.min(t[2 * i], t[2 * i + 1]);
        List<Integer> out = new ArrayList<>();
        for (int[] q : ops) {
            if (q[0] == 1) { int i = q[1] - 1 + n; t[i] = q[2]; for (i >>= 1; i >= 1; i >>= 1) t[i] = Math.min(t[2 * i], t[2 * i + 1]); }
            else {
                int res = Integer.MAX_VALUE;
                for (int l = q[1] - 1 + n, r = q[2] + n; l < r; l >>= 1, r >>= 1) { if ((l & 1) == 1) res = Math.min(res, t[l++]); if ((r & 1) == 1) res = Math.min(res, t[--r]); }
                out.add(res);
            }
        }
        return out;
    }

    public static void main(String[] args) {
        check("CSES sample", List.of(2, 1, 3), process(new int[]{3, 2, 4, 5, 1, 1, 5, 3}, new int[][]{{2, 1, 4}, {2, 5, 6}, {1, 2, 3}, {2, 1, 4}}));
        Random r = new Random(617);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(15); int[] x = randArray(r, n, 1, 50); int[][] qs = new int[12][];
            for (int i = 0; i < 12; i++) { if (r.nextBoolean()) qs[i] = new int[]{1, 1 + r.nextInt(n), 1 + r.nextInt(50)}; else { int a = 1 + r.nextInt(n), b = a + r.nextInt(n - a + 1); qs[i] = new int[]{2, a, b}; } }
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
