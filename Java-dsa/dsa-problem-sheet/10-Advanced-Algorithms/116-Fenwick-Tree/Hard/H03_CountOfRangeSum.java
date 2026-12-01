/*
 * ============================================================================
 *  HARD 03 : COUNT OF RANGE SUM  (revisited with a Fenwick tree)   LeetCode #327
 *  https://leetcode.com/problems/count-of-range-sum/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java H03_CountOfRangeSum.java
 *  Full write-up (brute, merge sort on prefix sums): 03-Sorting-and-Searching/24-Merge-Sort/Hard/H03_CountOfRangeSum.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Count subarrays with sum in [lower, upper]. With prefix sums P, that's pairs i < j with
 *    lower <= P[j] − P[i] <= upper  <=>  P[i] in [P[j] − upper, P[j] − lower].
 *    Scan j left to right keeping a Fenwick tree of counts over COMPRESSED prefix values; the answer for j
 *    is a range count. Compress P together with the query bounds (or binary search ranks).
 *      [-2,5,-1], lower -2, upper 2 -> 3      [0], 0, 0 -> 1
 *
 *  APPROACH 1 · ALL (i, j) PREFIX PAIRS                  Time O(n^2)
 *  APPROACH 2 · FENWICK OVER COMPRESSED PREFIX SUMS      Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A range sum is a difference of prefix sums, so for each right end I count earlier prefixes inside a
 *     value window. A Fenwick tree over sorted prefix values answers that window count in log time."
 * ============================================================================
 */

import java.util.*;

public class H03_CountOfRangeSum {

    static int brute(int[] a, int lo, int hi) { int c = 0; for (int i = 0; i < a.length; i++) { long s = 0; for (int j = i; j < a.length; j++) { s += a[j]; if (s >= lo && s <= hi) c++; } } return c; }

    static int countRangeSum(int[] nums, int lower, int upper) {
        int n = nums.length; long[] P = new long[n + 1];
        for (int i = 0; i < n; i++) P[i + 1] = P[i] + nums[i];
        long[] keys = Arrays.stream(P).sorted().distinct().toArray();
        int m = keys.length; int[] bit = new int[m + 1]; int count = 0;
        for (int j = 0; j <= n; j++) {
            int hiIdx = upperBound(keys, P[j] - lower), loIdx = lowerBound(keys, P[j] - upper);   // ranks in [loIdx, hiIdx)
            count += prefix(bit, hiIdx) - prefix(bit, loIdx);
            for (int k = lowerBound(keys, P[j]) + 1; k <= m; k += k & -k) bit[k]++;
        }
        return count;
    }
    private static int prefix(int[] bit, int i) { int s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }
    private static int lowerBound(long[] a, long x) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] < x) lo = m + 1; else hi = m; } return lo; }
    private static int upperBound(long[] a, long x) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] <= x) lo = m + 1; else hi = m; } return lo; }

    public static void main(String[] args) {
        check("example 1", 3, countRangeSum(new int[]{-2, 5, -1}, -2, 2));
        check("example 2", 1, countRangeSum(new int[]{0}, 0, 0));
        Random r = new Random(615);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), -10, 10); int lo = r.nextInt(21) - 10, hi = lo + r.nextInt(10); same("random", brute(a, lo, hi), countRangeSum(a, lo, hi)); }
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
