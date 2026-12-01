/*
 * ============================================================================
 *  EASY 01 : MAXIMUM AVERAGE SUBARRAY I                       LeetCode #643
 *  https://leetcode.com/problems/maximum-average-subarray-i/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java E01_MaxAverageSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Find the contiguous subarray of length k with the maximum average.
 *      [1,12,-5,-6,50,3], k = 4 -> 12.75   ((12 - 5 - 6 + 50) / 4)
 *
 *  HOW TO THINK ABOUT IT
 *    Max average of length k = max SUM of length k, divided by k at the end.
 *    Slide the window: new sum = old sum + entering - leaving.
 *
 *      [ 1  12  -5  -6  50  3 ]
 *        └────────────┘          1+12-5-6 = 2
 *            └────────────┘      2 - 1 + 50 = 51   ← best
 *                └────────────┘  51 - 12 + 3 = 42
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each start, sum k elements -> O(n·k).
 *    2. Rolling sum -> O(n). Divide once at the end (fewer float operations).
 *    3. (Prefix sums would also give O(1) windows but need O(n) memory.)
 *
 *  APPROACH 1 · BRUTE FORCE — re-sum each window          Time O(n·k)  Space O(1)
 *  APPROACH 2 · PREFIX SUMS                               Time O(n)    Space O(n)
 *  APPROACH 3 · ROLLING SUM (best)                        Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Adjacent windows share k-1 elements; the rolling sum reuses them and only
 *    pays for the two elements that change.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Sum every window of size k: O(n·k)."
 *    Prefix: "Window sum = pre[i+k] − pre[i]: O(n) time, O(n) space."
 *    Rolling:"Keep the current window sum; slide by adding the new element and
 *             subtracting the one that left. O(n) time, O(1) space."
 *
 *  EDGE CASES   k == n; all negative numbers (initialise best with the first window).
 * ============================================================================
 */

import java.util.*;

public class E01_MaxAverageSubarray {

    static double findMaxAverageBrute(int[] a, int k) {
        double best = -Double.MAX_VALUE;
        for (int i = 0; i + k <= a.length; i++) {
            int s = 0;
            for (int j = i; j < i + k; j++) s += a[j];
            best = Math.max(best, (double) s / k);
        }
        return best;
    }

    static double findMaxAveragePrefix(int[] a, int k) {
        int[] pre = new int[a.length + 1];
        for (int i = 0; i < a.length; i++) pre[i + 1] = pre[i] + a[i];
        int best = Integer.MIN_VALUE;
        for (int i = 0; i + k <= a.length; i++) best = Math.max(best, pre[i + k] - pre[i]);
        return (double) best / k;
    }

    static double findMaxAverage(int[] a, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) sum += a[i];       // first window
        int best = sum;
        for (int r = k; r < a.length; r++) {
            sum += a[r] - a[r - k];                    // + entering, - leaving
            best = Math.max(best, sum);
        }
        return (double) best / k;
    }

    public static void main(String[] args) {
        check("[1,12,-5,-6,50,3] k=4", 12.75, findMaxAverage(new int[]{1, 12, -5, -6, 50, 3}, 4));
        check("[5] k=1", 5.0, findMaxAverage(new int[]{5}, 1));
        check("all negative", -2.0, findMaxAverage(new int[]{-3, -2, -5}, 1));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -10, 10);
            int k = 1 + r.nextInt(a.length);
            double want = findMaxAverageBrute(a, k);
            same("prefix " + Arrays.toString(a) + " k=" + k, want, findMaxAveragePrefix(a, k));
            same("rolling " + Arrays.toString(a) + " k=" + k, want, findMaxAverage(a, k));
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
