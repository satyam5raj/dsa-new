/*
 * ============================================================================
 *  EASY 01 : FIBONACCI NUMBER  (revisited as space optimisation)   LeetCode #509
 *  https://leetcode.com/problems/fibonacci-number/
 *  Stage 9 · Pattern 92 · Space Optimisation
 *  Run:  java E01_FibonacciNumber.java
 *  Full write-ups: 04-Recursion-and-Backtracking/32-Recursion-Fundamentals/Easy/E01_FibonacciNumber.java
 *                  09-Dynamic-Programming/90-Recursion-to-Memoization/Easy/E01_FibonacciNumber.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    dp[i] = dp[i−1] + dp[i−2] reads only the two previous cells, so the O(n) table collapses into two
 *    variables that "roll" forward. The smallest possible example of the pattern.
 *      n 2 -> 1      n 3 -> 2      n 4 -> 3
 *
 *  APPROACH 1 · FULL TABLE dp[0..n]                      Time O(n)  Space O(n)
 *  APPROACH 2 · TWO ROLLING VARIABLES                    Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each value only needs the previous two, so I keep prev and cur and shift them each step."
 * ============================================================================
 */

import java.util.*;

public class E01_FibonacciNumber {

    static int table(int n) { int[] dp = new int[Math.max(2, n + 1)]; dp[1] = 1; for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2]; return dp[n]; }

    static int fib(int n) {
        int prev = 0, cur = 1;                               // F(i−1), F(i) with i = 1
        if (n == 0) return 0;
        for (int i = 2; i <= n; i++) { int next = prev + cur; prev = cur; cur = next; }
        return cur;
    }

    public static void main(String[] args) {
        check("example 1", 1, fib(2));
        check("example 2", 2, fib(3));
        check("example 3", 3, fib(4));
        for (int n = 0; n <= 30; n++) same("n=" + n, table(n), fib(n));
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
