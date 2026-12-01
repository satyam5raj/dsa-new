/*
 * ============================================================================
 *  EASY 01 : BINARY PREFIX DIVISIBLE BY 5                     LeetCode #1018
 *  https://leetcode.com/problems/binary-prefix-divisible-by-5/
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java E01_PrefixDivisibleBy5.java
 * ============================================================================
 *
 *  PROBLEM
 *    Bits nums (n <= 10^5). x_i = number formed by nums[0..i] (most significant first). For each i, is x_i
 *    divisible by 5?
 *      [0,1,1] -> [true,false,false]        [1,1,1] -> [false,false,false]
 *
 *  HOW TO THINK ABOUT IT
 *    x_i = 2·x_{i−1} + bit — the number grows to 10^5 bits. Only x mod 5 matters, and
 *    (2x + b) mod 5 = (2·(x mod 5) + b) mod 5. Keep a running remainder.
 *
 *  APPROACH 1 · BigInteger PREFIX VALUES                 Time O(n^2 / word)
 *  APPROACH 2 · RUNNING REMAINDER (best)                 Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Appending a bit doubles the number and adds the bit, and that update works on remainders too, so I
 *     only ever store a value in 0..4."
 *
 *  EDGE CASES   leading zeros -> 0 is divisible.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class E01_PrefixDivisibleBy5 {

    static List<Boolean> big(int[] a) { List<Boolean> out = new ArrayList<>(); BigInteger x = BigInteger.ZERO, five = BigInteger.valueOf(5); for (int b : a) { x = x.shiftLeft(1).add(BigInteger.valueOf(b)); out.add(x.mod(five).signum() == 0); } return out; }

    static List<Boolean> prefixesDivBy5(int[] nums) {
        List<Boolean> out = new ArrayList<>(); int r = 0;
        for (int b : nums) { r = (2 * r + b) % 5; out.add(r == 0); }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", List.of(true, false, false), prefixesDivBy5(new int[]{0, 1, 1}));
        check("example 2", List.of(false, false, false), prefixesDivBy5(new int[]{1, 1, 1}));
        Random r = new Random(577);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(80), 0, 1); same("random", big(a), prefixesDivBy5(a)); }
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
