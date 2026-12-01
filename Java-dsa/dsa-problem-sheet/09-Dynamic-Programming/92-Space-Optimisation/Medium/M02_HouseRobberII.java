/*
 * ============================================================================
 *  MEDIUM 02 : HOUSE ROBBER II                                LeetCode #213
 *  https://leetcode.com/problems/house-robber-ii/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java M02_HouseRobberII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Like House Robber, but the houses form a CIRCLE: the first and last are adjacent.
 *      [2,3,2] -> 3      [1,2,3,1] -> 4      [1,2,3] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    The first and last houses can't both be robbed, so at least one is excluded:
 *        answer = max(rob(houses 0..n−2), rob(houses 1..n−1))
 *    Each linear rob is the House Robber DP, whose row only needs the previous two values -> O(1) space.
 *
 *  APPROACH 1 · TRY EVERY SUBSET (no two adjacent, circular)   Time O(2^n · n)
 *  APPROACH 2 · TWO LINEAR DPs WITH ARRAYS                     Time O(n)  Space O(n)
 *  APPROACH 3 · TWO LINEAR DPs WITH TWO VARIABLES (best)       Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The circle only adds one constraint: not both ends. So I solve the straight-line problem twice —
 *     once without the first house and once without the last — and take the max. Each run keeps just
 *     two variables because each house only looks two back."
 *
 *  EDGE CASES   n = 1 -> nums[0] (both ranges would be empty otherwise); n = 2 -> max.
 * ============================================================================
 */

import java.util.*;

public class M02_HouseRobberII {

    static int brute(int[] a) {
        int n = a.length, best = 0;
        for (int m = 0; m < 1 << n; m++) {
            boolean ok = true; int s = 0;
            for (int i = 0; i < n && ok; i++) if ((m >> i & 1) == 1) { if (n > 1 && (m >> ((i + 1) % n) & 1) == 1) ok = false; s += a[i]; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }

    static int arrays(int[] a) {
        if (a.length == 1) return a[0];
        return Math.max(linearArray(a, 0, a.length - 2), linearArray(a, 1, a.length - 1));
    }
    private static int linearArray(int[] a, int lo, int hi) {
        int len = hi - lo + 1; int[] dp = new int[len + 1]; dp[1] = a[lo];
        for (int k = 2; k <= len; k++) dp[k] = Math.max(dp[k - 1], dp[k - 2] + a[lo + k - 1]);
        return dp[len];
    }

    static int rob(int[] nums) {
        if (nums.length == 1) return nums[0];
        return Math.max(linear(nums, 0, nums.length - 2), linear(nums, 1, nums.length - 1));
    }
    private static int linear(int[] a, int lo, int hi) {
        int prev2 = 0, prev1 = 0;                       // best up to i−2, best up to i−1
        for (int i = lo; i <= hi; i++) { int cur = Math.max(prev1, prev2 + a[i]); prev2 = prev1; prev1 = cur; }
        return prev1;
    }

    public static void main(String[] args) {
        check("example 1", 3, rob(new int[]{2, 3, 2}));
        check("example 2", 4, rob(new int[]{1, 2, 3, 1}));
        check("example 3", 3, rob(new int[]{1, 2, 3}));
        Random r = new Random(432);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 30); int want = brute(a); same("arrays", want, arrays(a)); same("two vars", want, rob(a)); }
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
