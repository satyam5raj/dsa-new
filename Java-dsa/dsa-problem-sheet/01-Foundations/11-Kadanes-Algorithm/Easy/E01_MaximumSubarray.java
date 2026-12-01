/*
 * ============================================================================
 *  EASY 01 : MAXIMUM SUBARRAY                                 LeetCode #53
 *  https://leetcode.com/problems/maximum-subarray/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java E01_MaximumSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the largest sum of a non-empty contiguous subarray.
 *      [-2,1,-3,4,-1,2,1,-5,4] -> 6   ([4,-1,2,1])      [-1] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    cur = best sum of a subarray ENDING at i. A negative cur can only hurt
 *    whatever comes next, so restart:
 *
 *      x      -2   1  -3   4  -1   2   1  -5   4
 *      cur    -2   1  -2   4   3   5   6   1   5
 *      best   -2   1   1   4   4   5   6   6   6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays with running sums -> O(n^2).
 *    2. Divide & conquer: best is in the left half, right half, or crosses the
 *       middle -> O(n log n). (They sometimes ask for this as a follow-up.)
 *    3. Kadane: extend or restart -> O(n), O(1).
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)      Space O(1)
 *  APPROACH 2 · DIVIDE AND CONQUER                        Time O(n log n)  Space O(log n)
 *  APPROACH 3 · KADANE (best)                             Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For each end we only need the best start, and that's decided by the
 *    previous end's answer: no need to look back further.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every start, extend with a running sum, track the max: O(n^2)."
 *    D&C:   "Split in half; the answer is the left best, right best, or the best sum
 *            crossing the middle, which I get by expanding outward: O(n log n)."
 *    Kadane:"At each index the best subarray ending here is either this element alone or
 *            the previous best plus this element. Track the max of those: O(n), O(1)."
 *
 *  EDGE CASES   all negative -> largest element (initialise with nums[0], not 0).
 * ============================================================================
 */

import java.util.*;

public class E01_MaximumSubarray {

    static int maxSubArrayBrute(int[] a) {
        int best = Integer.MIN_VALUE;
        for (int l = 0; l < a.length; l++) {
            int s = 0;
            for (int r = l; r < a.length; r++) best = Math.max(best, s += a[r]);
        }
        return best;
    }

    static int maxSubArrayDC(int[] a) { return dc(a, 0, a.length - 1); }
    private static int dc(int[] a, int lo, int hi) {
        if (lo == hi) return a[lo];
        int mid = (lo + hi) >>> 1;
        int leftBest = Integer.MIN_VALUE, s = 0;
        for (int i = mid; i >= lo; i--) leftBest = Math.max(leftBest, s += a[i]);     // best ending at mid
        int rightBest = Integer.MIN_VALUE; s = 0;
        for (int i = mid + 1; i <= hi; i++) rightBest = Math.max(rightBest, s += a[i]); // best starting at mid+1
        return Math.max(leftBest + rightBest, Math.max(dc(a, lo, mid), dc(a, mid + 1, hi)));
    }

    static int maxSubArray(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = Math.max(a[i], cur + a[i]);        // restart or extend
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[-2,1,-3,4,-1,2,1,-5,4]", 6, maxSubArray(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4}));
        check("[1]", 1, maxSubArray(new int[]{1}));
        check("[5,4,-1,7,8]", 23, maxSubArray(new int[]{5, 4, -1, 7, 8}));
        check("all negative", -1, maxSubArray(new int[]{-3, -1, -2}));
        Random r = new Random(1);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -8, 8);
            int want = maxSubArrayBrute(a);
            same("D&C", want, maxSubArrayDC(a));
            same("kadane " + Arrays.toString(a), want, maxSubArray(a));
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
