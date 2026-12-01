/*
 * ============================================================================
 *  MIXED 06 : COUNT NUMBER OF TEXTS                           LeetCode #2266
 *  https://leetcode.com/problems/count-number-of-texts/
 *  Stage 9 · Mixed Test   ->  PATTERN: 1D DP (Decode Ways with 3/4-letter keys)
 *  Run:  java X06_CountTexts.java
 * ============================================================================
 *
 *  PROBLEM
 *    Old phone keypad: pressing digit d k times types its k-th letter (keys 7 and 9 have 4 letters, keys
 *    2–6 and 8 have 3). Given the key presses (no pauses recorded), count the possible messages mod 1e9+7.
 *    |pressedKeys| <= 10^5.
 *      "22233" -> 8        "222222222222222222222222222222222222" -> 82876089
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Count the ways to cut a string into valid pieces" = Decode Ways. A piece is a run of the SAME digit
 *    of length 1..3 (1..4 for 7/9):
 *        dp[i] = Σ_{L=1..maxLen(s[i−1])} dp[i−L]   if s[i−L..i−1] are all the same digit
 *
 *  APPROACH 1 · RECURSION OVER THE FIRST PIECE           Time exponential
 *  APPROACH 2 · PREFIX DP (pattern)                      Time O(4n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The last letter typed used the last 1, 2, 3 (or 4) presses, all of the same key. Summing the ways for
 *     the shorter prefixes gives the count — Decode Ways with a different rule for valid pieces."
 *
 *  EDGE CASES   alternating digits -> 1; long runs of 7 or 9.
 * ============================================================================
 */

import java.util.*;

public class X06_CountTexts {

    static final int MOD = 1_000_000_007;

    static long plain(String s, int i) {
        if (i == s.length()) return 1;
        int max = s.charAt(i) == '7' || s.charAt(i) == '9' ? 4 : 3; long w = 0;
        for (int L = 1; L <= max && i + L <= s.length() && s.charAt(i + L - 1) == s.charAt(i); L++) w += plain(s, i + L);
        return w;
    }

    static int countTexts(String pressedKeys) {
        int n = pressedKeys.length(); long[] dp = new long[n + 1]; dp[0] = 1;
        for (int i = 1; i <= n; i++) {
            char c = pressedKeys.charAt(i - 1); int max = c == '7' || c == '9' ? 4 : 3;
            for (int L = 1; L <= max && i - L >= 0 && pressedKeys.charAt(i - L) == c; L++) dp[i] += dp[i - L];
            dp[i] %= MOD;
        }
        return (int) dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 8, countTexts("22233"));
        check("example 2", 82876089, countTexts("222222222222222222222222222222222222"));
        Random r = new Random(552);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(14), "2227779"); same("random", (int) (plain(s, 0) % MOD), countTexts(s)); }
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
