/*
 * ============================================================================
 *  HARD 02 : COMBINATION SUM IV  (revisited as ordered coin change)   LeetCode #377
 *  https://leetcode.com/problems/combination-sum-iv/
 *  Stage 9 · Pattern 97 · Coin Change
 *  Run:  java H02_CombinationSumIV.java
 *  Full write-up (backtracking vs memo): 04-Recursion-and-Backtracking/37-Combination-Sum/Medium/M03_CombinationSumIV.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Despite the name, it counts ORDERED sequences (1+2 and 2+1 differ) — Coin Combinations I in LeetCode
 *    clothing. Amount in the outer loop:
 *        dp[a] = Σ over nums x <= a of dp[a − x],   dp[0] = 1
 *    Put it next to Coin Change II (518) — same numbers give different answers because of loop order.
 *      nums [1,2,3], target 4 -> 7      nums [9], target 3 -> 0
 *
 *  APPROACH 1 · RECURSION OVER THE NEXT NUMBER           Time exponential
 *  APPROACH 2 · AMOUNT-OUTER dp                          Time O(target · n)  Space O(target)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Order matters, so at each total any number can be the last one added: sum dp[a − x] over x. With the
 *     loops the other way round I'd be counting combinations instead (Coin Change II)."
 *
 *  EDGE CASES   LC guarantees the answer fits in a 32-bit int; intermediate dp values may overflow
 *               int — they're unused, so long + no mod is the safe choice here.
 * ============================================================================
 */

import java.util.*;

public class H02_CombinationSumIV {

    static long plain(int[] nums, int a) { if (a == 0) return 1; long w = 0; for (int x : nums) if (x <= a) w += plain(nums, a - x); return w; }

    static int combinationSum4(int[] nums, int target) {
        long[] dp = new long[target + 1]; dp[0] = 1;
        for (int a = 1; a <= target; a++)
            for (int x : nums) if (x <= a) dp[a] = Math.min(Long.MAX_VALUE / 2, dp[a] + dp[a - x]);   // clamp unused huge values
        return (int) dp[target];
    }

    static int combinationsInstead(int[] nums, int target) { int[] dp = new int[target + 1]; dp[0] = 1; for (int x : nums) for (int a = x; a <= target; a++) dp[a] += dp[a - x]; return dp[target]; }

    public static void main(String[] args) {
        check("example 1", 7, combinationSum4(new int[]{1, 2, 3}, 4));
        check("example 2", 0, combinationSum4(new int[]{9}, 3));
        check("coins-outer counts multisets instead (4)", 4, combinationsInstead(new int[]{1, 2, 3}, 4));
        Random r = new Random(469);
        for (int t = 0; t < 300; t++) { int[] a = r.ints(1 + r.nextInt(3), 1, 7).distinct().toArray(); int tg = 1 + r.nextInt(18); same("random", (int) plain(a, tg), combinationSum4(a, tg)); }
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
