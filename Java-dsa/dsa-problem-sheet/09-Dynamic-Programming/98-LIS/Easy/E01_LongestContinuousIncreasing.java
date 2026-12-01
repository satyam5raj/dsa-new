/*
 * ============================================================================
 *  EASY 01 : LONGEST CONTINUOUS INCREASING SUBSEQUENCE        LeetCode #674
 *  https://leetcode.com/problems/longest-continuous-increasing-subsequence/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java E01_LongestContinuousIncreasing.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest strictly increasing CONTIGUOUS subarray.
 *      [1,3,5,4,7] -> 3 ([1,3,5])        [2,2,2,2,2] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    The warm-up for LIS: dp[i] = length of the increasing run ending at i. Because it must be
 *    contiguous, the only candidate predecessor is i−1:  dp[i] = nums[i] > nums[i−1] ? dp[i−1] + 1 : 1.
 *    (LIS drops the contiguity, so j ranges over ALL earlier indices.)
 *
 *  APPROACH 1 · CHECK EVERY SUBARRAY                     Time O(n^2)
 *  APPROACH 2 · ONE PASS dp WITH A RUNNING LENGTH (best) Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The run ending at i extends the run ending at i−1 if nums[i] is bigger; otherwise it restarts at 1."
 *
 *  EDGE CASES   single element; equal neighbours break the run.
 * ============================================================================
 */

import java.util.*;

public class E01_LongestContinuousIncreasing {

    static int brute(int[] a) { int best = 0; for (int i = 0; i < a.length; i++) { int j = i; while (j + 1 < a.length && a[j + 1] > a[j]) j++; best = Math.max(best, j - i + 1); } return best; }

    static int findLengthOfLCIS(int[] nums) {
        int run = 1, best = 1;
        for (int i = 1; i < nums.length; i++) { run = nums[i] > nums[i - 1] ? run + 1 : 1; best = Math.max(best, run); }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, findLengthOfLCIS(new int[]{1, 3, 5, 4, 7}));
        check("example 2", 1, findLengthOfLCIS(new int[]{2, 2, 2, 2, 2}));
        Random r = new Random(470);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 0, 6); same("random", brute(a), findLengthOfLCIS(a)); }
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
