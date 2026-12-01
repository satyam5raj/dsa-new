/*
 * ============================================================================
 *  HARD 01 : NUMBER OF DIGIT ONE                              LeetCode #233
 *  https://leetcode.com/problems/number-of-digit-one/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java H01_NumberOfDigitOne.java
 * ============================================================================
 *
 *  PROBLEM
 *    Total number of digit '1' appearing in all integers from 0 to n (n <= 10^9).
 *      13 -> 6 (1, 10, 11×2, 12, 13)        0 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Digit DP where the state carries the COUNT of 1s so far: f(pos, tight, ones) returns the total number
 *    of 1s over all completions. (Leading zeros are harmless here — zeros aren't counted.)
 *    Per-position formula: for each place p = 1, 10, 100, ...: high = n / (10p), cur = (n / p) % 10,
 *    low = n % p. Ones at this place = high · p + (cur > 1 ? p : cur == 1 ? low + 1 : 0).
 *
 *  APPROACH 1 · COUNT 1s IN EACH NUMBER                  Time O(n log n)
 *  APPROACH 2 · DIGIT DP f(pos, tight, ones)             Time O(digits^2 · 10)
 *  APPROACH 3 · PER-POSITION FORMULA (best)              Time O(digits)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Count place by place: at the tens place, every full block of 100 contributes ten 1s; the partial block
 *     contributes depending on whether the tens digit is 0, 1, or bigger. Sum over places."
 *
 *  EDGE CASES   n = 0; n = 10^9 (use long for intermediate products).
 * ============================================================================
 */

import java.util.*;

public class H01_NumberOfDigitOne {

    static long brute(int n) { long c = 0; for (int x = 1; x <= n; x++) for (int y = x; y > 0; y /= 10) if (y % 10 == 1) c++; return c; }

    static Long[][] memo;
    static long digitDp(int n) { String N = String.valueOf(n); memo = new Long[N.length()][N.length() + 1]; return f(N, 0, true, 0); }
    private static long f(String N, int pos, boolean tight, int ones) {
        if (pos == N.length()) return ones;
        if (!tight && memo[pos][ones] != null) return memo[pos][ones];
        int hi = tight ? N.charAt(pos) - '0' : 9; long res = 0;
        for (int d = 0; d <= hi; d++) res += f(N, pos + 1, tight && d == hi, ones + (d == 1 ? 1 : 0));
        if (!tight) memo[pos][ones] = res;
        return res;
    }

    static int countDigitOne(int n) {
        long total = 0;
        for (long p = 1; p <= n; p *= 10) {
            long high = n / (p * 10), cur = (n / p) % 10, low = n % p;
            total += high * p + (cur > 1 ? p : cur == 1 ? low + 1 : 0);
        }
        return (int) total;
    }

    public static void main(String[] args) {
        check("example 1", 6, countDigitOne(13));
        check("example 2", 0, countDigitOne(0));
        Random r = new Random(533);
        for (int t = 0; t < 300; t++) { int n = r.nextInt(30000); long want = brute(n); same("digit dp", want, digitDp(n)); same("formula", (int) want, countDigitOne(n)); }
        check("10^9: dp == formula", digitDp(1_000_000_000), (long) countDigitOne(1_000_000_000));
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
