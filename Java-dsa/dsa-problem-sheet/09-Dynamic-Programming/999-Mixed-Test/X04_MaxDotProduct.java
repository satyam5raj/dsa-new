/*
 * ============================================================================
 *  MIXED 04 : MAX DOT PRODUCT OF TWO SUBSEQUENCES             LeetCode #1458
 *  https://leetcode.com/problems/max-dot-product-of-two-subsequences/
 *  Stage 9 · Mixed Test   ->  PATTERN: LCS-style two-sequence DP
 *  Run:  java X04_MaxDotProduct.java
 * ============================================================================
 *
 *  PROBLEM
 *    Choose NON-EMPTY subsequences of nums1 and nums2 of the same length; maximise their dot product.
 *    Lengths <= 500, values in [−1000, 1000].
 *      [2,1,-2,5],[3,0,-6] -> 18 ([2,−2]·[3,−6])      [3,-2],[2,-6,7] -> 21      [-1,-1],[1,1] -> -1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Two sequences, matched in order, skip freely -> LCS table. Differences: the "match" adds a product
 *    (possibly negative) and the result must be NON-EMPTY:
 *      dp[i][j] = max( a[i−1]·b[j−1] + max(0, dp[i−1][j−1]),   // pair them, optionally extend a previous match
 *                      dp[i−1][j], dp[i][j−1] )                  // skip one
 *      dp[0][*] = dp[*][0] = −∞  (no empty answers)
 *
 *  APPROACH 1 · RECURSION (pair / skip either)           Time O(2^(n+m))
 *  APPROACH 2 · LCS-STYLE TABLE (pattern)                Time O(n·m)  Space O(n·m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "It's LCS where a 'match' is pairing two elements and scores their product. The only twist is
 *     non-emptiness: I start from −infinity and allow a pair to start fresh (max with 0 for the prefix)."
 *
 *  EDGE CASES   all products negative -> the least negative single pair.
 * ============================================================================
 */

import java.util.*;

public class X04_MaxDotProduct {

    static final int NEG = Integer.MIN_VALUE / 2;

    static int plain(int[] a, int[] b, int i, int j, boolean any) {
        if (i == a.length || j == b.length) return any ? 0 : NEG;
        int pair = a[i] * b[j] + Math.max(0, plain(a, b, i + 1, j + 1, true));
        int best = Math.max(plain(a, b, i + 1, j, any), plain(a, b, i, j + 1, any));
        return Math.max(pair, best);
    }

    static int maxDotProduct(int[] nums1, int[] nums2) {
        int n = nums1.length, m = nums2.length; int[][] dp = new int[n + 1][m + 1];
        for (int[] row : dp) Arrays.fill(row, NEG);
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                int pair = nums1[i - 1] * nums2[j - 1] + Math.max(0, dp[i - 1][j - 1]);
                dp[i][j] = Math.max(pair, Math.max(dp[i - 1][j], dp[i][j - 1]));
            }
        return dp[n][m];
    }

    public static void main(String[] args) {
        check("example 1", 18, maxDotProduct(new int[]{2, 1, -2, 5}, new int[]{3, 0, -6}));
        check("example 2", 21, maxDotProduct(new int[]{3, -2}, new int[]{2, -6, 7}));
        check("example 3", -1, maxDotProduct(new int[]{-1, -1}, new int[]{1, 1}));
        Random r = new Random(551);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(6), -9, 9), b = randArray(r, 1 + r.nextInt(6), -9, 9); same("random", plain(a, b, 0, 0, false), maxDotProduct(a, b)); }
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
