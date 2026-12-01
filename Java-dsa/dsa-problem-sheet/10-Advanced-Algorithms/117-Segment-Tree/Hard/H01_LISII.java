/*
 * ============================================================================
 *  HARD 01 : LONGEST INCREASING SUBSEQUENCE II                LeetCode #2407
 *  https://leetcode.com/problems/longest-increasing-subsequence-ii/
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java H01_LISII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest STRICTLY increasing subsequence whose adjacent differences are at most k. n, values <= 10^5.
 *      [4,2,1,4,3,4,5,8,15], k 3 -> 5 ([1,3,4,5,8])      [7,4,5,1,8,12,4,7], k 5 -> 4      [1,5], k 1 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    dp over VALUES: best[v] = longest valid subsequence ending with value v (so far). For x:
 *        len = 1 + max(best[x − k .. x − 1]);   best[x] = max(best[x], len)
 *    A range-max query + point update per element -> segment tree over values 1..maxValue.
 *    (Patience sorting doesn't work: the difference bound breaks its exchange argument.)
 *
 *  APPROACH 1 · O(n^2) DP OVER INDICES                   Time O(n^2)
 *  APPROACH 2 · MAX SEGMENT TREE OVER VALUES (best)      Time O(n log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The previous element must have a value in [x − k, x − 1]. If I index the dp by value, that's a range
 *     maximum, and processing elements left to right makes the tree hold only earlier elements."
 *
 *  EDGE CASES   x − k < 1 (clip); duplicates (strictly increasing: the range excludes x itself).
 * ============================================================================
 */

import java.util.*;

public class H01_LISII {

    static int quadratic(int[] a, int k) { int n = a.length, best = 0; int[] dp = new int[n]; for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i] && a[i] - a[j] <= k) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); } return best; }

    static int lengthOfLIS(int[] nums, int k) {
        int max = 0; for (int x : nums) max = Math.max(max, x);
        int size = 1; while (size < max + 1) size <<= 1;
        int[] t = new int[2 * size]; int best = 0;
        for (int x : nums) {
            int lo = Math.max(1, x - k), hi = x - 1, q = 0;                     // query max over [lo, hi]
            for (int l = lo + size, r = hi + size + 1; l < r; l >>= 1, r >>= 1) { if ((l & 1) == 1) q = Math.max(q, t[l++]); if ((r & 1) == 1) q = Math.max(q, t[--r]); }
            int len = q + 1; best = Math.max(best, len);
            for (int i = x + size; i >= 1; i >>= 1) t[i] = Math.max(t[i], len);  // point "chmax" update
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 5, lengthOfLIS(new int[]{4, 2, 1, 4, 3, 4, 5, 8, 15}, 3));
        check("example 2", 4, lengthOfLIS(new int[]{7, 4, 5, 1, 8, 12, 4, 7}, 5));
        check("example 3", 1, lengthOfLIS(new int[]{1, 5}, 1));
        Random r = new Random(620);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(20), 1, 30); int k = 1 + r.nextInt(6); same("random", quadratic(a, k), lengthOfLIS(a, k)); }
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
