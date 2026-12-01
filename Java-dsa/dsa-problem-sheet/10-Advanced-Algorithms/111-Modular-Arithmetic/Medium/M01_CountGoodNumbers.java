/*
 * ============================================================================
 *  MEDIUM 01 : COUNT GOOD NUMBERS  (revisited as modular arithmetic)   LeetCode #1922
 *  https://leetcode.com/problems/count-good-numbers/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java M01_CountGoodNumbers.java
 *  Full write-up (recursion, fast power): 04-Recursion-and-Backtracking/32-Recursion-Fundamentals/Medium/M04_CountGoodNumbers.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Digit strings of length n (<= 10^15): even indices hold an even digit (5 choices), odd indices a prime
 *    digit (4 choices). Count = 5^ceil(n/2) · 4^floor(n/2) mod 1e9+7. The exponents are ~5·10^14, so the
 *    only way is FAST POWER with long arithmetic.
 *      n 1 -> 5      n 4 -> 400      n 50 -> 564908303
 *
 *  APPROACH 1 · MULTIPLY ONE POSITION AT A TIME          Time O(n)  (too slow for 10^15)
 *  APPROACH 2 · TWO FAST POWERS                          Time O(log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Positions are independent, so it's a product of powers; I compute each power by squaring mod p."
 * ============================================================================
 */

import java.util.*;

public class M01_CountGoodNumbers {

    static final long MOD = 1_000_000_007L;

    static long slow(long n) { long r = 1; for (long i = 0; i < n; i++) r = r * (i % 2 == 0 ? 5 : 4) % MOD; return r; }
    static long pow(long a, long e) { long r = 1; a %= MOD; for (; e > 0; e >>= 1, a = a * a % MOD) if ((e & 1) == 1) r = r * a % MOD; return r; }

    static int countGoodNumbers(long n) { return (int) (pow(5, (n + 1) / 2) * pow(4, n / 2) % MOD); }

    public static void main(String[] args) {
        check("example 1", 5, countGoodNumbers(1));
        check("example 2", 400, countGoodNumbers(4));
        check("example 3", 564908303, countGoodNumbers(50));
        for (long n = 1; n <= 300; n += 7) same("n=" + n, (int) slow(n), countGoodNumbers(n));
        check("n 10^15 (fast)", true, countGoodNumbers(1_000_000_000_000_000L) >= 0);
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
