/*
 * ============================================================================
 *  EASY 01 : FIBONACCI NUMBER  (revisited as recursion → memoization)   LeetCode #509
 *  https://leetcode.com/problems/fibonacci-number/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java E01_FibonacciNumber.java
 *  Full write-up (recursion tree, iterative, matrix power): 04-Recursion-and-Backtracking/32-Recursion-Fundamentals/Easy/E01_FibonacciNumber.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The canonical example of overlapping subproblems: fib(n) calls fib(n−1) and fib(n−2), and fib(n−1)
 *    calls fib(n−2) AGAIN. This file counts the calls to make that visible: plain recursion for n = 25
 *    makes 242785 calls; with a memo it makes 49.
 *      n 2 -> 1      n 3 -> 2      n 4 -> 3
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(φ^n)
 *  APPROACH 2 · MEMOIZATION                              Time O(n)  Space O(n)
 *  APPROACH 3 · TWO VARIABLES (bottom-up, next patterns) Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The recursion recomputes the same fib(k) exponentially often. Caching each result the first time
 *     makes every k computed once — n states, O(1) each."
 * ============================================================================
 */

import java.util.*;

public class E01_FibonacciNumber {

    static long calls;

    static int plain(int n) { calls++; return n < 2 ? n : plain(n - 1) + plain(n - 2); }

    static int fib(int n) { return memo(n, new Integer[n + 1]); }
    private static int memo(int n, Integer[] m) {
        calls++;
        if (n < 2) return n;
        if (m[n] != null) return m[n];
        return m[n] = memo(n - 1, m) + memo(n - 2, m);
    }

    static int twoVars(int n) { int a = 0, b = 1; for (int i = 0; i < n; i++) { int c = a + b; a = b; b = c; } return a; }

    public static void main(String[] args) {
        check("example 1", 1, fib(2));
        check("example 2", 2, fib(3));
        check("example 3", 3, fib(4));
        calls = 0; plain(25); check("plain calls for n=25", 242785L, calls);
        calls = 0; fib(25);   check("memo calls for n=25", 49L, calls);
        for (int n = 0; n <= 30; n++) { int want = plain(n); same("memo", want, fib(n)); same("two vars", want, twoVars(n)); }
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
