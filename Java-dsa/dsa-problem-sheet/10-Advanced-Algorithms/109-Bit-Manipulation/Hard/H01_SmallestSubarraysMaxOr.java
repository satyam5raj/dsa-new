/*
 * ============================================================================
 *  HARD 01 : SMALLEST SUBARRAYS WITH MAXIMUM BITWISE OR       LeetCode #2411
 *  https://leetcode.com/problems/smallest-subarrays-with-maximum-bitwise-or/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java H01_SmallestSubarraysMaxOr.java
 * ============================================================================
 *
 *  PROBLEM
 *    For every i, the length of the SHORTEST subarray starting at i whose OR equals the maximum OR of any
 *    subarray starting at i (= OR of nums[i..n−1]). n <= 10^5.
 *      [1,0,2,1,3] -> [3,3,2,2,1]        [1,2] -> [2,1]
 *
 *  HOW TO THINK ABOUT IT
 *    The max OR from i contains every bit that appears anywhere in nums[i..]. To get bit b we must extend at
 *    least to the NEAREST position >= i that has bit b. So scan from the right, keeping last[b] = nearest
 *    index >= i with bit b; the answer is max over bits present of (last[b] − i + 1), at least 1.
 *
 *  APPROACH 1 · FOR EACH i, EXTEND UNTIL THE OR STOPS GROWING TO THE MAX   Time O(n^2)
 *  APPROACH 2 · NEAREST POSITION OF EACH BIT, SCANNING RIGHT TO LEFT (best)   Time O(32n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every bit that exists to the right must be collected, and the cheapest way to collect bit b is its
 *     nearest occurrence. So the subarray must reach the farthest of those nearest occurrences. Scanning
 *     from the right keeps them up to date in O(32) per index."
 *
 *  EDGE CASES   zeros (answer 1 when nothing to the right adds bits).
 * ============================================================================
 */

import java.util.*;

public class H01_SmallestSubarraysMaxOr {

    static int[] brute(int[] a) {
        int n = a.length; int[] out = new int[n];
        for (int i = 0; i < n; i++) { int target = 0; for (int j = i; j < n; j++) target |= a[j]; int or = 0; for (int j = i; j < n; j++) { or |= a[j]; if (or == target) { out[i] = j - i + 1; break; } } }
        return out;
    }

    static int[] smallestSubarrays(int[] nums) {
        int n = nums.length; int[] last = new int[32], out = new int[n];
        Arrays.fill(last, -1);
        for (int i = n - 1; i >= 0; i--) {
            for (int b = 0; b < 32; b++) if ((nums[i] >> b & 1) == 1) last[b] = i;
            int far = i;
            for (int b = 0; b < 32; b++) if (last[b] >= 0) far = Math.max(far, last[b]);
            out[i] = far - i + 1;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[3, 3, 2, 2, 1]", Arrays.toString(smallestSubarrays(new int[]{1, 0, 2, 1, 3})));
        check("example 2", "[2, 1]", Arrays.toString(smallestSubarrays(new int[]{1, 2})));
        Random r = new Random(567);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 0, 16); same("random", Arrays.toString(brute(a)), Arrays.toString(smallestSubarrays(a))); }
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
