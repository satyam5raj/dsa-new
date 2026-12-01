/*
 * ============================================================================
 *  MEDIUM 01 : RANGE SUM QUERY - MUTABLE                      LeetCode #307
 *  https://leetcode.com/problems/range-sum-query-mutable/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java M01_RangeSumMutable.java
 * ============================================================================
 *
 *  PROBLEM
 *    NumArray(nums), update(index, val), sumRange(left, right). n, calls <= 3·10^4.
 *      [1,3,5]: sumRange(0,2) = 9; update(1,2); sumRange(0,2) = 8
 *
 *  HOW TO THINK ABOUT IT
 *    Plain array: O(1) update, O(n) query. Prefix array: O(1) query, O(n) update. Both are O(n) for a mixed
 *    workload. Fenwick: O(log n) for each — the balance point. (Segment tree also works — Pattern 117.)
 *    Build in O(n): bit[i] += a[i]; then push to parent i + (i & −i).
 *
 *  APPROACH 1 · ARRAY, LOOP ON QUERY                     Time O(1) update, O(n) query
 *  APPROACH 2 · FENWICK TREE (best)                      Time O(log n) both, O(n) build
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Updates and queries are interleaved, so I need both fast. The Fenwick tree stores partial block sums;
 *     an update fixes the log n blocks containing the index, a prefix query adds log n blocks."
 *
 *  EDGE CASES   update to the same value; single element.
 * ============================================================================
 */

import java.util.*;

public class M01_RangeSumMutable {

    static final class Naive { final int[] a; Naive(int[] n) { a = n.clone(); } void update(int i, int v) { a[i] = v; } int sumRange(int l, int r) { int s = 0; for (int i = l; i <= r; i++) s += a[i]; return s; } }

    static final class NumArray {
        final int[] bit, val; final int n;
        NumArray(int[] nums) {
            n = nums.length; val = nums.clone(); bit = new int[n + 1];
            for (int i = 1; i <= n; i++) { bit[i] += nums[i - 1]; int p = i + (i & -i); if (p <= n) bit[p] += bit[i]; }   // O(n) build
        }
        void update(int index, int v) { int d = v - val[index]; val[index] = v; for (int i = index + 1; i <= n; i += i & -i) bit[i] += d; }
        int prefix(int i) { int s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }
        int sumRange(int left, int right) { return prefix(right + 1) - prefix(left); }
    }

    public static void main(String[] args) {
        NumArray na = new NumArray(new int[]{1, 3, 5});
        check("example sum", 9, na.sumRange(0, 2)); na.update(1, 2); check("example after update", 8, na.sumRange(0, 2));
        Random r = new Random(610);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -100, 100); Naive nv = new Naive(a); NumArray f = new NumArray(a);
            for (int k = 0; k < 15; k++) {
                if (r.nextBoolean()) { int i = r.nextInt(a.length), v = r.nextInt(201) - 100; nv.update(i, v); f.update(i, v); }
                else { int l = r.nextInt(a.length), rr = l + r.nextInt(a.length - l); same("sum", nv.sumRange(l, rr), f.sumRange(l, rr)); }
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
