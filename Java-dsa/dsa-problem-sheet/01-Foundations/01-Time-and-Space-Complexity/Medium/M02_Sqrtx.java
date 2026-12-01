/*
 * ============================================================================
 *  MEDIUM 02 : SQRT(X)                                        LeetCode #69
 *  https://leetcode.com/problems/sqrtx/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java M02_Sqrtx.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return floor(sqrt(x)) for 0 <= x <= 2^31 - 1 without Math.sqrt / pow.
 *      x = 4 -> 2      x = 8 -> 2   (sqrt 8 ≈ 2.83)
 *
 *  HOW TO THINK ABOUT IT
 *    We want the LAST k with k*k <= x. The condition is monotone:
 *
 *      k        0  1  2  3  4  5 ...
 *      k*k<=8   T  T  T  F  F  F         answer = last T = 2
 *
 *    A TTT...FFF shape over a range of integers = binary search for the boundary.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: k = 0, 1, 2 ... while (k+1)^2 <= x  -> O(sqrt x) ≈ 46,341 steps.
 *    2. Notice the monotone predicate -> binary search k in [0, x] -> O(log x).
 *    3. Mention overflow: mid*mid overflows int -> use long (or mid <= x / mid).
 *    4. Bonus: Newton's method converges quadratically.
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(sqrt x)  Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON THE ANSWER               Time O(log x)   Space O(1)
 *      x=8: lo=0 hi=8 mid=4 16>8 hi=3 | mid=1 1<=8 ans=1 lo=2 | mid=2 4<=8 ans=2 lo=3
 *           mid=3 9>8 hi=2 | stop -> 2
 *  APPROACH 3 · EVEN BETTER — NEWTON'S METHOD          Time O(log log x)-ish Space O(1)
 *      k = (k + x / k) / 2 starting from k = x; stop when k*k <= x.
 *      Each step roughly doubles the number of correct digits.
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    46,341 iterations -> 31 (binary search) -> about 20 (Newton, from k = x).
 *    Binary search on a monotone yes/no question is pattern 21 in disguise.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Increase k while (k+1)^2 <= x: O(sqrt x) time, O(1) space."
 *    Binary: "k*k <= x is true then false as k grows, so I binary search the
 *             last true, storing mid when it passes. O(log x). I use long for
 *             mid*mid to avoid overflow."
 *    Newton: "Newton's iteration k = (k + x/k)/2 converges quadratically, so
 *             it's even fewer steps, and stays in integers."
 *
 *  EDGE CASES   x = 0, x = 1, x = Integer.MAX_VALUE (overflow), perfect squares.
 * ============================================================================
 */

import java.util.*;

public class M02_Sqrtx {

    // APPROACH 1: linear scan — O(sqrt x)
    static int mySqrtBrute(int x) {
        long k = 0;
        while ((k + 1) * (k + 1) <= x) k++;
        return (int) k;
    }

    // APPROACH 2: binary search the last k with k*k <= x — O(log x)
    static int mySqrt(int x) {
        long lo = 0, hi = x, ans = 0;
        while (lo <= hi) {
            long mid = lo + (hi - lo) / 2;
            if (mid * mid <= x) { ans = mid; lo = mid + 1; }   // mid works: try bigger
            else hi = mid - 1;                                // too big
        }
        return (int) ans;
    }

    // APPROACH 3: Newton's method (integer version)
    static int mySqrtNewton(int x) {
        long k = x;
        while (k * k > x) k = (k + x / k) / 2;
        return (int) k;
    }

    public static void main(String[] args) {
        check("sqrt 4", 2, mySqrt(4));
        check("sqrt 8", 2, mySqrt(8));
        check("sqrt 0", 0, mySqrt(0));
        check("sqrt 1", 1, mySqrt(1));
        check("sqrt MAX (overflow trap)", 46340, mySqrt(Integer.MAX_VALUE));
        check("newton MAX", 46340, mySqrtNewton(Integer.MAX_VALUE));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int x = t < 200 ? t : r.nextInt(1_000_000);
            int want = mySqrtBrute(x);
            same("binary " + x, want, mySqrt(x));
            same("newton " + x, want, mySqrtNewton(x));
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
