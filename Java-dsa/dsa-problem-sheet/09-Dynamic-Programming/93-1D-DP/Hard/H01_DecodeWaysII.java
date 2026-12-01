/*
 * ============================================================================
 *  HARD 01 : DECODE WAYS II                                   LeetCode #639
 *  https://leetcode.com/problems/decode-ways-ii/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java H01_DecodeWaysII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Like Decode Ways, but '*' can be any digit 1–9 (never 0). Count decodings mod 1e9+7. |s| <= 10^5.
 *      "*" -> 9      "1*" -> 18      "2*" -> 15
 *
 *  HOW TO THINK ABOUT IT
 *    Same prefix DP, but each piece contributes a MULTIPLICITY instead of 0/1:
 *        dp[i] = one(s[i−1]) · dp[i−1] + two(s[i−2], s[i−1]) · dp[i−2]
 *      one(c):  '*' -> 9, '0' -> 0, else 1
 *      two(a, b) = how many digit pairs in 10..26 match the pattern ab:
 *        a='1': b='*' -> 9 (11..19), else 1
 *        a='2': b='*' -> 6 (21..26), b<='6' -> 1, else 0
 *        a='*': b='*' -> 15 (9 + 6), b<='6' -> 2 (1b or 2b), else 1 (only 1b)
 *        otherwise 0
 *
 *  APPROACH 1 · EXPAND EVERY '*' INTO 1..9, RUN DECODE WAYS ON EACH   Time O(9^stars · n)
 *  APPROACH 2 · PREFIX dp WITH MULTIPLICITIES (best)                Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Exactly the Decode Ways recurrence, except a piece containing '*' stands for several digit strings,
 *     so instead of adding dp[i−1] once I add it times the number of valid letters the piece can be.
 *     I tabulate those counts carefully for the two-character case, and keep everything mod 1e9+7."
 *
 *  EDGE CASES   "0" -> 0; "*0" -> 2 (10, 20); "**" -> 96; long strings -> mod each step.
 * ============================================================================
 */

import java.util.*;

public class H01_DecodeWaysII {

    static final long MOD = 1_000_000_007L;

    static long expand(String s) {
        int k = s.indexOf('*');
        if (k < 0) return decode(s);
        long sum = 0; for (char d = '1'; d <= '9'; d++) sum += expand(s.substring(0, k) + d + s.substring(k + 1));
        return sum;
    }
    private static long decode(String s) {
        int n = s.length(); long[] dp = new long[n + 1]; dp[0] = 1;
        for (int i = 1; i <= n; i++) { if (s.charAt(i - 1) != '0') dp[i] += dp[i - 1]; if (i >= 2) { int t = Integer.parseInt(s.substring(i - 2, i)); if (t >= 10 && t <= 26) dp[i] += dp[i - 2]; } }
        return dp[n];
    }

    static int numDecodings(String s) {
        long prev2 = 1, prev1 = one(s.charAt(0));                    // dp[0], dp[1]
        for (int i = 2; i <= s.length(); i++) {
            long cur = (one(s.charAt(i - 1)) * prev1 + two(s.charAt(i - 2), s.charAt(i - 1)) * prev2) % MOD;
            prev2 = prev1; prev1 = cur;
        }
        return (int) prev1;
    }
    private static long one(char c) { return c == '*' ? 9 : c == '0' ? 0 : 1; }
    private static long two(char a, char b) {
        if (a == '1') return b == '*' ? 9 : 1;
        if (a == '2') return b == '*' ? 6 : b <= '6' ? 1 : 0;
        if (a == '*') return b == '*' ? 15 : b <= '6' ? 2 : 1;
        return 0;
    }

    public static void main(String[] args) {
        check("example 1", 9, numDecodings("*"));
        check("example 2", 18, numDecodings("1*"));
        check("example 3", 15, numDecodings("2*"));
        check("**", 96, numDecodings("**"));
        Random r = new Random(443);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(6), "0123456789**");
            if (s.chars().filter(c -> c == '*').count() > 3) continue;
            same("random", (int) (expand(s) % MOD), numDecodings(s));
        }
        check("100000 stars (fast)", true, numDecodings("*".repeat(100000)) >= 0);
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
