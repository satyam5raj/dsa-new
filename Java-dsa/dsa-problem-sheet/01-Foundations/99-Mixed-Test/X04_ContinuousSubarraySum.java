/*
 * ============================================================================
 *  MIXED 04 : CONTINUOUS SUBARRAY SUM                         LeetCode #523
 *  https://leetcode.com/problems/continuous-subarray-sum/
 *  Stage 1 · Mixed Test   ->  PATTERN: Prefix Sum mod k + first-index HashMap
 *  Run:  java X04_ContinuousSubarraySum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Is there a subarray of length >= 2 whose sum is a multiple of k?
 *      [23,2,4,6,7], k=6 -> true ([2,4])      [23,2,6,4,7], k=13 -> false
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Subarray sum is a multiple of k" -> equal prefix remainders (like LC 974).
 *    "Length >= 2" -> store the FIRST index of each remainder and check distance.
 *
 *  HOW TO THINK ABOUT IT
 *      nums     23   2   4   6   7       k = 6
 *      prefix 0  23  25  29  35  42
 *      mod 6  0   5   1   5   5   0
 *      first: 0→-1, 5→0, 1→1;   i=2 mod 5 seen at 0 -> length 2 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subarray of length >= 2 with a running sum -> O(n^2).
 *    2. Remainder of prefix sums; same remainder at distance >= 2 -> true. Seed
 *       {0: -1} so a prefix itself can be the answer.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX MOD + FIRST INDEX (best)           Time O(n)    Space O(min(n,k))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every start, extend, test sum % k for length >= 2: O(n^2)."
 *    Best:  "Two prefix sums with the same remainder bound a multiple of k. I map each
 *            remainder to the first index it appeared (0 at −1). If the same remainder
 *            appears again at least 2 positions later, return true. Keeping the FIRST
 *            index maximises the length. O(n)."
 *
 *  EDGE CASES   [0,0] -> true; [0], k=1 -> false (length 1); k = 1 with length >= 2.
 * ============================================================================
 */

import java.util.*;

public class X04_ContinuousSubarraySum {

    static boolean checkSubarraySumBrute(int[] a, int k) {
        for (int l = 0; l < a.length; l++) {
            long s = a[l];
            for (int r = l + 1; r < a.length; r++) if ((s += a[r]) % k == 0) return true;
        }
        return false;
    }

    static boolean checkSubarraySum(int[] a, int k) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);
        int mod = 0;
        for (int i = 0; i < a.length; i++) {
            mod = (mod + a[i]) % k;                       // values are non-negative here
            Integer f = first.putIfAbsent(mod, i);
            if (f != null && i - f >= 2) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        check("[23,2,4,6,7] k=6", true, checkSubarraySum(new int[]{23, 2, 4, 6, 7}, 6));
        check("[23,2,6,4,7] k=6", true, checkSubarraySum(new int[]{23, 2, 6, 4, 7}, 6));
        check("[23,2,6,4,7] k=13", false, checkSubarraySum(new int[]{23, 2, 6, 4, 7}, 13));
        check("[0] k=1 (too short)", false, checkSubarraySum(new int[]{0}, 1));
        check("[5,0,0,0] k=3", true, checkSubarraySum(new int[]{5, 0, 0, 0}, 3));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), 0, 9);
            int k = 1 + r.nextInt(8);
            same(Arrays.toString(a) + " k=" + k, checkSubarraySumBrute(a, k), checkSubarraySum(a, k));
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
