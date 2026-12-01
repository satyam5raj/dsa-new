/*
 * ============================================================================
 *  EASY 04 : REVERSE BITS                                     LeetCode #190
 *  https://leetcode.com/problems/reverse-bits/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java E04_ReverseBits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reverse the 32 bits of an unsigned integer (Java: int, read as unsigned).
 *      43261596 (00000010100101000001111010011100) -> 964176192 (00111001011110000010100101000000)
 *      4294967293 -> 3221225471
 *
 *  HOW TO THINK ABOUT IT
 *    Loop: shift the result left, append n's lowest bit, shift n right (unsigned) — 32 times.
 *    Divide & conquer: swap the 16-bit halves, then the bytes inside each half, nibbles, pairs, bits —
 *    5 mask-and-shift steps (what Integer.reverse does). Good follow-up for "called many times".
 *
 *  APPROACH 1 · BINARY STRING, REVERSE, PARSE            Time O(32) with allocation
 *  APPROACH 2 · SHIFT LOOP                               Time O(32)
 *  APPROACH 3 · SWAP HALVES WITH MASKS                   Time O(5)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Peel bits off the right of n and push them onto the right of the result. For repeated calls,
 *     reverse by swapping halves, then quarters, and so on with masks — log2(32) = 5 steps."
 *
 *  EDGE CASES   use >>> (unsigned) — >> would smear the sign bit.
 * ============================================================================
 */

import java.util.*;

public class E04_ReverseBits {

    static int viaString(int n) { String s = String.format("%32s", Integer.toBinaryString(n)).replace(' ', '0'); return Integer.parseUnsignedInt(new StringBuilder(s).reverse().toString(), 2); }

    static int reverseBits(int n) { int res = 0; for (int i = 0; i < 32; i++) { res = (res << 1) | (n & 1); n >>>= 1; } return res; }

    static int swapHalves(int n) {
        n = (n >>> 16) | (n << 16);
        n = ((n & 0xFF00FF00) >>> 8) | ((n & 0x00FF00FF) << 8);
        n = ((n & 0xF0F0F0F0) >>> 4) | ((n & 0x0F0F0F0F) << 4);
        n = ((n & 0xCCCCCCCC) >>> 2) | ((n & 0x33333333) << 2);
        n = ((n & 0xAAAAAAAA) >>> 1) | ((n & 0x55555555) << 1);
        return n;
    }

    public static void main(String[] args) {
        check("example 1", 964176192, reverseBits(43261596));
        check("example 2", Integer.toUnsignedString((int) 3221225471L), Integer.toUnsignedString(reverseBits((int) 4294967293L)));
        Random r = new Random(561);
        for (int t = 0; t < 500; t++) { int n = r.nextInt(); int want = viaString(n); same("loop", want, reverseBits(n)); same("halves", want, swapHalves(n)); same("builtin", want, Integer.reverse(n)); }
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
