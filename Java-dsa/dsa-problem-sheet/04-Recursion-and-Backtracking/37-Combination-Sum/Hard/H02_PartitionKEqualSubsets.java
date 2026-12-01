/*
 * ============================================================================
 *  HARD 02 : PARTITION TO K EQUAL SUM SUBSETS                 LeetCode #698
 *  https://leetcode.com/problems/partition-to-k-equal-sum-subsets/
 *  Stage 4 · Pattern 37 · Combination Sum
 *  Run:  java H02_PartitionKEqualSubsets.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can nums be split into k non-empty subsets with equal sums? n <= 16.
 *      [4,3,2,3,5,2,1], k=4 -> true   ((5),(1,4),(2,3),(2,3))      [1,2,3,4], k=3 -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Generalised Matchsticks (k buckets instead of 4). target = sum / k.
 *    Bucket-filling backtracking: place numbers (sorted descending) into buckets,
 *    never exceeding target, and skip a bucket whose current sum equals one already
 *    tried at this step. In particular if a number doesn't fit into an EMPTY bucket,
 *    it won't fit anywhere -> stop.
 *
 *    Bitmask DP: dp[mask] = fill level of the current bucket using elements in mask.
 *      reachable if some element i in mask has dp[mask without i] + nums[i] <= target.
 *
 *      [5,4,3,3,2,2,1], target 5:  5 | 4+1 | 3+2 | 3+2   ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Check sum % k == 0 and max <= target.
 *    2. Brute: all k^n assignments.
 *    3. Bucket backtracking with descending sort + duplicate-state pruning.
 *    4. Bitmask DP O(n · 2^n).
 *
 *  APPROACH 1 · BRUTE FORCE — all k^n assignments          Time O(k^n · n)
 *  APPROACH 2 · BUCKET BACKTRACKING + PRUNING              Time ≪ k^n in practice
 *  APPROACH 3 · BITMASK DP (best guarantee)                Time O(n · 2^n)  Space O(2^n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Buckets are interchangeable; treating equal-sum buckets as one state removes a
 *    factor of up to k! of symmetric work, and the DP caps everything at 2^n states.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every assignment of numbers to k groups."
 *    Back:  "Sort descending, place each number in a bucket that stays within target, skip
 *            buckets with an equal current sum, and if it can't go into an empty bucket, fail."
 *    DP:    "dp[mask] = sum of the partially filled bucket after using mask (mod target). Add an
 *            unused number that fits; the full mask with fill 0 means success."
 *
 *  EDGE CASES   k = 1 (always true); sum not divisible; an element bigger than target.
 * ============================================================================
 */

import java.util.*;

public class H02_PartitionKEqualSubsets {

    static boolean brute(int[] a, int k) {
        int n = a.length;
        long total = 1;
        for (int i = 0; i < n; i++) total *= k;
        for (long code = 0; code < total; code++) {
            int[] b = new int[k];
            long c = code;
            for (int i = 0; i < n; i++) { b[(int) (c % k)] += a[i]; c /= k; }
            boolean ok = true;
            for (int j = 1; j < k; j++) if (b[j] != b[0] || b[j] == 0) ok = false;
            if (k == 1 || (ok && b[0] > 0)) return true;
        }
        return false;
    }

    static boolean canPartitionKSubsets(int[] nums, int k) {
        int sum = Arrays.stream(nums).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        Integer[] a = Arrays.stream(nums).boxed().sorted(Collections.reverseOrder()).toArray(Integer[]::new);
        if (a[0] > target) return false;
        return fill(a, 0, new int[k], target);
    }
    private static boolean fill(Integer[] a, int i, int[] b, int target) {
        if (i == a.length) return true;
        for (int s = 0; s < b.length; s++) {
            if (b[s] + a[i] > target) continue;
            boolean dup = false;
            for (int p = 0; p < s; p++) if (b[p] == b[s]) { dup = true; break; }
            if (dup) continue;
            b[s] += a[i];
            if (fill(a, i + 1, b, target)) return true;
            b[s] -= a[i];
            if (b[s] == 0) break;                          // didn't work in an empty bucket: nowhere will
        }
        return false;
    }

    static boolean canPartitionDP(int[] a, int k) {
        int n = a.length, sum = Arrays.stream(a).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (dp[mask] < 0) continue;
            for (int i = 0; i < n; i++)
                if ((mask >> i & 1) == 0 && dp[mask] + a[i] <= target) dp[mask | 1 << i] = (dp[mask] + a[i]) % target;
        }
        return dp[(1 << n) - 1] == 0;
    }

    public static void main(String[] args) {
        check("[4,3,2,3,5,2,1] k=4", true, canPartitionKSubsets(new int[]{4, 3, 2, 3, 5, 2, 1}, 4));
        check("[1,2,3,4] k=3", false, canPartitionKSubsets(new int[]{1, 2, 3, 4}, 3));
        check("k=1", true, canPartitionKSubsets(new int[]{1, 5}, 1));
        Random r = new Random(5);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(7), 1, 6);
            int k = 1 + r.nextInt(Math.min(4, a.length));
            boolean want = brute(a, k);
            same("backtracking " + Arrays.toString(a) + " k=" + k, want, canPartitionKSubsets(a, k));
            same("dp", want, canPartitionDP(a, k));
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
