/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST INCREASING SUBSEQUENCE                 LeetCode #300
 *  https://leetcode.com/problems/longest-increasing-subsequence/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java M01_LongestIncreasingSubsequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the longest STRICTLY increasing subsequence. n <= 2500 (follow-up: O(n log n)).
 *      [10,9,2,5,3,7,101,18] -> 4 ([2,3,7,101])      [0,1,0,3,2,3] -> 4      [7,7,7,7,7,7,7] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    dp[i] = LIS ending at i = 1 + max dp[j] over j < i with nums[j] < nums[i].
 *    Patience sorting: tails[k] = smallest tail value of any increasing subsequence of length k+1.
 *    tails is strictly increasing; for each x, replace the first tail >= x (lower bound) — or append.
 *        [10,9,2,5,3,7,101,18]:
 *        10 -> [10]; 9 -> [9]; 2 -> [2]; 5 -> [2,5]; 3 -> [2,3]; 7 -> [2,3,7]; 101 -> [2,3,7,101]; 18 -> [2,3,7,18]
 *    (tails is NOT an actual subsequence — only its length is meaningful.)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. O(n^2) dp, explained crisply. 2. Offer patience sorting for the follow-up, with the invariant.
 *
 *  APPROACH 1 · ALL SUBSEQUENCES                         Time O(2^n · n)
 *  APPROACH 2 · O(n^2) DP                                Time O(n^2)      Space O(n)
 *  APPROACH 3 · PATIENCE SORTING + BINARY SEARCH (best)  Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    For a given length only the SMALLEST possible tail matters (it's easiest to extend), and those
 *    smallest tails are sorted by length, so one binary search places each element.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:       "Longest chain ending at i is one more than the best chain ending at a smaller earlier value."
 *    Patience: "For every length I keep the smallest tail seen. A new number either extends the longest
 *               or improves the first tail that's >= it. The number of tails is the answer."
 *
 *  EDGE CASES   duplicates (strict -> lower bound); single element; decreasing array -> 1.
 * ============================================================================
 */

import java.util.*;

public class M01_LongestIncreasingSubsequence {

    static int brute(int[] a) {
        int best = 0;
        for (int m = 1; m < 1 << a.length; m++) { int prev = Integer.MIN_VALUE, cnt = 0; boolean ok = true; for (int i = 0; i < a.length && ok; i++) if ((m >> i & 1) == 1) { if (a[i] <= prev) ok = false; prev = a[i]; cnt++; } if (ok) best = Math.max(best, cnt); }
        return best;
    }

    static int quadratic(int[] a) {
        int n = a.length, best = 0; int[] dp = new int[n];
        for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
        return best;
    }

    static int lengthOfLIS(int[] nums) {
        int[] tails = new int[nums.length]; int len = 0;
        for (int x : nums) {
            int lo = 0, hi = len;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] < x) lo = mid + 1; else hi = mid; }
            tails[lo] = x;
            if (lo == len) len++;
        }
        return len;
    }

    public static void main(String[] args) {
        check("example 1", 4, lengthOfLIS(new int[]{10, 9, 2, 5, 3, 7, 101, 18}));
        check("example 2", 4, lengthOfLIS(new int[]{0, 1, 0, 3, 2, 3}));
        check("example 3", 1, lengthOfLIS(new int[]{7, 7, 7, 7, 7, 7, 7}));
        Random r = new Random(471);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 8); int want = brute(a); same("n^2", want, quadratic(a)); same("patience", want, lengthOfLIS(a)); }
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
