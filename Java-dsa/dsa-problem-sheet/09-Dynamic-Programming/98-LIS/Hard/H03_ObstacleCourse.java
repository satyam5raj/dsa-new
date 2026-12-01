/*
 * ============================================================================
 *  HARD 03 : FIND THE LONGEST VALID OBSTACLE COURSE AT EACH POSITION   LeetCode #1964
 *  https://leetcode.com/problems/find-the-longest-valid-obstacle-course-at-each-position/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java H03_ObstacleCourse.java
 * ============================================================================
 *
 *  PROBLEM
 *    For every i, the length of the longest NON-DECREASING subsequence of obstacles[0..i] that ENDS at
 *    index i. n <= 10^5.
 *      [1,2,3,2] -> [1,2,3,3]      [2,2,1] -> [1,2,1]      [3,1,5,6,4,2] -> [1,1,2,3,2,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly "LIS ending at each position", with ties allowed. Patience sorting gives it for free: the
 *    position where x lands in tails, plus 1, is the best chain ending at x. Non-decreasing means equal
 *    values may extend a chain -> use UPPER bound (first tail > x) instead of lower bound.
 *
 *  APPROACH 1 · O(n^2) DP (TLE at 10^5)                  Time O(n^2)
 *  APPROACH 2 · PATIENCE WITH UPPER BOUND (best)         Time O(n log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "When an obstacle is placed into the tails array, its index tells me how long the longest chain
 *     ending at it is. Because equal heights are allowed, I search for the first tail strictly greater
 *     than it."
 *
 *  EDGE CASES   all equal -> 1, 2, 3, ...; strictly decreasing -> all 1.
 * ============================================================================
 */

import java.util.*;

public class H03_ObstacleCourse {

    static int[] quadratic(int[] a) {
        int n = a.length; int[] dp = new int[n];
        for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (a[j] <= a[i]) dp[i] = Math.max(dp[i], dp[j] + 1); }
        return dp;
    }

    static int[] longestObstacleCourseAtEachPosition(int[] obstacles) {
        int n = obstacles.length; int[] tails = new int[n], ans = new int[n]; int len = 0;
        for (int i = 0; i < n; i++) {
            int x = obstacles[i], lo = 0, hi = len;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] <= x) lo = mid + 1; else hi = mid; }   // upper bound
            tails[lo] = x;
            if (lo == len) len++;
            ans[i] = lo + 1;
        }
        return ans;
    }

    public static void main(String[] args) {
        check("example 1", "[1, 2, 3, 3]", Arrays.toString(longestObstacleCourseAtEachPosition(new int[]{1, 2, 3, 2})));
        check("example 2", "[1, 2, 1]", Arrays.toString(longestObstacleCourseAtEachPosition(new int[]{2, 2, 1})));
        check("example 3", "[1, 1, 2, 3, 2, 2]", Arrays.toString(longestObstacleCourseAtEachPosition(new int[]{3, 1, 5, 6, 4, 2})));
        Random r = new Random(477);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 1, 6); same("random", Arrays.toString(quadratic(a)), Arrays.toString(longestObstacleCourseAtEachPosition(a))); }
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
