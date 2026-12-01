/*
 * ============================================================================
 *  MIXED 08 : PARTITION ARRAY FOR MAXIMUM SUM                 LeetCode #1043
 *  https://leetcode.com/problems/partition-array-for-maximum-sum/
 *  Stage 9 · Mixed Test   ->  PATTERN: partition DP over prefixes
 *  Run:  java X08_PartitionMaxSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Split arr (n <= 500) into contiguous pieces of length at most k; every element of a piece becomes the
 *    piece's maximum. Maximise the resulting sum.
 *      [1,15,7,9,2,5,10], k 3 -> 84 ([15,15,15,9,10,10,10])
 *      [1,4,1,5,7,3,6,1,9,9,3], k 4 -> 83      [1], k 1 -> 1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Cut into contiguous pieces with a per-piece score" -> dp over prefixes, try every possible LAST piece:
 *        dp[i] = max over L = 1..k of dp[i − L] + L · max(arr[i−L .. i−1])
 *    Maintain the running max while L grows.
 *
 *  APPROACH 1 · RECURSION OVER THE FIRST PIECE           Time exponential (all ways to cut)
 *  APPROACH 2 · PREFIX PARTITION DP (pattern)            Time O(n · k)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The last piece has length 1..k; its value is its length times its max, and the rest is a smaller
 *     instance. Growing the last piece leftward lets me keep its max in O(1)."
 *
 *  EDGE CASES   k >= n -> n · max; k = 1 -> sum.
 * ============================================================================
 */

import java.util.*;

public class X08_PartitionMaxSum {

    static int plain(int[] a, int k, int i) { if (i == a.length) return 0; int best = 0, mx = 0; for (int L = 1; L <= k && i + L <= a.length; L++) { mx = Math.max(mx, a[i + L - 1]); best = Math.max(best, L * mx + plain(a, k, i + L)); } return best; }

    static int maxSumAfterPartitioning(int[] arr, int k) {
        int n = arr.length; int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int mx = 0;
            for (int L = 1; L <= k && L <= i; L++) { mx = Math.max(mx, arr[i - L]); dp[i] = Math.max(dp[i], dp[i - L] + L * mx); }
        }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 84, maxSumAfterPartitioning(new int[]{1, 15, 7, 9, 2, 5, 10}, 3));
        check("example 2", 83, maxSumAfterPartitioning(new int[]{1, 4, 1, 5, 7, 3, 6, 1, 9, 9, 3}, 4));
        check("example 3", 1, maxSumAfterPartitioning(new int[]{1}, 1));
        Random r = new Random(554);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 20); int k = 1 + r.nextInt(4); same("random", plain(a, k, 0), maxSumAfterPartitioning(a, k)); }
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
