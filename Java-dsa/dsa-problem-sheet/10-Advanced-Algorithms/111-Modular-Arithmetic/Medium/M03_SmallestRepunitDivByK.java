/*
 * ============================================================================
 *  MEDIUM 03 : SMALLEST INTEGER DIVISIBLE BY K                LeetCode #1015
 *  https://leetcode.com/problems/smallest-integer-divisible-by-k/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java M03_SmallestRepunitDivByK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Length of the smallest positive integer made only of 1s (1, 11, 111, ...) divisible by k (<= 10^5),
 *    or -1.
 *      k 1 -> 1      k 2 -> -1      k 3 -> 3 (111)
 *
 *  HOW TO THINK ABOUT IT
 *    The repunit can be astronomically long — track only its remainder: r_{L+1} = (10·r_L + 1) mod k.
 *    There are only k possible remainders, so within k steps either 0 appears or a remainder repeats
 *    (cycle -> never 0). Shortcut: if k is divisible by 2 or 5, no number ending in 1 is divisible -> −1.
 *
 *  APPROACH 1 · BigInteger REPUNITS UP TO LENGTH k       Time O(k^2) digit work
 *  APPROACH 2 · REMAINDER RECURRENCE + PIGEONHOLE (best) Time O(k)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Appending a 1 maps remainder r to (10r + 1) mod k. There are k remainders, so after k steps I've
 *     either hit 0 or I'm in a loop that never will."
 *
 *  EDGE CASES   k = 1 -> 1; multiples of 2 or 5 -> −1.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class M03_SmallestRepunitDivByK {

    static int big(int k) { BigInteger x = BigInteger.ZERO, K = BigInteger.valueOf(k); for (int L = 1; L <= k; L++) { x = x.multiply(BigInteger.TEN).add(BigInteger.ONE); if (x.mod(K).signum() == 0) return L; } return -1; }

    static int smallestRepunitDivByK(int k) {
        if (k % 2 == 0 || k % 5 == 0) return -1;
        int r = 0;
        for (int L = 1; L <= k; L++) { r = (r * 10 + 1) % k; if (r == 0) return L; }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 1, smallestRepunitDivByK(1));
        check("example 2", -1, smallestRepunitDivByK(2));
        check("example 3", 3, smallestRepunitDivByK(3));
        for (int k = 1; k <= 400; k++) same("k=" + k, big(k), smallestRepunitDivByK(k));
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
