/*
 * ============================================================================
 *  EASY 02 : PRIME NUMBER OF SET BITS IN BINARY REPRESENTATION   LeetCode #762
 *  https://leetcode.com/problems/prime-number-of-set-bits-in-binary-representation/
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java E02_PrimeSetBits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count x in [left, right] (right <= 10^6, right − left <= 10^4) whose popcount is prime.
 *      6, 10 -> 4      10, 15 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Popcounts are at most 20, so precompute primality of 0..20 once — a tiny sieve, or the constant mask of
 *    primes {2,3,5,7,11,13,17,19} = 0b10100010100010101100 (bit p set if p is prime).
 *
 *  APPROACH 1 · TRIAL-DIVIDE EACH POPCOUNT               Time O(range · sqrt 20)
 *  APPROACH 2 · PRIME MASK LOOKUP (best)                 Time O(range)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The set-bit count is at most 20, so I precompute which of 0..20 are prime — a bitmask — and test each
 *     popcount with one shift."
 *
 *  EDGE CASES   popcount 1 is not prime.
 * ============================================================================
 */

import java.util.*;

public class E02_PrimeSetBits {

    static boolean isPrime(int x) { if (x < 2) return false; for (int d = 2; d * d <= x; d++) if (x % d == 0) return false; return true; }
    static int trial(int l, int r) { int c = 0; for (int x = l; x <= r; x++) if (isPrime(Integer.bitCount(x))) c++; return c; }

    static final int PRIME_MASK = (1 << 2) | (1 << 3) | (1 << 5) | (1 << 7) | (1 << 11) | (1 << 13) | (1 << 17) | (1 << 19);
    static int countPrimeSetBits(int left, int right) { int c = 0; for (int x = left; x <= right; x++) c += PRIME_MASK >> Integer.bitCount(x) & 1; return c; }

    public static void main(String[] args) {
        check("example 1", 4, countPrimeSetBits(6, 10));
        check("example 2", 5, countPrimeSetBits(10, 15));
        check("mask is 0b10100010100010101100", 0b10100010100010101100, PRIME_MASK);
        Random r = new Random(583);
        for (int t = 0; t < 300; t++) { int l = 1 + r.nextInt(1_000_000), rr = Math.min(1_000_000, l + r.nextInt(2000)); same("random", trial(l, rr), countPrimeSetBits(l, rr)); }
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
