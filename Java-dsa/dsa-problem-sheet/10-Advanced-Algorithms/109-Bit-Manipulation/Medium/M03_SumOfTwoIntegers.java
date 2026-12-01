/*
 * ============================================================================
 *  MEDIUM 03 : SUM OF TWO INTEGERS                            LeetCode #371
 *  https://leetcode.com/problems/sum-of-two-integers/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java M03_SumOfTwoIntegers.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return a + b without using + or −. (−1000 <= a, b <= 1000.)
 *      1, 2 -> 3        2, 3 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Binary addition: per bit, sum bit = a ^ b, carry bit = a & b (moves one position left).
 *        a + b = (a ^ b) + ((a & b) << 1)
 *    Repeat with the new pair until the carry is 0 — at most 32 rounds; two's complement makes negatives
 *    work for free in Java's fixed 32-bit ints.
 *
 *  APPROACH 1 · RIPPLE-CARRY ADDER, ONE BIT AT A TIME    Time O(32)
 *  APPROACH 2 · XOR + CARRY LOOP (best)                  Time O(32) worst, usually fewer rounds
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "XOR adds without carrying; AND finds where carries happen, shifted left to where they land. Adding
 *     those two is the same problem again, and the carry eventually shifts out to zero."
 *
 *  EDGE CASES   negative numbers; a carry out of bit 31 is dropped (that's 32-bit overflow, as expected).
 * ============================================================================
 */

import java.util.*;

public class M03_SumOfTwoIntegers {

    static int ripple(int a, int b) {
        int res = 0, carry = 0;
        for (int i = 0; i < 32; i++) {
            int x = a >>> i & 1, y = b >>> i & 1;
            res |= (x ^ y ^ carry) << i;
            carry = (x & y) | (x & carry) | (y & carry);
        }
        return res;
    }

    static int getSum(int a, int b) {
        while (b != 0) { int carry = (a & b) << 1; a ^= b; b = carry; }
        return a;
    }

    public static void main(String[] args) {
        check("example 1", 3, getSum(1, 2));
        check("example 2", 5, getSum(2, 3));
        Random r = new Random(564);
        for (int t = 0; t < 500; t++) { int a = r.nextInt(2001) - 1000, b = r.nextInt(2001) - 1000; same("ripple", a + b, ripple(a, b)); same("loop", a + b, getSum(a, b)); }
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
