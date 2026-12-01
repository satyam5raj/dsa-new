/*
 * ============================================================================
 *  EASY 01 : RANGE SUM QUERY - IMMUTABLE  (revisited next to a Fenwick tree)   LeetCode #303
 *  https://leetcode.com/problems/range-sum-query-immutable/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java E01_RangeSumImmutable.java
 *  Full write-up (loop vs prefix sums): 01-Foundations/07-Prefix-Sum/Easy/E01_RangeSumQueryImmutable.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    With NO updates, plain prefix sums answer each query in O(1) — a Fenwick tree (O(log n) per query)
 *    would be the wrong tool. This file builds both so you can see the Fenwick structure on a case where the
 *    answers are easy to check, and the rule of thumb: immutable -> prefix array; updates -> Fenwick.
 *      [-2,0,3,-5,2,-1]: sumRange(0,2) = 1, (2,5) = -1, (0,5) = -3
 *
 *  APPROACH 1 · LOOP PER QUERY                           Time O(n) per query
 *  APPROACH 2 · PREFIX SUMS (best here)                  Time O(1) per query
 *  APPROACH 3 · FENWICK TREE                             Time O(log n) per query (needed only with updates)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Without updates I'd precompute prefix sums. A Fenwick tree only pays off once values change."
 * ============================================================================
 */

import java.util.*;

public class E01_RangeSumImmutable {

    static final class Prefix { final int[] P; Prefix(int[] a) { P = new int[a.length + 1]; for (int i = 0; i < a.length; i++) P[i + 1] = P[i] + a[i]; } int sumRange(int l, int r) { return P[r + 1] - P[l]; } }

    static final class Fenwick {
        final int[] bit; final int n;
        Fenwick(int[] a) { n = a.length; bit = new int[n + 1]; for (int i = 0; i < n; i++) add(i + 1, a[i]); }
        void add(int i, int v) { for (; i <= n; i += i & -i) bit[i] += v; }
        int prefix(int i) { int s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }
        int sumRange(int l, int r) { return prefix(r + 1) - prefix(l); }
    }

    public static void main(String[] args) {
        int[] a = {-2, 0, 3, -5, 2, -1}; Prefix p = new Prefix(a); Fenwick f = new Fenwick(a);
        check("example (0,2)", 1, p.sumRange(0, 2)); check("example (2,5)", -1, p.sumRange(2, 5)); check("example (0,5)", -3, p.sumRange(0, 5));
        Random r = new Random(608);
        for (int t = 0; t < 200; t++) {
            int[] b = randArray(r, 1 + r.nextInt(20), -50, 50); Prefix pp = new Prefix(b); Fenwick ff = new Fenwick(b);
            for (int q = 0; q < 5; q++) { int l = r.nextInt(b.length), rr = l + r.nextInt(b.length - l); int want = 0; for (int i = l; i <= rr; i++) want += b[i]; same("prefix", want, pp.sumRange(l, rr)); same("fenwick", want, ff.sumRange(l, rr)); }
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
