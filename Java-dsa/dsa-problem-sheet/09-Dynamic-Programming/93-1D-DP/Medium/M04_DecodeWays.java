/*
 * ============================================================================
 *  MEDIUM 04 : DECODE WAYS  (revisited as 1D DP over prefixes)   LeetCode #91
 *  https://leetcode.com/problems/decode-ways/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java M04_DecodeWays.java
 *  Full write-up (recursion, memo, suffix table, two vars): 09-Dynamic-Programming/91-Memoization-to-Tabulation/Medium/M03_DecodeWays.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Prefix form: dp[i] = ways to decode the first i chars; the LAST letter used 1 or 2 digits:
 *        dp[i] = (s[i−1] != '0' ? dp[i−1] : 0) + (10 <= s[i−2..i−1] <= 26 ? dp[i−2] : 0),   dp[0] = 1
 *      "12" -> 2      "226" -> 3      "06" -> 0
 *
 *  APPROACH 1 · RECURSION                                Time O(φ^n)
 *  APPROACH 2 · PREFIX dp                                Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The last letter is either a single digit 1–9 or a pair 10–26; add the ways for the prefix before it."
 * ============================================================================
 */

import java.util.*;

public class M04_DecodeWays {

    static int plain(String s, int i) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        int w = plain(s, i + 1);
        if (i + 1 < s.length() && Integer.parseInt(s.substring(i, i + 2)) <= 26) w += plain(s, i + 2);
        return w;
    }

    static int numDecodings(String s) {
        int n = s.length(); int[] dp = new int[n + 1]; dp[0] = 1;
        for (int i = 1; i <= n; i++) {
            if (s.charAt(i - 1) != '0') dp[i] += dp[i - 1];
            if (i >= 2) { int two = (s.charAt(i - 2) - '0') * 10 + (s.charAt(i - 1) - '0'); if (two >= 10 && two <= 26) dp[i] += dp[i - 2]; }
        }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 2, numDecodings("12"));
        check("example 2", 3, numDecodings("226"));
        check("example 3", 0, numDecodings("06"));
        Random r = new Random(441);
        for (int t = 0; t < 300; t++) { String s = randString(r, 1 + r.nextInt(14), "0112223456789"); same("random", plain(s, 0), numDecodings(s)); }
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
