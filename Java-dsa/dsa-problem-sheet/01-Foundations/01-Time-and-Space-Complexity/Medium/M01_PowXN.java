/*
 * ============================================================================
 *  MEDIUM 01 : POW(X, N)                                      LeetCode #50
 *  https://leetcode.com/problems/powx-n/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java M01_PowXN.java
 * ============================================================================
 *
 *  PROBLEM
 *    Compute x^n, where n is a 32-bit int (can be negative, can be -2^31).
 *      x = 2, n = 10 -> 1024       x = 2, n = -2 -> 0.25
 *
 *  HOW TO THINK ABOUT IT
 *    Multiplying n times is O(n): 2 billion steps for n = 2^31 - 1.
 *    But x^n = (x^(n/2))^2, so one squaring halves the exponent. Using the
 *    BINARY digits of n:
 *
 *      n = 13 = 1101b   ->   x^13 = x^8 * x^4 * x^1
 *
 *      bit   base             result
 *       1    x                x
 *       0    x^2              x            (bit 0 -> skip)
 *       1    x^4              x * x^4
 *       1    x^8              x * x^4 * x^8 = x^13
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify negatives (x^-n = (1/x)^n) and x = 0 cases.
 *    2. Brute force: multiply |n| times -> O(n).
 *    3. Halving idea: x^n = (x^(n/2))^2 (times x if n is odd) -> O(log n).
 *    4. Mention the overflow trap: -(-2^31) does not fit in an int -> use long.
 *    5. Offer the iterative version (no recursion stack).
 *
 *  APPROACH 1 · BRUTE FORCE — multiply |n| times          Time O(n)     Space O(1)
 *  APPROACH 2 · RECURSIVE FAST POWER                      Time O(log n) Space O(log n)
 *  APPROACH 3 · ITERATIVE BINARY EXPONENTIATION (best)    Time O(log n) Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    2,147,483,647 multiplications -> 31. The same trick is used for modular
 *    exponentiation (pattern 111) and matrix power (Fibonacci in O(log n)).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:     "Multiply x by itself |n| times: O(n). n can be 2^31, too slow."
 *    Recursive: "x^n = half * half where half = x^(n/2), with one extra x when
 *                n is odd. The exponent halves each call: O(log n) time, O(log n)
 *                stack."
 *    Iterative: "Same idea using the bits of n: square the base each step and
 *                multiply it into the result when the bit is 1. O(log n) time,
 *                O(1) space. I convert n to long first so -2^31 can be negated."
 *
 *  EDGE CASES   n = 0 -> 1; n = Integer.MIN_VALUE; x = 1 or -1; negative x with odd n.
 * ============================================================================
 */

import java.util.*;

public class M01_PowXN {

    // APPROACH 1: multiply |n| times — O(n)
    static double myPowBrute(double x, int n) {
        long N = n;
        if (N < 0) { x = 1 / x; N = -N; }
        double r = 1;
        for (long i = 0; i < N; i++) r *= x;
        return r;
    }

    // APPROACH 2: recursive fast power — O(log n) time, O(log n) stack
    static double myPowRecursive(double x, int n) {
        long N = n;                                  // long: -(-2^31) overflows an int
        if (N < 0) { x = 1 / x; N = -N; }
        return rec(x, N);
    }
    private static double rec(double x, long n) {
        if (n == 0) return 1;
        double half = rec(x, n / 2);
        return n % 2 == 0 ? half * half : half * half * x;
    }

    // APPROACH 3: iterative binary exponentiation — O(log n) time, O(1) space
    static double myPow(double x, int n) {
        long N = n;
        if (N < 0) { x = 1 / x; N = -N; }
        double result = 1, base = x;
        while (N > 0) {
            if ((N & 1) == 1) result *= base;       // current bit is 1
            base *= base;                           // x, x^2, x^4, x^8 ...
            N >>= 1;                                // next bit
        }
        return result;
    }

    public static void main(String[] args) {
        check("2^10", 1024.0, myPow(2, 10));
        check("2.1^3", 9.261, myPow(2.1, 3));
        check("2^-2", 0.25, myPow(2, -2));
        check("5^0", 1.0, myPow(5, 0));
        check("1^(2^31-1)", 1.0, myPow(1, Integer.MAX_VALUE));
        check("2^(-2^31)  (overflow trap)", 0.0, myPow(2, Integer.MIN_VALUE));
        check("-1^(-2^31)", 1.0, myPow(-1, Integer.MIN_VALUE));
        check("recursive 3^5", 243.0, myPowRecursive(3, 5));
        Random r = new Random(3);
        for (int t = 0; t < 300; t++) {
            double x = (r.nextInt(9) - 4) / 2.0; if (x == 0) x = 1.5;
            int n = r.nextInt(21) - 10;
            double want = myPowBrute(x, n);
            same("fast " + x + "^" + n, want, myPow(x, n));
            same("rec " + x + "^" + n, want, myPowRecursive(x, n));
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
