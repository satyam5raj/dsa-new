/*
 * ============================================================================
 *  EASY 03 : FIBONACCI NUMBER                                 LeetCode #509
 *  https://leetcode.com/problems/fibonacci-number/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java E03_FibonacciNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    F(0) = 0, F(1) = 1, F(n) = F(n-1) + F(n-2). Return F(n), 0 <= n <= 30.
 *
 *  HOW TO THINK ABOUT IT
 *    The recursion is the definition, but it recomputes the same values:
 *
 *                       F(5)
 *                  /            \
 *              F(4)              F(3)        <- F(3) computed twice
 *             /    \            /    \
 *          F(3)    F(2)      F(2)    F(1)    <- F(2) computed three times
 *         /   \    /  \      /  \
 *       F(2) F(1) F(1)F(0) F(1) F(0)
 *
 *    The tree roughly doubles each level (~1.618^n calls), but there are only
 *    n+1 DIFFERENT values F(0..n). Compute each one once.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Write the recursion; draw the call tree; count calls -> exponential.
 *    2. Spot repeated sub-problems -> memoize (top-down DP).
 *    3. Each value needs only the previous two -> two variables (O(1) space).
 *    4. Bonus if asked "faster than O(n)?": matrix exponentiation, O(log n).
 *
 *  APPROACH 1 · BRUTE FORCE — plain recursion            Time O(2^n)  Space O(n) stack
 *  APPROACH 2 · MEMOIZATION                               Time O(n)    Space O(n)
 *  APPROACH 3 · ITERATIVE, TWO VARIABLES                  Time O(n)    Space O(1)
 *       prev cur:  (0,1) -> (1,1) -> (1,2) -> (2,3) -> (3,5)    F(5) = 5
 *  APPROACH 4 · EVEN BETTER — MATRIX POWER                Time O(log n) Space O(1)
 *       | 1 1 |^n   | F(n+1) F(n)   |
 *       | 1 0 |   = | F(n)   F(n-1) |      square-and-multiply, like Pow(x, n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 40: naive ≈ 330 million calls; iterative = 39 additions.
 *    Note recursion SPACE is the stack depth: O(n) even for the naive version.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Each call branches twice, so it's exponential, about O(2^n), and
 *             the stack is O(n) deep."
 *    Memo:   "Calls repeat, so I cache F(k) the first time: each value is
 *             computed once, O(n) time and O(n) space."
 *    Iter:   "F(n) only needs the last two values, so I roll two variables:
 *             O(n) time, O(1) space."
 *    Matrix: "The step is linear, so it's a 2x2 matrix; raising it to the n-th
 *             power by squaring is O(log n)."
 *
 *  EDGE CASES   n = 0, n = 1.
 * ============================================================================
 */

import java.util.*;

public class E03_FibonacciNumber {

    // APPROACH 1: naive recursion — O(2^n)
    static int fibBrute(int n) {
        if (n < 2) return n;
        return fibBrute(n - 1) + fibBrute(n - 2);
    }

    // APPROACH 2: memoized recursion — O(n) time, O(n) space
    static int fibMemo(int n) { return memo(n, new int[n + 1]); }
    private static int memo(int n, int[] cache) {
        if (n < 2) return n;
        if (cache[n] != 0) return cache[n];       // 0 means "not computed" (F(n) > 0 for n >= 1)
        return cache[n] = memo(n - 1, cache) + memo(n - 2, cache);
    }

    // APPROACH 3: iterative, two variables — O(n) time, O(1) space
    static int fib(int n) {
        if (n < 2) return n;
        int prev = 0, cur = 1;
        for (int i = 2; i <= n; i++) {
            int next = prev + cur;
            prev = cur;
            cur = next;
        }
        return cur;
    }

    // APPROACH 4: matrix exponentiation — O(log n)
    static long fibMatrix(int n) {
        long[][] result = {{1, 0}, {0, 1}}, base = {{1, 1}, {1, 0}};
        while (n > 0) {
            if ((n & 1) == 1) result = mul(result, base);
            base = mul(base, base);
            n >>= 1;
        }
        return result[0][1];                      // [[F(n+1), F(n)], [F(n), F(n-1)]]
    }
    private static long[][] mul(long[][] a, long[][] b) {
        return new long[][]{
            {a[0][0] * b[0][0] + a[0][1] * b[1][0], a[0][0] * b[0][1] + a[0][1] * b[1][1]},
            {a[1][0] * b[0][0] + a[1][1] * b[1][0], a[1][0] * b[0][1] + a[1][1] * b[1][1]}};
    }

    public static void main(String[] args) {
        check("F(0)", 0, fib(0));
        check("F(1)", 1, fib(1));
        check("F(2)", 1, fib(2));
        check("F(4)", 3, fib(4));
        check("F(30)", 832040, fib(30));
        check("memo F(30)", 832040, fibMemo(30));
        check("matrix F(30)", 832040L, fibMatrix(30));
        check("matrix F(90) (needs long)", 2880067194370816120L, fibMatrix(90));
        for (int n = 0; n <= 25; n++) {
            int want = fibBrute(n);
            same("memo " + n, want, fibMemo(n));
            same("iter " + n, want, fib(n));
            same("matrix " + n, (long) want, fibMatrix(n));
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
