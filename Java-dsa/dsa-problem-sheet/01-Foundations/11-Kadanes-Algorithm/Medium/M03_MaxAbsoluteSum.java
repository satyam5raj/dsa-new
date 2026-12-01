/*
 * ============================================================================
 *  MEDIUM 03 : MAXIMUM ABSOLUTE SUM OF ANY SUBARRAY           LeetCode #1749
 *  https://leetcode.com/problems/maximum-absolute-sum-of-any-subarray/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java M03_MaxAbsoluteSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the maximum of |sum| over all subarrays (the empty subarray counts as 0).
 *      [1,-3,2,3,-4] -> 5  ([2,3])        [2,-5,1,-4,3,-2] -> 8  ([-5,1,-4])
 *
 *  HOW TO THINK ABOUT IT
 *    The biggest |sum| is either the biggest positive sum or the most negative
 *    sum -> run Kadane for max AND for min, answer = max(maxSum, -minSum).
 *
 *    Even simpler with prefix sums: any subarray sum = pre[j] - pre[i], so the
 *    largest |difference| is (max prefix) - (min prefix), including pre = 0.
 *
 *      nums     2  -5   1  -4   3  -2
 *      prefix 0  2  -3  -2  -6  -3  -5      max 2, min -6  -> 8
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays -> O(n^2).
 *    2. Two Kadanes (max and min) -> O(n).
 *    3. Prefix max - prefix min -> O(n), shortest code.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · MAX KADANE AND MIN KADANE                 Time O(n)    Space O(1)
 *  APPROACH 3 · MAX PREFIX - MIN PREFIX (best)            Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    |sum| is maximised at one of two extremes, each a one-pass Kadane. The prefix
 *    view goes further: order doesn't even matter for |pre[j] - pre[i]|.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Every subarray, take the absolute sum: O(n^2)."
 *    Kadane: "The answer is the larger of the maximum subarray sum and the negated
 *             minimum subarray sum; Kadane finds both in one pass."
 *    Prefix: "Every subarray sum is a difference of two prefix sums; the largest absolute
 *             difference is max prefix minus min prefix, with the empty prefix 0 included."
 *
 *  EDGE CASES   all positive (whole array); all negative.
 * ============================================================================
 */

import java.util.*;

public class M03_MaxAbsoluteSum {

    static int maxAbsoluteSumBrute(int[] a) {
        int best = 0;
        for (int l = 0; l < a.length; l++) {
            int s = 0;
            for (int r = l; r < a.length; r++) best = Math.max(best, Math.abs(s += a[r]));
        }
        return best;
    }

    static int maxAbsoluteSumKadane(int[] a) {
        int curMax = 0, curMin = 0, best = 0;
        for (int x : a) {
            curMax = Math.max(x, curMax + x);
            curMin = Math.min(x, curMin + x);
            best = Math.max(best, Math.max(curMax, -curMin));
        }
        return best;
    }

    static int maxAbsoluteSum(int[] a) {
        int pre = 0, maxPre = 0, minPre = 0;
        for (int x : a) {
            pre += x;
            maxPre = Math.max(maxPre, pre);
            minPre = Math.min(minPre, pre);
        }
        return maxPre - minPre;
    }

    public static void main(String[] args) {
        check("[1,-3,2,3,-4]", 5, maxAbsoluteSum(new int[]{1, -3, 2, 3, -4}));
        check("[2,-5,1,-4,3,-2]", 8, maxAbsoluteSum(new int[]{2, -5, 1, -4, 3, -2}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -6, 6);
            int want = maxAbsoluteSumBrute(a);
            same("kadane", want, maxAbsoluteSumKadane(a));
            same("prefix " + Arrays.toString(a), want, maxAbsoluteSum(a));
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
