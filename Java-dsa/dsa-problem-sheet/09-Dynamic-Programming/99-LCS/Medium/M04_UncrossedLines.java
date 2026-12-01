/*
 * ============================================================================
 *  MEDIUM 04 : UNCROSSED LINES                                LeetCode #1035
 *  https://leetcode.com/problems/uncrossed-lines/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java M04_UncrossedLines.java
 * ============================================================================
 *
 *  PROBLEM
 *    Write nums1 and nums2 on two lines. Connect nums1[i] and nums2[j] with a straight line if equal; lines
 *    may not cross or share endpoints. Maximum number of lines.
 *      [1,4,2],[1,2,4] -> 2      [2,5,1,2,5],[10,5,2,1,5,2] -> 3      [1,3,7,1,7,5],[1,9,2,5,1] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Non-crossing lines = pairs (i1, j1), (i2, j2), ... with i increasing AND j increasing and equal
 *    values — that's precisely a common subsequence. Max lines = LCS(nums1, nums2).
 *    The skill being tested: recognising LCS in disguise.
 *
 *  APPROACH 1 · RECURSION                                Time O(2^(n+m))
 *  APPROACH 2 · LCS TABLE, ONE ROW (best)                Time O(n·m)  Space O(m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Lines don't cross exactly when the matched indices increase on both sides, so a set of lines is a
 *     common subsequence. The answer is the LCS length."
 *
 *  EDGE CASES   no equal values -> 0.
 * ============================================================================
 */

import java.util.*;

public class M04_UncrossedLines {

    static int plain(int[] a, int[] b, int i, int j) { if (i == 0 || j == 0) return 0; if (a[i - 1] == b[j - 1]) return 1 + plain(a, b, i - 1, j - 1); return Math.max(plain(a, b, i - 1, j), plain(a, b, i, j - 1)); }

    static int maxUncrossedLines(int[] nums1, int[] nums2) {
        int m = nums2.length; int[] dp = new int[m + 1];
        for (int x : nums1) { int diag = 0; for (int j = 1; j <= m; j++) { int up = dp[j]; dp[j] = x == nums2[j - 1] ? diag + 1 : Math.max(up, dp[j - 1]); diag = up; } }
        return dp[m];
    }

    public static void main(String[] args) {
        check("example 1", 2, maxUncrossedLines(new int[]{1, 4, 2}, new int[]{1, 2, 4}));
        check("example 2", 3, maxUncrossedLines(new int[]{2, 5, 1, 2, 5}, new int[]{10, 5, 2, 1, 5, 2}));
        check("example 3", 2, maxUncrossedLines(new int[]{1, 3, 7, 1, 7, 5}, new int[]{1, 9, 2, 5, 1}));
        Random r = new Random(482);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(8), 1, 4), b = randArray(r, 1 + r.nextInt(8), 1, 4); same("random", plain(a, b, a.length, b.length), maxUncrossedLines(a, b)); }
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
