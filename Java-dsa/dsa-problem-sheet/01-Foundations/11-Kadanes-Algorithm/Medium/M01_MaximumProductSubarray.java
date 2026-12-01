/*
 * ============================================================================
 *  MEDIUM 01 : MAXIMUM PRODUCT SUBARRAY                       LeetCode #152
 *  https://leetcode.com/problems/maximum-product-subarray/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java M01_MaximumProductSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the largest product of a contiguous subarray.
 *      [2,3,-2,4] -> 6       [-2,0,-1] -> 0       [-2,3,-4] -> 24
 *
 *  HOW TO THINK ABOUT IT
 *    With products, the SMALLEST (most negative) product ending at i-1 can become
 *    the LARGEST when multiplied by a negative number. So track both:
 *
 *      x       -2    3    -4
 *      maxEnd  -2    3    24   = max(-4, 3*-4, (-6)*-4)
 *      minEnd  -2   -6   -12
 *      best    -2    3    24
 *
 *    A zero resets both to 0 (any subarray through it has product 0).
 *
 *    Alternative trick: the answer is the max over prefix products and suffix
 *    products (restarting after zeros), because with an even count of negatives
 *    the whole segment wins, and with an odd count you drop up to the first or
 *    after the last negative.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays with a running product -> O(n^2).
 *    2. Ask: "why doesn't plain Kadane work?" — sign flips.
 *    3. Track max and min ending here -> O(n).
 *    4. Mention the prefix/suffix scan as an alternative.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · KADANE WITH MAX AND MIN (best)            Time O(n)    Space O(1)
 *  APPROACH 3 · PREFIX AND SUFFIX PRODUCTS                Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The best product ending at i only depends on the best AND worst products
 *    ending at i-1: two numbers carry everything needed.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Every subarray with a running product: O(n^2)."
 *    Kadane: "A negative number swaps the roles of max and min, so I keep both the
 *             largest and smallest product ending at each index. The new max is the
 *             largest of x, x·oldMax, x·oldMin; similarly for min. O(n), O(1)."
 *    Prefix: "Or scan left-to-right and right-to-left with running products, resetting
 *             after zeros; the answer is the max product seen in either direction."
 *
 *  EDGE CASES   zeros; a single negative; [-2] -> -2.
 * ============================================================================
 */

import java.util.*;

public class M01_MaximumProductSubarray {

    static int maxProductBrute(int[] a) {
        int best = Integer.MIN_VALUE;
        for (int l = 0; l < a.length; l++) {
            int p = 1;
            for (int r = l; r < a.length; r++) best = Math.max(best, p *= a[r]);
        }
        return best;
    }

    static int maxProduct(int[] a) {
        int maxEnd = a[0], minEnd = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            int x = a[i];
            int hi = Math.max(x, Math.max(x * maxEnd, x * minEnd));
            int lo = Math.min(x, Math.min(x * maxEnd, x * minEnd));
            maxEnd = hi; minEnd = lo;
            best = Math.max(best, maxEnd);
        }
        return best;
    }

    static int maxProductPrefixSuffix(int[] a) {
        int n = a.length, best = Integer.MIN_VALUE, pre = 1, suf = 1;
        for (int i = 0; i < n; i++) {
            pre = (pre == 0 ? 1 : pre) * a[i];           // restart after a zero
            suf = (suf == 0 ? 1 : suf) * a[n - 1 - i];
            best = Math.max(best, Math.max(pre, suf));
        }
        return best;
    }

    public static void main(String[] args) {
        check("[2,3,-2,4]", 6, maxProduct(new int[]{2, 3, -2, 4}));
        check("[-2,0,-1]", 0, maxProduct(new int[]{-2, 0, -1}));
        check("[-2,3,-4]", 24, maxProduct(new int[]{-2, 3, -4}));
        check("[-2]", -2, maxProduct(new int[]{-2}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), -4, 4);
            int want = maxProductBrute(a);
            same("kadane " + Arrays.toString(a), want, maxProduct(a));
            same("prefix/suffix " + Arrays.toString(a), want, maxProductPrefixSuffix(a));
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
