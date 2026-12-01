/*
 * ============================================================================
 *  EASY 02 : NUMBER OF 1 BITS                                 LeetCode #191
 *  https://leetcode.com/problems/number-of-1-bits/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java E02_NumberOf1Bits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of set bits (Hamming weight) of a positive integer n.
 *      11 -> 3 (1011)      128 -> 1      2147483645 -> 30
 *
 *  HOW TO THINK ABOUT IT
 *    Test all 32 bits; or repeatedly clear the LOWEST set bit with n &= n − 1 — loops only as many times as
 *    there are 1s. The SWAR trick adds bit counts in parallel (pairs, nibbles, bytes) in O(1) operations —
 *    what Integer.bitCount does internally.
 *
 *  APPROACH 1 · CHECK EACH OF 32 BITS                    Time O(32)
 *  APPROACH 2 · n & (n − 1) LOOP (Kernighan)             Time O(popcount)
 *  APPROACH 3 · SWAR PARALLEL COUNT                      Time O(1) (5 steps)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "n − 1 flips the lowest 1 and everything below it, so n & (n − 1) removes exactly one set bit. Count
 *     how many times until n is zero. Use the unsigned shift if n could be negative."
 *
 *  EDGE CASES   n = 0; negative int inputs (all 32 bits) -> >>> or the & loop both handle it.
 * ============================================================================
 */

import java.util.*;

public class E02_NumberOf1Bits {

    static int each(int n) { int c = 0; for (int b = 0; b < 32; b++) c += n >>> b & 1; return c; }

    static int hammingWeight(int n) { int c = 0; while (n != 0) { n &= n - 1; c++; } return c; }

    static int swar(int n) {
        n = n - ((n >>> 1) & 0x55555555);                          // 2-bit sums
        n = (n & 0x33333333) + ((n >>> 2) & 0x33333333);           // 4-bit sums
        n = (n + (n >>> 4)) & 0x0F0F0F0F;                          // 8-bit sums
        return (n * 0x01010101) >>> 24;                            // add the four bytes
    }

    public static void main(String[] args) {
        check("example 1", 3, hammingWeight(11));
        check("example 2", 1, hammingWeight(128));
        check("example 3", 30, hammingWeight(2147483645));
        Random r = new Random(559);
        for (int t = 0; t < 500; t++) { int n = r.nextInt(); int want = each(n); same("kernighan", want, hammingWeight(n)); same("swar", want, swar(n)); same("builtin", want, Integer.bitCount(n)); }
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
