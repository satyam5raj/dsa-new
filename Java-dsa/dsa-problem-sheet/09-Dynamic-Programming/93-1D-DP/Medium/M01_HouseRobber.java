/*
 * ============================================================================
 *  MEDIUM 01 : HOUSE ROBBER  (revisited as 1D DP)             LeetCode #198
 *  https://leetcode.com/problems/house-robber/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java M01_HouseRobber.java
 *  Full write-up (take/skip recursion, memo, two vars): 09-Dynamic-Programming/90-Recursion-to-Memoization/Medium/M02_HouseRobber.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The template 1D DP over prefixes: dp[i] = best using the first i houses.
 *        dp[i] = max(dp[i−1], dp[i−2] + nums[i−1]),   dp[0] = 0, dp[1] = nums[0]
 *    "Last decision": either house i−1 isn't robbed (dp[i−1]) or it is (then i−2 is the last free one).
 *      [1,2,3,1] -> 4      [2,7,9,3,1] -> 12
 *
 *  APPROACH 1 · TAKE/SKIP RECURSION                      Time O(φ^n)
 *  APPROACH 2 · dp OVER PREFIXES                         Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Best over the first i houses: either I skip house i−1, or rob it and fall back to the best over
 *     the first i−2."
 * ============================================================================
 */

import java.util.*;

public class M01_HouseRobber {

    static int plain(int[] a, int i) { return i >= a.length ? 0 : Math.max(plain(a, i + 1), a[i] + plain(a, i + 2)); }

    static int rob(int[] nums) {
        int n = nums.length; int[] dp = new int[n + 1]; dp[1] = nums[0];
        for (int i = 2; i <= n; i++) dp[i] = Math.max(dp[i - 1], dp[i - 2] + nums[i - 1]);
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 4, rob(new int[]{1, 2, 3, 1}));
        check("example 2", 12, rob(new int[]{2, 7, 9, 3, 1}));
        Random r = new Random(438);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 0, 40); same("random", plain(a, 0), rob(a)); }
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
