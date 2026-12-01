/*
 * ============================================================================
 *  MIXED 06 : MAXIMUM DIFFERENCE BETWEEN INCREASING ELEMENTS  LeetCode #2016
 *  https://leetcode.com/problems/maximum-difference-between-increasing-elements/
 *  Stage 1 · Mixed Test   ->  PATTERN: Running minimum (Kadane-style, = LC 121)
 *  Run:  java X06_MaxDifferenceIncreasingElements.java
 * ============================================================================
 *
 *  PROBLEM
 *    Max nums[j] - nums[i] with i < j and nums[i] < nums[j]; -1 if none.
 *      [7,1,5,4] -> 4     [9,4,3,2] -> -1     [1,5,2,10] -> 9
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Later minus earlier, maximise" is the stock problem (LC 121) in disguise.
 *    The difference: equal or decreasing gives -1, not 0.
 *
 *  HOW TO THINK ABOUT IT
 *      x       7  1  5  4
 *      minSoFar 7  1  1  1
 *      diff     -  -  4  3      -> 4   (only count diffs > 0)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all pairs i < j -> O(n^2).
 *    2. Running min -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)  Space O(1)
 *  APPROACH 2 · RUNNING MINIMUM (best)                    Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every i < j: O(n^2)."
 *    Best:  "For each j the best i is the minimum before it, so I keep a running min and
 *            update the answer when nums[j] is strictly bigger. It's the buy/sell stock
 *            problem, except the answer is −1 when there's no strict increase."
 *
 *  EDGE CASES   strictly decreasing -> -1; equal values only -> -1.
 * ============================================================================
 */

import java.util.*;

public class X06_MaxDifferenceIncreasingElements {

    static int maximumDifferenceBrute(int[] a) {
        int best = -1;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++) if (a[j] > a[i]) best = Math.max(best, a[j] - a[i]);
        return best;
    }

    static int maximumDifference(int[] a) {
        int min = a[0], best = -1;
        for (int j = 1; j < a.length; j++) {
            if (a[j] > min) best = Math.max(best, a[j] - min);
            min = Math.min(min, a[j]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[7,1,5,4]", 4, maximumDifference(new int[]{7, 1, 5, 4}));
        check("[9,4,3,2]", -1, maximumDifference(new int[]{9, 4, 3, 2}));
        check("[1,5,2,10]", 9, maximumDifference(new int[]{1, 5, 2, 10}));
        check("[3,3] equal", -1, maximumDifference(new int[]{3, 3}));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 2 + r.nextInt(9), 1, 9);
            same(Arrays.toString(a), maximumDifferenceBrute(a), maximumDifference(a));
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
