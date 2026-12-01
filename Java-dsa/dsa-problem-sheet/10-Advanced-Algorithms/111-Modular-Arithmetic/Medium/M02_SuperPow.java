/*
 * ============================================================================
 *  MEDIUM 02 : SUPER POW                                      LeetCode #372
 *  https://leetcode.com/problems/super-pow/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java M02_SuperPow.java
 * ============================================================================
 *
 *  PROBLEM
 *    a^b mod 1337 where b is a huge number given as a digit array (up to 2000 digits).
 *      a 2, b [3] -> 8      a 2, b [1,0] -> 1024      a 1, b [4,3,3,8,5,2] -> 1      a 2147483647, b [2,0,0] -> 1198
 *
 *  HOW TO THINK ABOUT IT
 *    Process b's digits left to right (Horner): if b = 10·x + d, then a^b = (a^x)^10 · a^d.
 *        result = 1;  for each digit d: result = pow(result, 10) · pow(a, d)   (all mod 1337)
 *    Alternative: Euler — 1337 = 7·191, φ(1337) = 6·190 = 1140; if gcd(a, 1337) == 1 reduce the exponent
 *    mod 1140. (Not valid when a shares a factor with 1337 — the Horner method has no such caveat.)
 *
 *  APPROACH 1 · BigInteger: BUILD b, modPow              Time O(digits) BigInteger ops
 *  APPROACH 2 · DIGIT-BY-DIGIT (Horner) WITH FAST POWER (best)   Time O(digits · log 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Appending a digit to the exponent raises the current result to the 10th power and multiplies by a^d.
 *     Everything stays mod 1337, so the exponent never has to exist as a number."
 *
 *  EDGE CASES   a multiple of 1337 -> 0; a >= 1337 -> reduce first; leading digits.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class M02_SuperPow {

    static final int M = 1337;

    static int big(int a, int[] b) { StringBuilder sb = new StringBuilder(); for (int d : b) sb.append(d); return BigInteger.valueOf(a).modPow(new BigInteger(sb.toString()), BigInteger.valueOf(M)).intValue(); }
    static int pow(int a, int e) { long r = 1, x = a % M; for (; e > 0; e >>= 1, x = x * x % M) if ((e & 1) == 1) r = r * x % M; return (int) r; }

    static int superPow(int a, int[] b) {
        int result = 1;
        for (int d : b) result = pow(result, 10) * pow(a, d) % M;
        return result;
    }

    public static void main(String[] args) {
        check("example 1", 8, superPow(2, new int[]{3}));
        check("example 2", 1024, superPow(2, new int[]{1, 0}));
        check("example 3", 1, superPow(1, new int[]{4, 3, 3, 8, 5, 2}));
        check("example 4", 1198, superPow(2147483647, new int[]{2, 0, 0}));
        Random r = new Random(579);
        for (int t = 0; t < 300; t++) { int a = 1 + r.nextInt(Integer.MAX_VALUE); int[] b = randArray(r, 1 + r.nextInt(30), 0, 9); b[0] = 1 + r.nextInt(9); same("random", big(a, b), superPow(a, b)); }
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
