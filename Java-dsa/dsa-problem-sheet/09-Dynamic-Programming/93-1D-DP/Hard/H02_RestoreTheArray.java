/*
 * ============================================================================
 *  HARD 02 : RESTORE THE ARRAY                                LeetCode #1416
 *  https://leetcode.com/problems/restore-the-array/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java H02_RestoreTheArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    A program printed an array of integers in [1, k] with no spaces, giving digit string s (no leading
 *    zeros in any number). Count the possible arrays mod 1e9+7. |s| <= 10^5, k <= 10^9.
 *      "1000", 10000 -> 1      "1000", 10 -> 0      "1317", 2000 -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Decode Ways with a bigger alphabet: dp[i] = number of ways to split the suffix s[i..].
 *        s[i] == '0' -> 0 (a number can't start with 0)
 *        else dp[i] = Σ dp[j+1] over j >= i while value(s[i..j]) <= k
 *    k <= 10^9 has at most 10 digits, so each i looks at most 10 positions ahead -> O(10·n).
 *
 *  APPROACH 1 · RECURSION OVER THE FIRST NUMBER          Time exponential
 *  APPROACH 2 · SUFFIX dp WITH A <= 10-DIGIT WINDOW      Time O(n · digits(k))  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "From position i the first number is s[i..j] for some j; it must not start with 0 and must be at
 *     most k, which caps its length at 10 digits. dp[i] sums the ways for the rest, so it's a 1D DP with a
 *     window of 10. I build the value as a long while extending j and stop once it exceeds k."
 *
 *  EDGE CASES   leading zeros; numbers exactly k; overflow — use long while building the value.
 * ============================================================================
 */

import java.util.*;

public class H02_RestoreTheArray {

    static final int MOD = 1_000_000_007;

    static long plain(String s, int k, int i) {
        if (i == s.length()) return 1;
        if (s.charAt(i) == '0') return 0;
        long ways = 0, v = 0;
        for (int j = i; j < s.length(); j++) { v = v * 10 + (s.charAt(j) - '0'); if (v > k) break; ways += plain(s, k, j + 1); }
        return ways;
    }

    static int numberOfArrays(String s, int k) {
        int n = s.length(); long[] dp = new long[n + 1]; dp[n] = 1;
        for (int i = n - 1; i >= 0; i--) {
            if (s.charAt(i) == '0') continue;
            long v = 0;
            for (int j = i; j < n; j++) {
                v = v * 10 + (s.charAt(j) - '0');
                if (v > k) break;
                dp[i] += dp[j + 1];
            }
            dp[i] %= MOD;
        }
        return (int) dp[0];
    }

    public static void main(String[] args) {
        check("example 1", 1, numberOfArrays("1000", 10000));
        check("example 2", 0, numberOfArrays("1000", 10));
        check("example 3", 8, numberOfArrays("1317", 2000));
        Random r = new Random(444);
        for (int t = 0; t < 300; t++) {
            String s = randString(r, 1 + r.nextInt(12), "0123456789"); int k = 1 + r.nextInt(500);
            same("random", (int) (plain(s, k, 0) % MOD), numberOfArrays(s, k));
        }
        check("10^5 ones, k = 10^9 (fast)", true, numberOfArrays("1".repeat(100000), 1_000_000_000) >= 0);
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
