/*
 * ============================================================================
 *  HARD 01 : TRAPPING RAIN WATER                              LeetCode #42
 *  https://leetcode.com/problems/trapping-rain-water/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java H01_TrappingRainWater.java
 * ============================================================================
 *
 *  PROBLEM
 *    Elevation map of bars (width 1). How much rain water is trapped?
 *      [0,1,0,2,1,0,1,3,2,1,2,1] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Water above bar i = min(tallest bar on its left, tallest on its right) - height[i].
 *
 *        3 │               █
 *        2 │       █ ≈ ≈ ≈ █ █ ≈ █
 *        1 │   █ ≈ █ █ ≈ █ █ █ █ █ █
 *          └─────────────────────────
 *            0 1 0 2 1 0 1 3 2 1 2 1      ≈ = trapped water (6 cells)
 *
 *    Two-pointer insight: if leftMax < rightMax, the water at L is decided by
 *    leftMax ALONE (the right side is at least rightMax, which is taller). So we
 *    can settle L and move it, without knowing the exact right max.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Write the per-bar formula.
 *    2. Brute: for each i scan left and right for the maxima -> O(n^2).
 *    3. Precompute leftMax[] and rightMax[] -> O(n) time, O(n) space.
 *    4. Two pointers: process the side with the smaller max -> O(1) space.
 *    5. (Also solvable with a monotonic stack, pattern 17: fills layer by layer.)
 *
 *  APPROACH 1 · BRUTE FORCE — scan both sides per bar     Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX / SUFFIX MAX ARRAYS                Time O(n)    Space O(n)
 *  APPROACH 3 · TWO POINTERS (best)                       Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute recomputes the maxima for every bar. Arrays compute them once.
 *    Two pointers notice we only need the SMALLER of the two maxima, and the side
 *    with the smaller running max already knows it.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Water at i is min(max left, max right) − height[i]; scanning for both
 *             maxima per bar is O(n^2)."
 *    Arrays: "Precompute prefix maxima and suffix maxima in two passes, then sum the
 *             formula: O(n) time and space."
 *    Two:    "Keep leftMax and rightMax with pointers from both ends. If leftMax is
 *             smaller, the left bar's water is leftMax − height[L], because the right
 *             side is guaranteed to be at least as tall; then move L. Otherwise do
 *             the same on the right. O(n) time, O(1) space."
 *
 *  EDGE CASES   fewer than 3 bars -> 0; strictly increasing -> 0; flat plateaus.
 * ============================================================================
 */

import java.util.*;

public class H01_TrappingRainWater {

    static int trapBrute(int[] h) {
        int water = 0;
        for (int i = 0; i < h.length; i++) {
            int lm = 0, rm = 0;
            for (int j = 0; j <= i; j++) lm = Math.max(lm, h[j]);
            for (int j = i; j < h.length; j++) rm = Math.max(rm, h[j]);
            water += Math.min(lm, rm) - h[i];
        }
        return water;
    }

    static int trapArrays(int[] h) {
        int n = h.length;
        if (n == 0) return 0;
        int[] lm = new int[n], rm = new int[n];
        lm[0] = h[0];
        for (int i = 1; i < n; i++) lm[i] = Math.max(lm[i - 1], h[i]);
        rm[n - 1] = h[n - 1];
        for (int i = n - 2; i >= 0; i--) rm[i] = Math.max(rm[i + 1], h[i]);
        int water = 0;
        for (int i = 0; i < n; i++) water += Math.min(lm[i], rm[i]) - h[i];
        return water;
    }

    static int trap(int[] h) {
        int L = 0, R = h.length - 1, leftMax = 0, rightMax = 0, water = 0;
        while (L < R) {
            leftMax = Math.max(leftMax, h[L]);
            rightMax = Math.max(rightMax, h[R]);
            if (leftMax < rightMax) water += leftMax - h[L++];   // left side is the limit
            else water += rightMax - h[R--];                     // right side is the limit
        }
        return water;
    }

    public static void main(String[] args) {
        check("[0,1,0,2,1,0,1,3,2,1,2,1]", 6, trap(new int[]{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}));
        check("[4,2,0,3,2,5]", 9, trap(new int[]{4, 2, 0, 3, 2, 5}));
        check("increasing", 0, trap(new int[]{1, 2, 3}));
        check("empty", 0, trap(new int[]{}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, r.nextInt(12), 0, 6);
            int want = trapBrute(a);
            same("arrays " + Arrays.toString(a), want, trapArrays(a));
            same("two pointers " + Arrays.toString(a), want, trap(a));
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
