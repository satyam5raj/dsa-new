/*
 * ============================================================================
 *  EASY 02 : FIND THE SMALLEST DIVISOR GIVEN A THRESHOLD      LeetCode #1283
 *  https://leetcode.com/problems/find-the-smallest-divisor-given-a-threshold/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java E02_SmallestDivisor.java
 * ============================================================================
 *
 *  PROBLEM
 *    Choose a positive divisor d; sum of ceil(nums[i] / d) must be <= threshold.
 *    Return the smallest such d.   (threshold >= nums.length, so d = max works)
 *      [1,2,5,9], threshold 6 -> 5      (d=4 gives 1+1+2+3 = 7, d=5 gives 1+1+1+2 = 5)
 *
 *  HOW TO THINK ABOUT IT
 *    Bigger d -> every ceil() shrinks or stays -> the sum only goes DOWN.
 *    So "sum(d) <= threshold" is false…false true…true over d = 1..max(nums).
 *
 *      d     1   2   3   4   5   6
 *      sum  17  10   7   7   5   5     threshold 6 -> first d with sum <= 6 is 5
 *
 *    ceil(a / d) without floating point: (a + d - 1) / d.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try d = 1, 2, ... until the sum fits -> O(max · n).
 *    2. Binary search d in [1, max(nums)] -> O(n log max).
 *
 *  APPROACH 1 · BRUTE FORCE — try every divisor           Time O(max · n)      Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON d (best)                 Time O(n log max)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    max can be 10^6: a million O(n) checks vs about 20.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Increase d until the rounded-up sum is within the threshold."
 *    Binary: "The sum is non-increasing in d, so I binary search the first d whose sum is
 *             <= threshold, between 1 and max(nums). Each check is O(n): O(n log max)."
 *
 *  EDGE CASES   threshold == n (answer = max); all ones (answer = 1).
 * ============================================================================
 */

import java.util.*;

public class E02_SmallestDivisor {

    static long sumFor(int[] a, int d) { long s = 0; for (int x : a) s += (x + d - 1) / d; return s; }

    static int smallestDivisorBrute(int[] a, int threshold) {
        for (int d = 1; ; d++) if (sumFor(a, d) <= threshold) return d;
    }

    static int smallestDivisor(int[] a, int threshold) {
        int lo = 1, hi = Arrays.stream(a).max().getAsInt();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (sumFor(a, mid) <= threshold) hi = mid;     // mid works; try smaller
            else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[1,2,5,9] t=6", 5, smallestDivisor(new int[]{1, 2, 5, 9}, 6));
        check("[44,22,33,11,1] t=5", 44, smallestDivisor(new int[]{44, 22, 33, 11, 1}, 5));
        check("all ones", 1, smallestDivisor(new int[]{1, 1, 1}, 3));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 1, 40);
            int threshold = a.length + r.nextInt(60);
            same(Arrays.toString(a) + " t=" + threshold, smallestDivisorBrute(a, threshold), smallestDivisor(a, threshold));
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
