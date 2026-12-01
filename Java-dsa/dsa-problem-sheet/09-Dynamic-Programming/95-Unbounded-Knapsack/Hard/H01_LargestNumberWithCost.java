/*
 * ============================================================================
 *  HARD 01 : FORM LARGEST INTEGER WITH DIGITS THAT ADD UP TO TARGET   LeetCode #1449
 *  https://leetcode.com/problems/form-largest-integer-with-digits-that-add-up-to-target/
 *  Stage 9 · Pattern 95 · Unbounded Knapsack
 *  Run:  java H01_LargestNumberWithCost.java
 * ============================================================================
 *
 *  PROBLEM
 *    Painting digit d+1 costs cost[d]. Total cost must be EXACTLY target (<= 5000). Return the largest
 *    integer you can paint (as a string, no '0' digits), or "0" if impossible.
 *      cost [4,3,2,5,6,7,2,5,5], target 9 -> "7772"
 *      cost [7,6,5,5,5,6,8,7,8], target 12 -> "85"
 *      cost [2,4,6,2,4,6,4,4,4], target 5 -> "0"
 *
 *  HOW TO THINK ABOUT IT
 *    A larger number = MORE digits first, then lexicographically larger. So:
 *      1. Unbounded knapsack: cnt[t] = max number of digits with total cost exactly t (−∞ if impossible).
 *      2. Rebuild greedily from the most significant position: try digits 9 down to 1; take d if
 *         cnt[t − cost[d]] == cnt[t] − 1 (it keeps the maximum length achievable). Repeat until t = 0.
 *    Digits within the answer end up in non-increasing order automatically.
 *
 *  APPROACH 1 · ENUMERATE DIGIT MULTISETS (non-increasing strings), keep the largest   exponential
 *  APPROACH 2 · MAX-COUNT UNBOUNDED KNAPSACK + GREEDY REBUILD (best)   Time O(9 · target)  Space O(target)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Length dominates value, so first I find the maximum digit count for every exact cost — unbounded
 *     knapsack with value 1. Then I construct the answer from the left, choosing the biggest digit that
 *     still allows the remaining cost to reach the remaining maximum length."
 *
 *  EDGE CASES   unreachable target -> "0"; several digits with equal cost (prefer the larger digit).
 * ============================================================================
 */

import java.util.*;

public class H01_LargestNumberWithCost {

    static String best;
    static String brute(int[] cost, int target) { best = "0"; dfs(cost, target, 9, new StringBuilder()); return best; }
    private static void dfs(int[] cost, int left, int maxDigit, StringBuilder sb) {
        if (left == 0) { String s = sb.toString(); if (best.equals("0") || s.length() > best.length() || (s.length() == best.length() && s.compareTo(best) > 0)) best = s; return; }
        for (int d = maxDigit; d >= 1; d--) if (cost[d - 1] <= left) { sb.append(d); dfs(cost, left - cost[d - 1], d, sb); sb.setLength(sb.length() - 1); }
    }

    static String largestNumber(int[] cost, int target) {
        int[] cnt = new int[target + 1];
        Arrays.fill(cnt, Integer.MIN_VALUE); cnt[0] = 0;
        for (int d = 0; d < 9; d++)
            for (int t = cost[d]; t <= target; t++)
                if (cnt[t - cost[d]] != Integer.MIN_VALUE) cnt[t] = Math.max(cnt[t], cnt[t - cost[d]] + 1);
        if (cnt[target] < 0) return "0";
        StringBuilder sb = new StringBuilder();
        for (int t = target; t > 0; )
            for (int d = 8; d >= 0; d--)
                if (cost[d] <= t && cnt[t - cost[d]] == cnt[t] - 1) { sb.append(d + 1); t -= cost[d]; break; }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("example 1", "7772", largestNumber(new int[]{4, 3, 2, 5, 6, 7, 2, 5, 5}, 9));
        check("example 2", "85", largestNumber(new int[]{7, 6, 5, 5, 5, 6, 8, 7, 8}, 12));
        check("example 3", "0", largestNumber(new int[]{2, 4, 6, 2, 4, 6, 4, 4, 4}, 5));
        Random r = new Random(456);
        for (int t = 0; t < 300; t++) { int[] c = randArray(r, 9, 2, 9); int target = 1 + r.nextInt(16); same("random", brute(c, target), largestNumber(c, target)); }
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
