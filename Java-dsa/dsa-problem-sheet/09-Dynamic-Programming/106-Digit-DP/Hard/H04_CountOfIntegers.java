/*
 * ============================================================================
 *  HARD 04 : COUNT OF INTEGERS                                LeetCode #2719
 *  https://leetcode.com/problems/count-of-integers/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java H04_CountOfIntegers.java
 * ============================================================================
 *
 *  PROBLEM
 *    num1 <= num2 as decimal STRINGS (up to 22 digits). Count x in [num1, num2] with
 *    min_sum <= digitSum(x) <= max_sum (max_sum <= 400), mod 1e9+7.
 *      "1","12", 1, 8 -> 11      "1","5", 1, 5 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    count(N) = how many x in [0, N] have digit sum in range — digit DP f(pos, tight, sum), with sum capped
 *    (exceeding max_sum prunes). Leading zeros add 0 to the sum, so no "started" flag is needed.
 *    Range: count(num2) − count(num1) + (num1 itself qualifies ? 1 : 0)  — avoids big-number subtraction.
 *
 *  APPROACH 1 · LOOP OVER THE RANGE                      Time O(range · digits)  (only tiny ranges)
 *  APPROACH 2 · DIGIT DP ON (pos, sum) (best)            Time O(digits · max_sum · 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Digit DP where the state is the running digit sum; I stop early once the sum exceeds max_sum. I count
 *     up to num2 and up to num1 and fix the boundary by checking num1 directly, so I never need to subtract
 *     one from a 22-digit string."
 *
 *  EDGE CASES   num1 == num2; sums near the limits; numbers beyond long range.
 * ============================================================================
 */

import java.util.*;

public class H04_CountOfIntegers {

    static final int MOD = 1_000_000_007;

    static int brute(long a, long b, int lo, int hi) { int c = 0; for (long x = a; x <= b; x++) { int s = 0; for (long y = x; y > 0; y /= 10) s += y % 10; if (s >= lo && s <= hi) c++; } return c; }

    static int count(String N, int lo, int hi) { Long[][] memo = new Long[N.length()][hi + 1]; return (int) f(N, 0, true, 0, lo, hi, memo); }
    private static long f(String N, int pos, boolean tight, int sum, int lo, int hi, Long[][] memo) {
        if (sum > hi) return 0;
        if (pos == N.length()) return sum >= lo ? 1 : 0;
        if (!tight && memo[pos][sum] != null) return memo[pos][sum];
        int top = tight ? N.charAt(pos) - '0' : 9; long res = 0;
        for (int d = 0; d <= top; d++) res += f(N, pos + 1, tight && d == top, sum + d, lo, hi, memo);
        res %= MOD;
        if (!tight) memo[pos][sum] = res;
        return res;
    }

    static int countIntegers(String num1, String num2, int min_sum, int max_sum) {
        int s1 = 0; for (char c : num1.toCharArray()) s1 += c - '0';
        int self = s1 >= min_sum && s1 <= max_sum ? 1 : 0;
        return (int) (((long) count(num2, min_sum, max_sum) - count(num1, min_sum, max_sum) + self + MOD) % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 11, countIntegers("1", "12", 1, 8));
        check("example 2", 5, countIntegers("1", "5", 1, 5));
        Random r = new Random(536);
        for (int t = 0; t < 300; t++) {
            long a = 1 + r.nextInt(3000), b = a + r.nextInt(3000); int lo = 1 + r.nextInt(20), hi = lo + r.nextInt(15);
            same("random", brute(a, b, lo, hi), countIntegers(String.valueOf(a), String.valueOf(b), lo, hi));
        }
        check("22-digit bounds (fast)", true, countIntegers("1", "9999999999999999999999", 1, 400) >= 0);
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
