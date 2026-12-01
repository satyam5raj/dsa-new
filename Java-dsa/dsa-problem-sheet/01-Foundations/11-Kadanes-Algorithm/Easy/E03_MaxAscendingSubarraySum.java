/*
 * ============================================================================
 *  EASY 03 : MAXIMUM ASCENDING SUBARRAY SUM                   LeetCode #1800
 *  https://leetcode.com/problems/maximum-ascending-subarray-sum/
 *  Stage 1 · Pattern 11 · Kadane's Algorithm
 *  Run:  java E03_MaxAscendingSubarraySum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Positive integers. Return the max sum of a STRICTLY increasing contiguous
 *    subarray.   [10,20,30,5,10,50] -> 65   ([5,10,50])
 *
 *  HOW TO THINK ABOUT IT
 *    Kadane with a different "restart" rule: you must restart whenever the
 *    sequence stops ascending (and since values are positive, you always extend
 *    when allowed).
 *
 *      x     10  20  30   5  10  50
 *      cur   10  30  60   5  15  65     (restart at 5 because 5 <= 30)
 *      best  10  30  60  60  60  65
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: each start, extend while increasing -> O(n^2).
 *    2. One pass: cur = x if x <= prev else cur + x.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)  Space O(1)
 *  APPROACH 2 · KADANE-STYLE RESTART (best)               Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Ascending runs never overlap, so each element belongs to exactly one run;
 *    restarting at a run boundary loses nothing.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each index extend while strictly increasing: O(n^2)."
 *    Pass:  "Keep the sum of the current ascending run; if the next value isn't larger,
 *            start a new run with it. Track the best run sum. O(n)."
 *
 *  EDGE CASES   equal neighbours break the run (strict); single element.
 * ============================================================================
 */

import java.util.*;

public class E03_MaxAscendingSubarraySum {

    static int maxAscendingSumBrute(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            int s = a[i];
            best = Math.max(best, s);
            for (int j = i + 1; j < a.length && a[j] > a[j - 1]; j++) best = Math.max(best, s += a[j]);
        }
        return best;
    }

    static int maxAscendingSum(int[] a) {
        int cur = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            cur = a[i] > a[i - 1] ? cur + a[i] : a[i];   // extend or restart
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[10,20,30,5,10,50]", 65, maxAscendingSum(new int[]{10, 20, 30, 5, 10, 50}));
        check("[10,20,30,40,50]", 150, maxAscendingSum(new int[]{10, 20, 30, 40, 50}));
        check("[12,17,15,13,10,11,12]", 33, maxAscendingSum(new int[]{12, 17, 15, 13, 10, 11, 12}));
        check("[3,3] equal breaks", 3, maxAscendingSum(new int[]{3, 3}));
        Random r = new Random(3);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 9);
            same(Arrays.toString(a), maxAscendingSumBrute(a), maxAscendingSum(a));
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
