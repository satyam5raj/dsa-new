/*
 * ============================================================================
 *  MIXED 08 : NUMBER OF WAYS TO SEPARATE NUMBERS              LeetCode #1977
 *  https://leetcode.com/problems/number-of-ways-to-separate-numbers/
 *  Stage 10 · Mixed Test   ->  PATTERN: string DP + LCP array
 *  Run:  java X08_WaysToSeparateNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    A digit string (|num| <= 3500) was formed by writing a NON-DECREASING list of positive integers with no
 *    leading zeros and no separators. Count the possible lists mod 1e9+7.
 *      "327" -> 2 ([3,27], [327])        "094" -> 0        "0" -> 0
 *
 *  SIGNAL YOU SHOULD SPOT
 *    dp[i][len] = ways where the LAST number is num[i−len .. i) (ends at i, length len). The previous number
 *    ends at j = i − len with length L <= len: all shorter L are automatically smaller (no leading zeros), so
 *    sum dp[j][1..len−1] with a PREFIX SUM, plus L == len if num[j−len..j) <= num[j..i) — a string comparison
 *    that must be O(1): precompute lcp[a][b] = longest common prefix of suffixes a and b
 *    (lcp[a][b] = num[a]==num[b] ? lcp[a+1][b+1] + 1 : 0). Compare at the first differing digit.
 *
 *  APPROACH 1 · RECURSION OVER THE NEXT NUMBER'S LENGTH  Time exponential
 *  APPROACH 2 · dp[i][len] WITH SUBSTRING COMPARISON     Time O(n^3)
 *  APPROACH 3 · dp + PREFIX SUMS + LCP TABLE (pattern)   Time O(n^2)  Space O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I index the dp by where the last number ends and how long it is. A shorter previous number is always
 *     smaller, so those cases are a prefix sum; an equal-length previous number needs a comparison, which an
 *     LCP table answers in O(1). Leading zeros make a state zero."
 *
 *  EDGE CASES   leading '0' -> 0; equal adjacent numbers are allowed; the n x n tables are ~50 MB at n = 3500 (fine on LC).
 * ============================================================================
 */

import java.util.*;

public class X08_WaysToSeparateNumbers {

    static final int MOD = 1_000_000_007;

    static long brute(String s, int i, String prev) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        long w = 0;
        for (int j = i + 1; j <= s.length(); j++) { String cur = s.substring(i, j); if (prev.isEmpty() || cur.length() > prev.length() || (cur.length() == prev.length() && cur.compareTo(prev) >= 0)) w += brute(s, j, cur); }
        return w;
    }

    static int numberOfCombinations(String num) {
        int n = num.length(); if (num.charAt(0) == '0') return 0;
        int[][] lcp = new int[n + 1][n + 1];
        for (int a = n - 1; a >= 0; a--) for (int b = n - 1; b > a; b--) if (num.charAt(a) == num.charAt(b)) lcp[a][b] = lcp[a + 1][b + 1] + 1;
        long[][] dp = new long[n + 1][n + 1], pre = new long[n + 1][n + 1];        // pre[i][len] = Σ dp[i][1..len]
        for (int i = 1; i <= n; i++) {
            for (int len = 1; len <= i; len++) {
                int j = i - len;
                if (num.charAt(j) == '0') { dp[i][len] = 0; continue; }
                if (j == 0) { dp[i][len] = 1; continue; }
                long ways = pre[j][Math.min(len - 1, j)];
                if (len <= j) {
                    int a = j - len, b = j, l = lcp[a][b];
                    if (l >= len || num.charAt(a + l) < num.charAt(b + l)) ways += dp[j][len];
                }
                dp[i][len] = ways % MOD;
            }
            for (int len = 1; len <= n; len++) pre[i][len] = (pre[i][len - 1] + (len <= i ? dp[i][len] : 0)) % MOD;
        }
        return (int) pre[n][n];
    }

    public static void main(String[] args) {
        check("example 1", 2, numberOfCombinations("327"));
        check("example 2", 0, numberOfCombinations("094"));
        check("example 3", 0, numberOfCombinations("0"));
        Random r = new Random(682);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(12), "0112233"); same("random", (int) (brute(s, 0, "") % MOD), numberOfCombinations(s)); }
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
