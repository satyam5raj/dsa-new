/*
 * ============================================================================
 *  HARD 01 : SHORTEST COMMON SUPERSEQUENCE                    LeetCode #1092
 *  https://leetcode.com/problems/shortest-common-supersequence/
 *  Stage 9 · Pattern 99 · LCS
 *  Run:  java H01_ShortestCommonSupersequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the shortest string that has both str1 and str2 as subsequences (any one if several).
 *    Lengths <= 1000.
 *      "abac","cab" -> "cabac"        "aaaaaaaa","aaaaaaaa" -> "aaaaaaaa"
 *
 *  HOW TO THINK ABOUT IT
 *    Shared characters should be written ONCE; the most we can share is an LCS. So the length is
 *    n + m − LCS. To BUILD it, walk the LCS table back from (n, m):
 *      a[i−1] == b[j−1]          -> emit it once, go diagonal
 *      dp[i−1][j] >= dp[i][j−1]  -> emit a[i−1], go up   (it's not part of the LCS path here)
 *      else                      -> emit b[j−1], go left
 *    then emit the leftovers of whichever string isn't exhausted, and reverse.
 *
 *  APPROACH 1 · RECURSION ON LAST CHARACTERS (length only)   Time O(2^(n+m))
 *  APPROACH 2 · LCS TABLE + WALK BACK (best)                 Time O(n·m)  Space O(n·m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Every character of both strings must appear; the ones in a common subsequence can be shared, so the
 *     best share is an LCS. I build the LCS table and walk it backwards: matching characters are written
 *     once, everything else is written as I step past it."
 *
 *  EDGE CASES   identical strings -> the string; no common chars -> concatenation (any interleaving).
 * ============================================================================
 */

import java.util.*;

public class H01_ShortestCommonSupersequence {

    static int plainLen(String a, String b, int i, int j) {
        if (i == 0) return j; if (j == 0) return i;
        if (a.charAt(i - 1) == b.charAt(j - 1)) return 1 + plainLen(a, b, i - 1, j - 1);
        return 1 + Math.min(plainLen(a, b, i - 1, j), plainLen(a, b, i, j - 1));
    }

    static String shortestCommonSupersequence(String a, String b) {
        int n = a.length(), m = b.length(); int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) for (int j = 1; j <= m; j++) dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] + 1 : Math.max(dp[i - 1][j], dp[i][j - 1]);
        StringBuilder sb = new StringBuilder(); int i = n, j = m;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }
            else if (dp[i - 1][j] >= dp[i][j - 1]) sb.append(a.charAt(--i));
            else sb.append(b.charAt(--j));
        }
        while (i > 0) sb.append(a.charAt(--i));
        while (j > 0) sb.append(b.charAt(--j));
        return sb.reverse().toString();
    }

    static boolean isSub(String s, String t) { int i = 0; for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++; return i == s.length(); }

    public static void main(String[] args) {
        String e1 = shortestCommonSupersequence("abac", "cab");
        check("example 1 length", 5, e1.length());
        check("example 1 contains both", true, isSub("abac", e1) && isSub("cab", e1));
        check("example 2", "aaaaaaaa", shortestCommonSupersequence("aaaaaaaa", "aaaaaaaa"));
        Random r = new Random(484);
        for (int t = 0; t < 300; t++) {
            String a = randString(r, 1 + r.nextInt(8), "abc"), b = randString(r, 1 + r.nextInt(8), "abc");
            String got = shortestCommonSupersequence(a, b);
            same("shortest", plainLen(a, b, a.length(), b.length()), got.length());
            same("supersequence", true, isSub(a, got) && isSub(b, got));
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
