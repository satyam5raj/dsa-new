/*
 * ============================================================================
 *  HARD 02 : SPLIT ARRAY WITH SAME AVERAGE                    LeetCode #805
 *  https://leetcode.com/problems/split-array-with-same-average/
 *  Stage 9 · Pattern 96 · Subset Sum
 *  Run:  java H02_SplitArraySameAverage.java
 * ============================================================================
 *
 *  PROBLEM
 *    Move each element of nums (n <= 30, values <= 10^4) into A or B, both non-empty, so that
 *    average(A) == average(B).
 *      [1,2,3,4,5,6,7,8] -> true ([1,4,5,8] and [2,3,6,7])      [3,1] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    avg(A) == avg(B) <=> avg(A) == avg(nums). A subset of size k must have sum k·S/n, and k·S must be
 *    divisible by n. Only k <= n/2 is needed (else take the complement).
 *    Subset sum WITH A SIZE dimension: reach[k] = set of sums achievable with exactly k elements, stored
 *    as a bitmask (BigInteger / long[]): for each x, for k downward: reach[k+1] |= reach[k] << x.
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n · n)
 *  APPROACH 2 · REACHABLE SUMS PER SIZE (bitmask per k)  Time O(n^2 · S / 64)
 *  (Also possible: meet in the middle like LC 2035.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Equal averages means A has the overall average. So I need some k (1..n/2) with a k-element subset
 *     summing to k·S/n. I track, for each size, the set of reachable sums as a bitmask, shifting by each
 *     element's value."
 *
 *  EDGE CASES   n = 1 -> false; all equal -> true (n >= 2).
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class H02_SplitArraySameAverage {

    static boolean brute(int[] a) {
        int n = a.length; long S = 0; for (int x : a) S += x;
        for (int m = 1; m < (1 << n) - 1; m++) { long s = 0; int k = Integer.bitCount(m); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s += a[i]; if (s * n == S * k) return true; }
        return false;
    }

    static boolean splitArraySameAverage(int[] nums) {
        int n = nums.length; int S = 0; for (int x : nums) S += x;
        boolean someK = false;
        for (int k = 1; k <= n / 2; k++) if ((long) k * S % n == 0) someK = true;
        if (!someK) return false;                                          // quick prune
        BigInteger[] reach = new BigInteger[n / 2 + 1];
        Arrays.fill(reach, BigInteger.ZERO); reach[0] = BigInteger.ONE;    // size 0: sum 0
        for (int x : nums)
            for (int k = n / 2 - 1; k >= 0; k--) reach[k + 1] = reach[k + 1].or(reach[k].shiftLeft(x));
        for (int k = 1; k <= n / 2; k++)
            if ((long) k * S % n == 0 && reach[k].testBit((int) ((long) k * S / n))) return true;
        return false;
    }

    public static void main(String[] args) {
        check("example 1", true, splitArraySameAverage(new int[]{1, 2, 3, 4, 5, 6, 7, 8}));
        check("example 2", false, splitArraySameAverage(new int[]{3, 1}));
        Random r = new Random(462);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 20); same("random", brute(a), splitArraySameAverage(a)); }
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
