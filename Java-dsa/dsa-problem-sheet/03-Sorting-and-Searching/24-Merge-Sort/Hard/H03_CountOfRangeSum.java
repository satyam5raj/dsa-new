/*
 * ============================================================================
 *  HARD 03 : COUNT OF RANGE SUM                               LeetCode #327
 *  https://leetcode.com/problems/count-of-range-sum/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java H03_CountOfRangeSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count subarrays whose sum lies in [lower, upper].
 *      [-2,5,-1], lower -2, upper 2 -> 3   ([-2], [-1], [-2,5,-1])
 *
 *  HOW TO THINK ABOUT IT
 *    With prefix sums P (P[0] = 0), subarray (i, j] has sum P[j] - P[i]. Count pairs
 *    i < j with   lower <= P[j] - P[i] <= upper.
 *    That's a "pairs across positions" count -> merge sort on P. With both halves
 *    sorted, for each i in the LEFT half the valid j's in the RIGHT half form a
 *    contiguous window [lo, hi) that only moves right as P[i] grows:
 *
 *      P = [0, -2, 3, 2]
 *      left [ -2  0 ]  right [ 2  3 ]   (sorted halves of some level)
 *      for P[i] = -2: need P[j] in [-4, 0] -> none
 *      for P[i] =  0: need P[j] in [-2, 2] -> {2}  -> 1 pair
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all (i, j) with running sums -> O(n^2).
 *    2. Prefix sums turn it into a pair-count over P.
 *    3. Merge sort on P with two moving pointers -> O(n log n). Use long (sums overflow).
 *    (Fenwick tree with coordinate compression also works, O(n log n).)
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)      Space O(1)
 *  APPROACH 2 · MERGE SORT ON PREFIX SUMS (best)          Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The right half's valid range for each left prefix slides monotonically, so all
 *    cross pairs are counted in linear time per level.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every subarray with a running sum: O(n^2)."
 *    Merge: "Range sums are differences of prefix sums, so I count pairs i<j with
 *            lower <= P[j] − P[i] <= upper. Merge sort the prefix array; before merging two
 *            sorted halves, for each left value move two pointers in the right half to the
 *            first value >= P[i]+lower and the first > P[i]+upper; their gap is the count.
 *            Both pointers only move forward: O(n log n)."
 *
 *  EDGE CASES   overflow (long prefixes); lower == upper; negatives.
 * ============================================================================
 */

import java.util.*;

public class H03_CountOfRangeSum {

    static int countRangeSumBrute(int[] a, int lower, int upper) {
        int c = 0;
        for (int i = 0; i < a.length; i++) {
            long s = 0;
            for (int j = i; j < a.length; j++) { s += a[j]; if (s >= lower && s <= upper) c++; }
        }
        return c;
    }

    static int countRangeSum(int[] a, int lower, int upper) {
        long[] P = new long[a.length + 1];
        for (int i = 0; i < a.length; i++) P[i + 1] = P[i] + a[i];
        return (int) sortCount(P, new long[P.length], 0, P.length - 1, lower, upper);
    }
    private static long sortCount(long[] P, long[] buf, int lo, int hi, int lower, int upper) {
        if (lo >= hi) return 0;
        int mid = (lo + hi) >>> 1;
        long cnt = sortCount(P, buf, lo, mid, lower, upper) + sortCount(P, buf, mid + 1, hi, lower, upper);
        int from = mid + 1, to = mid + 1;
        for (int i = lo; i <= mid; i++) {                      // left values ascending -> window slides right
            while (from <= hi && P[from] - P[i] < lower) from++;
            while (to <= hi && P[to] - P[i] <= upper) to++;
            cnt += to - from;
        }
        System.arraycopy(P, lo, buf, lo, hi - lo + 1);
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) P[k] = buf[j++];
            else if (j > hi) P[k] = buf[i++];
            else P[k] = buf[i] <= buf[j] ? buf[i++] : buf[j++];
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("[-2,5,-1] [-2,2]", 3, countRangeSum(new int[]{-2, 5, -1}, -2, 2));
        check("[0] [0,0]", 1, countRangeSum(new int[]{0}, 0, 0));
        // [MAX,MIN] = -1, [-1], [-1,0], [0]  -> 4 (the prefix sums need long)
        check("overflow", 4, countRangeSum(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 0}, -1, 0));
        check("overflow vs brute", countRangeSumBrute(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 0}, -1, 0), countRangeSum(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, -1, 0}, -1, 0));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -5, 5);
            int lo = r.nextInt(11) - 5, hi = lo + r.nextInt(6);
            same(Arrays.toString(a) + " [" + lo + "," + hi + "]", countRangeSumBrute(a, lo, hi), countRangeSum(a, lo, hi));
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
