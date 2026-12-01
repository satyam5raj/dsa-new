/*
 * ============================================================================
 *  EASY 01 : FIBONACCI NUMBER  (recursion fundamentals)       LeetCode #509
 *  https://leetcode.com/problems/fibonacci-number/
 *  Stage 4 · Pattern 32 · Recursion Fundamentals
 *  Run:  java E01_FibonacciNumber.java
 *  Full write-up (incl. matrix power): 01-Foundations/01-Time-and-Space-Complexity/Easy/E03_FibonacciNumber.java
 * ============================================================================
 *
 *  THE THREE PARTS OF THIS RECURSION
 *    base case:      F(0) = 0, F(1) = 1
 *    recursive case: F(n-1) and F(n-2)
 *    combine:        add them
 *
 *    Count the calls: calls(n) = 1 + calls(n-1) + calls(n-2) ≈ 1.6^n.
 *    Depth of the stack: n (the leftmost chain n, n-1, ..., 1).
 *
 *    The SAME sub-problems repeat -> memoize; each value then needs only the previous
 *    two -> loop.
 *
 *  APPROACH 1 · PLAIN RECURSION                           Time O(φ^n) ≈ O(1.6^n)   Space O(n) stack
 *  APPROACH 2 · RECURSION + MEMO                          Time O(n)               Space O(n)
 *  APPROACH 3 · ITERATIVE (best)                          Time O(n)               Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "The definition is recursive: base cases 0 and 1, otherwise the sum of the two previous.
 *     Plain recursion repeats sub-calls exponentially; caching makes it linear; and since only
 *     two previous values are needed, a loop with two variables gives O(1) space."
 * ============================================================================
 */

import java.util.*;

public class E01_FibonacciNumber {

    static long calls;
    static int fibRec(int n) { calls++; return n < 2 ? n : fibRec(n - 1) + fibRec(n - 2); }

    static int fibMemo(int n, int[] memo) {
        if (n < 2) return n;
        if (memo[n] != 0) return memo[n];
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    static int fib(int n) {
        int a = 0, b = 1;
        for (int i = 0; i < n; i++) { int t = a + b; a = b; b = t; }
        return a;
    }

    public static void main(String[] args) {
        check("F(4)", 3, fib(4));
        check("F(30)", 832040, fib(30));
        calls = 0; fibRec(20);
        check("plain recursion makes 21891 calls for n=20", 21891L, calls);
        for (int n = 0; n <= 25; n++) {
            int want = fibRec(n);
            same("memo " + n, want, fibMemo(n, new int[n + 1]));
            same("iter " + n, want, fib(n));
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
