/*
 * ============================================================================
 *  HARD 03 : NON-NEGATIVE INTEGERS WITHOUT CONSECUTIVE ONES   LeetCode #600
 *  https://leetcode.com/problems/non-negative-integers-without-consecutive-ones/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java H03_NoConsecutiveOnes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count integers in [0, n] (n <= 10^9) whose BINARY form has no two adjacent 1s.
 *      5 -> 5 (0, 1, 2, 4, 5)      1 -> 2      2 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Digit DP in base 2: f(bit, tight, prevWasOne). Or with Fibonacci: the number of valid k-bit strings
 *    (leading zeros allowed) is fib[k] = fib[k−1] + fib[k−2] (start with 0, or with "10").
 *    Walk n's bits from the top: at each 1-bit at position k, put a 0 there instead and the k lower bits are
 *    free -> + fib[k]. If two 1-bits in n are adjacent, stop after counting (every number staying tight
 *    would have "11"). If we finish, n itself is valid -> +1.
 *
 *  APPROACH 1 · CHECK EVERY NUMBER                       Time O(n)
 *  APPROACH 2 · BINARY DIGIT DP                          Time O(bits)
 *  APPROACH 3 · FIBONACCI WALK (best)                    Time O(bits)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Strings of k bits without '11' are counted by Fibonacci. Scanning n from the top, each 1 I replace by
 *     0 frees all the lower bits, adding fib of their count. If n has '11', I stop at the second 1."
 *
 *  EDGE CASES   n = 0 -> 1; n itself valid -> include it.
 * ============================================================================
 */

import java.util.*;

public class H03_NoConsecutiveOnes {

    static int brute(int n) { int c = 0; for (int x = 0; x <= n; x++) if ((x & (x >> 1)) == 0) c++; return c; }

    static Integer[][] memo;
    static int digitDp(int n) { memo = new Integer[32][2]; return f(n, 30, true, 0); }
    private static int f(int n, int bit, boolean tight, int prev) {
        if (bit < 0) return 1;
        if (!tight && memo[bit][prev] != null) return memo[bit][prev];
        int hi = tight ? (n >> bit & 1) : 1, res = 0;
        for (int b = 0; b <= hi; b++) { if (b == 1 && prev == 1) continue; res += f(n, bit - 1, tight && b == hi, b); }
        if (!tight) memo[bit][prev] = res;
        return res;
    }

    static int findIntegers(int n) {
        int[] fib = new int[32]; fib[0] = 1; fib[1] = 2;
        for (int k = 2; k < 32; k++) fib[k] = fib[k - 1] + fib[k - 2];
        int count = 0, prev = 0;
        for (int k = 30; k >= 0; k--) {
            if ((n >> k & 1) == 1) {
                count += fib[k];                         // put 0 here: k free bits below
                if (prev == 1) return count;             // "11" in n: nothing tight survives
                prev = 1;
            } else prev = 0;
        }
        return count + 1;                                // n itself
    }

    public static void main(String[] args) {
        check("example 1", 5, findIntegers(5));
        check("example 2", 2, findIntegers(1));
        check("example 3", 3, findIntegers(2));
        Random r = new Random(535);
        for (int t = 0; t < 300; t++) { int n = r.nextInt(100000); int want = brute(n); same("digit dp", want, digitDp(n)); same("fibonacci", want, findIntegers(n)); }
        check("10^9: dp == fib", digitDp(1_000_000_000), findIntegers(1_000_000_000));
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
