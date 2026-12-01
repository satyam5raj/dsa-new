/*
 * ============================================================================
 *  MEDIUM 04 : COUNT GOOD NUMBERS                             LeetCode #1922
 *  https://leetcode.com/problems/count-good-numbers/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java M04_CountGoodNumbers.java
 * ============================================================================
 *
 *  PROBLEM
 *    A digit string is good if digits at EVEN indexes are even (0,2,4,6,8 — 5 choices)
 *    and digits at ODD indexes are prime (2,3,5,7 — 4 choices). Count good strings of
 *    length n, mod 10^9 + 7. n up to 10^15.
 *      n=1 -> 5     n=4 -> 400     n=50 -> 564908303
 *
 *  HOW TO THINK ABOUT IT
 *    Positions are independent: answer = 5^(even positions) · 4^(odd positions)
 *        even positions = ceil(n/2),  odd positions = floor(n/2)
 *    n = 10^15 means we need pow(b, e) mod M in O(log e): recursive fast power.
 *
 *      pow(5, 13) = pow(5, 6)^2 · 5,   pow(5, 6) = pow(5, 3)^2,   pow(5, 3) = pow(5, 1)^2 · 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate/count strings recursively -> 20^(n/2): only tiny n.
 *    2. Multiply 5 and 4 alternately n times mod M -> O(n): 10^15 steps, too slow.
 *    3. Recursive (or iterative) modular fast power -> O(log n).
 *
 *  APPROACH 1 · BRUTE FORCE — count by recursion over positions   Time O(n) recursive calls × choices (tiny n)
 *  APPROACH 2 · MULTIPLY n TIMES                                  Time O(n)
 *  APPROACH 3 · FAST POWER MOD M (best)                           Time O(log n)  Space O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The count is a product of powers, and powers can be computed by repeated
 *    squaring: each recursive level halves the exponent.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Recurse over positions choosing a valid digit: exponential."
 *    Loop:  "Multiply 5 for even positions and 4 for odd ones: linear in n, too slow for 10^15."
 *    Power: "The answer is 5^ceil(n/2) × 4^floor(n/2) mod 1e9+7. pow(b, e) = pow(b, e/2)²
 *            (× b if e is odd), all mod M with long arithmetic: O(log n)."
 *
 *  EDGE CASES   n = 1; huge n (long exponent); overflow (multiply in long, mod each time).
 * ============================================================================
 */

import java.util.*;

public class M04_CountGoodNumbers {

    static final long MOD = 1_000_000_007L;

    static long countBrute(int n, int pos) {           // count good strings for positions pos..n-1
        if (pos == n) return 1;
        long choices = (pos % 2 == 0) ? 5 : 4;
        return choices * countBrute(n, pos + 1) % MOD;
    }

    static long countLoop(long n) {
        long r = 1;
        for (long i = 0; i < n; i++) r = r * (i % 2 == 0 ? 5 : 4) % MOD;
        return r;
    }

    static long power(long b, long e) {                // recursive fast power mod MOD
        if (e == 0) return 1;
        long h = power(b, e / 2);
        long sq = h * h % MOD;
        return e % 2 == 0 ? sq : sq * b % MOD;
    }

    static int countGoodNumbers(long n) {
        return (int) (power(5, (n + 1) / 2) * power(4, n / 2) % MOD);
    }

    public static void main(String[] args) {
        check("n=1", 5, countGoodNumbers(1));
        check("n=4", 400, countGoodNumbers(4));
        check("n=50", 564908303, countGoodNumbers(50));
        check("n=10^15 runs instantly", true, countGoodNumbers(1_000_000_000_000_000L) >= 0);
        for (int n = 1; n <= 60; n++) {
            long want = countBrute(n, 0);
            same("loop n=" + n, want, countLoop(n));
            same("power n=" + n, (int) want, countGoodNumbers(n));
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
