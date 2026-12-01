/*
 * ============================================================================
 *  EASY 03 : MONOTONIC ARRAY                                  LeetCode #896
 *  https://leetcode.com/problems/monotonic-array/
 *  Stage 1 · Pattern 02 · Array Traversal
 *  Run:  java E03_MonotonicArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return true if nums is entirely non-decreasing OR entirely non-increasing.
 *      [1,2,2,3] -> true    [6,5,4,4] -> true    [1,3,2] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Monotonic is a property of ADJACENT PAIRS. Look at each step's direction:
 *
 *       [1, 3, 2]     1→3 up   3→2 down     saw both "up" and "down" -> false
 *       [6, 5, 4, 4]  down, down, flat      never "up"               -> true
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: sort a copy ascending and a copy descending; compare to the input.
 *    2. Better: two passes — one checking non-decreasing, one non-increasing.
 *    3. Best: one pass with two flags, inc and dec. A rise kills dec, a fall
 *       kills inc. Answer = inc || dec. Can exit early when both are false.
 *
 *  APPROACH 1 · BRUTE FORCE — compare with sorted copies  Time O(n log n)  Space O(n)
 *  APPROACH 2 · TWO PASSES                                Time O(n)        Space O(1)
 *  APPROACH 3 · ONE PASS, TWO FLAGS (best)                Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorting answers a bigger question (the full order) than we asked. The
 *    property only involves neighbours, so a linear scan is enough.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "An array is monotonic if it equals its sorted version, ascending
 *            or descending: O(n log n) time, O(n) space."
 *    Two:   "Check every adjacent pair for <=, then for >=: O(n), O(1)."
 *    Flags: "One pass: any rise rules out decreasing, any fall rules out
 *            increasing; equal pairs keep both. Return inc || dec."
 *
 *  EDGE CASES   length 1 or all equal -> true.
 * ============================================================================
 */

import java.util.*;

public class E03_MonotonicArray {

    // APPROACH 1: compare with sorted copies — O(n log n)
    static boolean isMonotonicBrute(int[] nums) {
        int[] asc = nums.clone();
        Arrays.sort(asc);
        int n = nums.length;
        int[] desc = new int[n];
        for (int i = 0; i < n; i++) desc[i] = asc[n - 1 - i];
        return Arrays.equals(nums, asc) || Arrays.equals(nums, desc);
    }

    // APPROACH 2: two passes — O(n)
    static boolean isMonotonicTwoPass(int[] nums) {
        boolean inc = true, dec = true;
        for (int i = 1; i < nums.length; i++) if (nums[i] < nums[i - 1]) inc = false;
        for (int i = 1; i < nums.length; i++) if (nums[i] > nums[i - 1]) dec = false;
        return inc || dec;
    }

    // APPROACH 3: one pass, two flags — O(n), early exit
    static boolean isMonotonic(int[] nums) {
        boolean inc = true, dec = true;
        for (int i = 1; i < nums.length && (inc || dec); i++) {
            if (nums[i] > nums[i - 1]) dec = false;   // a rise rules out decreasing
            if (nums[i] < nums[i - 1]) inc = false;   // a fall rules out increasing
        }
        return inc || dec;
    }

    public static void main(String[] args) {
        check("[1,2,2,3]", true, isMonotonic(new int[]{1, 2, 2, 3}));
        check("[6,5,4,4]", true, isMonotonic(new int[]{6, 5, 4, 4}));
        check("[1,3,2]", false, isMonotonic(new int[]{1, 3, 2}));
        check("[5] single", true, isMonotonic(new int[]{5}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 0, 3);
            boolean want = isMonotonicBrute(a);
            same("one pass " + Arrays.toString(a), want, isMonotonic(a));
            same("two pass " + Arrays.toString(a), want, isMonotonicTwoPass(a));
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
