/*
 * ============================================================================
 *  EASY 03 : HAMMING DISTANCE                                 LeetCode #461
 *  https://leetcode.com/problems/hamming-distance/
 *  Stage 10 · Pattern 109 · Bit Manipulation
 *  Run:  java E03_HammingDistance.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of bit positions where x and y differ.
 *      x 1, y 4 -> 2 (001 vs 100)        x 3, y 1 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    x ^ y has a 1 exactly where they differ -> popcount(x ^ y).
 *
 *  APPROACH 1 · COMPARE EACH BIT POSITION                Time O(32)
 *  APPROACH 2 · popcount(x ^ y) (best)                   Time O(popcount)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "XOR marks the differing bits, then I count them with the clear-lowest-bit loop."
 *
 *  EDGE CASES   x == y -> 0.
 * ============================================================================
 */

import java.util.*;

public class E03_HammingDistance {

    static int bitByBit(int x, int y) { int c = 0; for (int b = 0; b < 32; b++) if ((x >>> b & 1) != (y >>> b & 1)) c++; return c; }

    static int hammingDistance(int x, int y) { int z = x ^ y, c = 0; while (z != 0) { z &= z - 1; c++; } return c; }

    public static void main(String[] args) {
        check("example 1", 2, hammingDistance(1, 4));
        check("example 2", 1, hammingDistance(3, 1));
        Random r = new Random(560);
        for (int t = 0; t < 500; t++) { int x = r.nextInt(Integer.MAX_VALUE), y = r.nextInt(Integer.MAX_VALUE); same("random", bitByBit(x, y), hammingDistance(x, y)); }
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
