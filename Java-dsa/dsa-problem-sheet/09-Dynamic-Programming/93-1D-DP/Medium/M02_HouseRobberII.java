/*
 * ============================================================================
 *  MEDIUM 02 : HOUSE ROBBER II  (revisited as 1D DP)          LeetCode #213
 *  https://leetcode.com/problems/house-robber-ii/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java M02_HouseRobberII.java
 *  Full write-up (subsets, arrays, two variables): 09-Dynamic-Programming/92-Space-Optimisation/Medium/M02_HouseRobberII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    A circular constraint turned into linear 1D DPs: since house 0 and house n−1 can't both be robbed,
 *    answer = max(dp on [0, n−2], dp on [1, n−1]). "Break the circle by fixing one end" is a reusable
 *    trick for circular 1D DPs.
 *      [2,3,2] -> 3      [1,2,3,1] -> 4      [1,2,3] -> 3
 *
 *  APPROACH 1 · TRY BOTH "HOUSE 0 ROBBED / NOT" BY RECURSION   Time exponential
 *  APPROACH 2 · TWO LINEAR 1D DPs                              Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Exclude the first house or exclude the last house; each case is the ordinary House Robber."
 * ============================================================================
 */

import java.util.*;

public class M02_HouseRobberII {

    static int plain(int[] a, int i, int end) { return i > end ? 0 : Math.max(plain(a, i + 1, end), a[i] + plain(a, i + 2, end)); }
    static int brute(int[] a) { int n = a.length; if (n == 1) return a[0]; return Math.max(plain(a, 1, n - 1), a[0] + plain(a, 2, n - 2)); }   // house 0 skipped / robbed

    static int rob(int[] nums) {
        if (nums.length == 1) return nums[0];
        return Math.max(line(nums, 0, nums.length - 2), line(nums, 1, nums.length - 1));
    }
    private static int line(int[] a, int lo, int hi) { int p2 = 0, p1 = 0; for (int i = lo; i <= hi; i++) { int c = Math.max(p1, p2 + a[i]); p2 = p1; p1 = c; } return p1; }

    public static void main(String[] args) {
        check("example 1", 3, rob(new int[]{2, 3, 2}));
        check("example 2", 4, rob(new int[]{1, 2, 3, 1}));
        check("example 3", 3, rob(new int[]{1, 2, 3}));
        Random r = new Random(439);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(14), 0, 40); same("random", brute(a), rob(a)); }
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
