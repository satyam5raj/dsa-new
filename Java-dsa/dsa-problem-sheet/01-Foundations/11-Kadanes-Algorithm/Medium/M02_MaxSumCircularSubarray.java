/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM SUM CIRCULAR SUBARRAY                  LeetCode #918
 *  https://leetcode.com/problems/maximum-sum-circular-subarray/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java M02_MaxSumCircularSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums is circular (end connects to start). Return the max sum of a non-empty
 *    subarray that uses each element at most once.
 *      [1,-2,3,-2] -> 3     [5,-3,5] -> 10 (wraps: 5 + 5)     [-3,-2,-3] -> -2
 *
 *  HOW TO THINK ABOUT IT
 *    Two cases:
 *      1. The best subarray doesn't wrap  -> normal Kadane.
 *      2. It wraps around the end         -> it's everything EXCEPT a middle block,
 *         and to maximise it you remove the MINIMUM subarray:
 *
 *         [ 5 | -3 | 5 ]      total 7, min subarray -3  ->  7 - (-3) = 10
 *           keep  drop  keep
 *
 *    Trap: if all numbers are negative, "total - min" = 0 means taking NOTHING
 *    (empty), which isn't allowed -> return the normal Kadane answer.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start i and every length 1..n with modular indexing -> O(n^2).
 *    2. Split into wrap / no-wrap; the wrap case is total - minSubarray.
 *    3. One pass computes max Kadane, min Kadane and total together.
 *
 *  APPROACH 1 · BRUTE FORCE — all circular subarrays      Time O(n^2)  Space O(1)
 *  APPROACH 2 · MAX KADANE + (TOTAL - MIN KADANE) (best)  Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A wrapping subarray's complement is a normal subarray, so the circular
 *    problem reduces to two linear Kadane passes.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each start take lengths 1..n with index mod n: O(n^2)."
 *    Best:  "Either the best subarray is a normal one, found by Kadane, or it wraps, in
 *            which case its complement is a contiguous middle part; the best wrap is
 *            total minus the minimum subarray. I compute max, min and total in one pass.
 *            If the max is negative, everything is negative and I return the max."
 *
 *  EDGE CASES   all negative; all positive (whole array); length 1.
 * ============================================================================
 */

import java.util.*;

public class M02_MaxSumCircularSubarray {

    static int maxSubarraySumCircularBrute(int[] a) {
        int n = a.length, best = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            int s = 0;
            for (int len = 1; len <= n; len++) best = Math.max(best, s += a[(i + len - 1) % n]);
        }
        return best;
    }

    static int maxSubarraySumCircular(int[] a) {
        int total = 0, curMax = 0, bestMax = Integer.MIN_VALUE, curMin = 0, bestMin = Integer.MAX_VALUE;
        for (int x : a) {
            total += x;
            curMax = Math.max(x, curMax + x); bestMax = Math.max(bestMax, curMax);
            curMin = Math.min(x, curMin + x); bestMin = Math.min(bestMin, curMin);
        }
        if (bestMax < 0) return bestMax;                 // all negative: wrapping would mean "empty"
        return Math.max(bestMax, total - bestMin);
    }

    public static void main(String[] args) {
        check("[1,-2,3,-2]", 3, maxSubarraySumCircular(new int[]{1, -2, 3, -2}));
        check("[5,-3,5] wraps", 10, maxSubarraySumCircular(new int[]{5, -3, 5}));
        check("[-3,-2,-3] all negative", -2, maxSubarraySumCircular(new int[]{-3, -2, -3}));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -6, 6);
            same(Arrays.toString(a), maxSubarraySumCircularBrute(a), maxSubarraySumCircular(a));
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
