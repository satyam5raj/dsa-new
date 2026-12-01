/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM SUM CIRCULAR SUBARRAY  (revisited as a running balance)   LeetCode #918
 *  https://leetcode.com/problems/maximum-sum-circular-subarray/
 *  Stage 8 · Pattern 86 · Gas Station
 *  Run:  java M02_MaxSumCircularSubarray.java
 *  Full write-up (brute, prefix/suffix, Kadane max/min): 01-Foundations/11-Kadanes-Algorithm/Medium/M02_MaxSumCircularSubarray.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Kadane is the Gas Station reset rule applied to a running sum: when the running sum becomes
 *    negative it can only hurt what follows, so restart. On a circle, a wrapping best subarray =
 *    total − (the worst non-wrapping subarray), the same "complement" reasoning as Gas Station's total.
 *      [5,-3,5] -> 10   (wraps: 5 + 5)
 *
 *  APPROACH 1 · EVERY START, RUNNING SUM AROUND THE CIRCLE   Time O(n^2)
 *  APPROACH 2 · max(Kadane max, total − Kadane min)          Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Either the best subarray doesn't wrap (plain Kadane) or it does, and then the excluded part is the
 *     minimum subarray. If everything is negative, return the plain maximum."
 * ============================================================================
 */

import java.util.*;

public class M02_MaxSumCircularSubarray {

    static int brute(int[] a) { int n = a.length, best = Integer.MIN_VALUE; for (int s = 0; s < n; s++) { int sum = 0; for (int k = 0; k < n; k++) { sum += a[(s + k) % n]; best = Math.max(best, sum); } } return best; }

    static int maxSubarraySumCircular(int[] nums) {
        int total = 0, curMax = 0, bestMax = Integer.MIN_VALUE, curMin = 0, bestMin = Integer.MAX_VALUE;
        for (int x : nums) {
            total += x;
            curMax = Math.max(curMax + x, x); bestMax = Math.max(bestMax, curMax);
            curMin = Math.min(curMin + x, x); bestMin = Math.min(bestMin, curMin);
        }
        return bestMax < 0 ? bestMax : Math.max(bestMax, total - bestMin);
    }

    public static void main(String[] args) {
        check("example 1", 3, maxSubarraySumCircular(new int[]{1, -2, 3, -2}));
        check("example 2", 10, maxSubarraySumCircular(new int[]{5, -3, 5}));
        check("example 3", -2, maxSubarraySumCircular(new int[]{-3, -2, -3}));
        Random r = new Random(390);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), -10, 10); same("random", brute(a), maxSubarraySumCircular(a)); }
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
