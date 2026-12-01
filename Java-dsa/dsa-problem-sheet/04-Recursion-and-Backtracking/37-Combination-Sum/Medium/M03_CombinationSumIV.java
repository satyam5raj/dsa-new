/*
 * ============================================================================
 *  MEDIUM 03 : COMBINATION SUM IV                             LeetCode #377
 *  https://leetcode.com/problems/combination-sum-iv/
 *  Stage 4 · Pattern 37 · Combination Sum
 *  Run:  java M03_CombinationSumIV.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct positive nums, unlimited reuse. Count the SEQUENCES (order matters!)
 *    that sum to target.  (Despite the name, these are permutations.)
 *      nums [1,2,3], target 4 -> 7
 *      (1,1,1,1) (1,1,2) (1,2,1) (1,3) (2,1,1) (2,2) (3,1)
 *
 *  HOW TO THINK ABOUT IT
 *    Look at the FIRST number of the sequence: if it's x, the rest is any sequence
 *    summing to target - x.
 *        ways(t) = Σ_{x in nums, x <= t} ways(t - x),   ways(0) = 1
 *
 *      ways(0)=1  ways(1)=1  ways(2)=ways(1)+ways(0)=2  ways(3)=2+1+1=4  ways(4)=4+2+1=7
 *
 *    Contrast with Coin Change II (combinations, order doesn't matter): there the loop
 *    over COINS is outside and the loop over amounts inside. Here the amount loop is
 *    outside, so different orders are counted separately.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Recursion on the remaining target -> exponential (sub-targets repeat).
 *    2. Memoize ways(t) -> O(target · n).
 *    3. Bottom-up dp[0..target] -> O(target · n), no recursion.
 *    Follow-up (negative numbers): infinite sequences unless lengths are bounded.
 *
 *  APPROACH 1 · PLAIN RECURSION                           Time exponential
 *  APPROACH 2 · MEMOIZATION                               Time O(target · n)  Space O(target)
 *  APPROACH 3 · BOTTOM-UP DP (best)                       Time O(target · n)  Space O(target)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only target+1 distinct sub-problems exist; recursion re-solves them exponentially often.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "Choose the first number, then count sequences for the remaining sum."
 *    Memo:      "The answer depends only on the remaining sum, so cache it."
 *    DP:        "dp[0] = 1; for t from 1 to target, dp[t] = Σ dp[t − x] for x <= t. Because the
 *                outer loop is the amount, sequences in different orders are counted separately."
 *
 *  EDGE CASES   target smaller than every number -> 0; intermediate values can overflow int
 *               (LC guarantees the answer fits; use long or allow wraparound for unused states).
 * ============================================================================
 */

import java.util.*;

public class M03_CombinationSumIV {

    static int countRec(int[] nums, int t) {
        if (t == 0) return 1;
        int ways = 0;
        for (int x : nums) if (x <= t) ways += countRec(nums, t - x);
        return ways;
    }

    static int countMemo(int[] nums, int target) { long[] memo = new long[target + 1]; Arrays.fill(memo, -1); return (int) memo(nums, target, memo); }
    private static long memo(int[] nums, int t, long[] m) {
        if (t == 0) return 1;
        if (m[t] >= 0) return m[t];
        long w = 0;
        for (int x : nums) if (x <= t) w += memo(nums, t - x, m);
        return m[t] = w;
    }

    static int combinationSum4(int[] nums, int target) {
        long[] dp = new long[target + 1];
        dp[0] = 1;
        for (int t = 1; t <= target; t++)             // amount outside -> order matters
            for (int x : nums) if (x <= t) dp[t] += dp[t - x];
        return (int) dp[target];
    }

    public static void main(String[] args) {
        check("[1,2,3] t=4", 7, combinationSum4(new int[]{1, 2, 3}, 4));
        check("[9] t=3", 0, combinationSum4(new int[]{9}, 3));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            int[] nums = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(4), 1, 6)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int target = 1 + r.nextInt(14);
            int want = countRec(nums, target);
            same("memo", want, countMemo(nums, target));
            same("dp " + Arrays.toString(nums) + " t=" + target, want, combinationSum4(nums, target));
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
