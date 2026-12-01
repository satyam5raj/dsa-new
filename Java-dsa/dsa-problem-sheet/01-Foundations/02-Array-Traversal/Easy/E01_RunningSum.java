/*
 * ============================================================================
 *  EASY 01 : RUNNING SUM OF 1D ARRAY                          LeetCode #1480
 *  https://leetcode.com/problems/running-sum-of-1d-array/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java E01_RunningSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return out where out[i] = nums[0] + nums[1] + ... + nums[i].
 *      [1, 2, 3, 4] -> [1, 3, 6, 10]
 *
 *  HOW TO THINK ABOUT IT
 *    out[i] contains out[i-1] plus one more number:
 *
 *       nums   1    2    3    4
 *       out    1 → 3 → 6 → 10         out[i] = out[i-1] + nums[i]
 *
 *    That's the core idea of "carry state forward", and it's the seed of the
 *    whole Prefix Sum pattern (07).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i, add nums[0..i] from scratch.
 *    2. Notice the overlap: the sum for i repeats all the work for i-1.
 *    3. Carry the running total; optionally write it back into nums.
 *
 *  APPROACH 1 · BRUTE FORCE — re-sum each prefix          Time O(n^2)  Space O(n) output
 *  APPROACH 2 · RUNNING TOTAL                             Time O(n)    Space O(n) output
 *  APPROACH 3 · IN PLACE                                  Time O(n)    Space O(1) extra
 *       nums[i] += nums[i-1]
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute force adds 1 + 2 + ... + n = n(n+1)/2 numbers. The running total
 *    adds each number exactly once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "For each index I sum from 0 to i: O(n^2)."
 *    Running: "Each prefix sum is the previous one plus the current element, so
 *              one pass with a running total: O(n)."
 *    In place:"If mutating the input is allowed I can overwrite nums[i] with
 *              nums[i] + nums[i-1]: O(1) extra space."
 *
 *  EDGE CASES   single element; negatives.
 * ============================================================================
 */

import java.util.*;

public class E01_RunningSum {

    // APPROACH 1: re-sum each prefix — O(n^2)
    static int[] runningSumBrute(int[] nums) {
        int[] out = new int[nums.length];
        for (int i = 0; i < nums.length; i++)
            for (int j = 0; j <= i; j++) out[i] += nums[j];
        return out;
    }

    // APPROACH 2: carry the running total — O(n)
    static int[] runningSum(int[] nums) {
        int[] out = new int[nums.length];
        int sum = 0;
        for (int i = 0; i < nums.length; i++) out[i] = (sum += nums[i]);
        return out;
    }

    // APPROACH 3: in place — O(1) extra space
    static int[] runningSumInPlace(int[] nums) {
        for (int i = 1; i < nums.length; i++) nums[i] += nums[i - 1];
        return nums;
    }

    public static void main(String[] args) {
        check("[1,2,3,4]", new int[]{1, 3, 6, 10}, runningSum(new int[]{1, 2, 3, 4}));
        check("[1,1,1,1,1]", new int[]{1, 2, 3, 4, 5}, runningSum(new int[]{1, 1, 1, 1, 1}));
        check("[3,1,2,10,1]", new int[]{3, 4, 6, 16, 17}, runningSumInPlace(new int[]{3, 1, 2, 10, 1}));
        check("[5] single", new int[]{5}, runningSum(new int[]{5}));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -9, 9);
            int[] want = runningSumBrute(a);
            same("carry " + Arrays.toString(a), want, runningSum(a));
            same("in place " + Arrays.toString(a), want, runningSumInPlace(a.clone()));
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
