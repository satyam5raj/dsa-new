/*
 * ============================================================================
 *  MEDIUM 01 : RANGE SUM QUERY - MUTABLE  (revisited with a segment tree)   LeetCode #307
 *  https://leetcode.com/problems/range-sum-query-mutable/
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java M01_RangeSumMutable.java
 *  Full write-up (naive vs Fenwick): 10-Advanced-Algorithms/116-Fenwick-Tree/Medium/M01_RangeSumMutable.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The same problem with a RECURSIVE segment tree — the general template (build / update / query on
 *    node, l, r) that extends to min, max, custom merges and lazy propagation. For plain sums a Fenwick
 *    tree is shorter; know both.
 *      [1,3,5]: sumRange(0,2) = 9; update(1,2); sumRange(0,2) = 8
 *
 *  APPROACH 1 · ARRAY, LOOP PER QUERY                    Time O(n) per query
 *  APPROACH 2 · RECURSIVE SEGMENT TREE                   Time O(log n) per operation
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Node = sum of its segment. Update recurses to the leaf and fixes sums on the way back; query adds the
 *     fully covered segments and recurses into partial ones."
 * ============================================================================
 */

import java.util.*;

public class M01_RangeSumMutable {

    static final class NumArray {
        final int n; final int[] t;
        NumArray(int[] nums) { n = nums.length; t = new int[4 * n]; build(1, 0, n - 1, nums); }
        private void build(int node, int l, int r, int[] a) { if (l == r) { t[node] = a[l]; return; } int m = (l + r) / 2; build(2 * node, l, m, a); build(2 * node + 1, m + 1, r, a); t[node] = t[2 * node] + t[2 * node + 1]; }
        void update(int index, int val) { update(1, 0, n - 1, index, val); }
        private void update(int node, int l, int r, int i, int v) { if (l == r) { t[node] = v; return; } int m = (l + r) / 2; if (i <= m) update(2 * node, l, m, i, v); else update(2 * node + 1, m + 1, r, i, v); t[node] = t[2 * node] + t[2 * node + 1]; }
        int sumRange(int left, int right) { return query(1, 0, n - 1, left, right); }
        private int query(int node, int l, int r, int ql, int qr) { if (qr < l || r < ql) return 0; if (ql <= l && r <= qr) return t[node]; int m = (l + r) / 2; return query(2 * node, l, m, ql, qr) + query(2 * node + 1, m + 1, r, ql, qr); }
    }

    public static void main(String[] args) {
        NumArray na = new NumArray(new int[]{1, 3, 5});
        check("example sum", 9, na.sumRange(0, 2)); na.update(1, 2); check("example after update", 8, na.sumRange(0, 2));
        Random r = new Random(618);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -100, 100); NumArray f = new NumArray(a);
            for (int k = 0; k < 15; k++) {
                if (r.nextBoolean()) { int i = r.nextInt(a.length), v = r.nextInt(201) - 100; a[i] = v; f.update(i, v); }
                else { int l = r.nextInt(a.length), rr = l + r.nextInt(a.length - l); int want = 0; for (int i = l; i <= rr; i++) want += a[i]; same("sum", want, f.sumRange(l, rr)); }
            }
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
