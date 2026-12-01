/*
 * ============================================================================
 *  MEDIUM 04 : FIND PEAK ELEMENT                              LeetCode #162
 *  https://leetcode.com/problems/find-peak-element/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java M04_FindPeakElement.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the index of ANY peak (strictly greater than its neighbours), with
 *    nums[-1] = nums[n] = -infinity and nums[i] != nums[i+1]. O(log n).
 *      [1,2,3,1] -> 2       [1,2,1,3,5,6,4] -> 1 or 5
 *
 *  HOW TO THINK ABOUT IT
 *    Stand at mid and look right:
 *      a[mid] < a[mid+1]  -> going uphill to the right; since the far end drops to
 *                            -inf, a peak MUST exist on the right -> lo = mid + 1
 *      a[mid] > a[mid+1]  -> mid or something to its left is a peak -> hi = mid
 *
 *            6
 *          5   4          mid at 3 (value 3): 3 < 5 -> go right
 *      2     3            mid at 5 (value 6): 6 > 4 -> hi = 5 -> peak
 *    1   1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear: first i with a[i] > a[i+1] (or the last index) -> O(n).
 *    2. Binary search on the slope -> O(log n). Explain why a peak must exist on
 *       the uphill side.
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(n)      Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON THE SLOPE (best)         Time O(log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The array isn't sorted, but the slope at mid guarantees a peak in one half, which
 *    is all binary search needs.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "The first index where the next value is smaller is a peak: O(n)."
 *    Binary: "If a[mid] < a[mid+1] I'm climbing, and because the edge is −∞ the climb must
 *             end at a peak on the right; otherwise mid is on a descent and a peak is at mid
 *             or to the left. Halving each time: O(log n)."
 *
 *  EDGE CASES   one element; strictly increasing (peak = last); strictly decreasing (peak = 0).
 * ============================================================================
 */

import java.util.*;

public class M04_FindPeakElement {

    static boolean isPeak(int[] a, int i) {
        return (i == 0 || a[i] > a[i - 1]) && (i == a.length - 1 || a[i] > a[i + 1]);
    }

    static int findPeakLinear(int[] a) {
        for (int i = 0; i + 1 < a.length; i++) if (a[i] > a[i + 1]) return i;
        return a.length - 1;
    }

    static int findPeakElement(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < a[mid + 1]) lo = mid + 1;   // uphill to the right
            else hi = mid;                            // downhill: peak at mid or left
        }
        return lo;
    }

    public static void main(String[] args) {
        check("[1,2,3,1]", 2, findPeakElement(new int[]{1, 2, 3, 1}));
        check("[1,2,1,3,5,6,4] is a peak", true, isPeak(new int[]{1, 2, 1, 3, 5, 6, 4}, findPeakElement(new int[]{1, 2, 1, 3, 5, 6, 4})));
        check("single", 0, findPeakElement(new int[]{7}));
        Random r = new Random(8);
        for (int t = 0; t < 600; t++) {
            int n = 1 + r.nextInt(12);
            int[] a = new int[n];
            a[0] = r.nextInt(10);
            for (int i = 1; i < n; i++) { do a[i] = r.nextInt(10); while (a[i] == a[i - 1]); }   // no equal neighbours
            same("linear is a peak", true, isPeak(a, findPeakLinear(a)));
            same("binary is a peak " + Arrays.toString(a), true, isPeak(a, findPeakElement(a)));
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
