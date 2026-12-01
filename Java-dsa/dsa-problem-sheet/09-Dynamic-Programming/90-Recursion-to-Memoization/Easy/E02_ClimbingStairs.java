/*
 * ============================================================================
 *  EASY 02 : CLIMBING STAIRS                                  LeetCode #70
 *  https://leetcode.com/problems/climbing-stairs/
 *  Stage 9 · Pattern 90 · Recursion to Memoization
 *  Run:  java E02_ClimbingStairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each move climbs 1 or 2 steps. Number of distinct ways to reach step n (1 <= n <= 45).
 *      n 2 -> 2 (1+1, 2)        n 3 -> 3 (1+1+1, 1+2, 2+1)
 *
 *  HOW TO THINK ABOUT IT
 *    The LAST move was either 1 step (from n−1) or 2 steps (from n−2). Those sets of ways don't overlap,
 *    so ways(n) = ways(n−1) + ways(n−2), with ways(0) = 1 (the empty climb), ways(1) = 1.
 *    It's Fibonacci shifted by one — and has the same repeated subproblems.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Define state: ways(i) = number of ways to stand on step i.
 *    2. Recurrence from the last move; base cases.
 *    3. Notice ways(i) is recomputed -> memo. 4. Mention the O(1)-space loop.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(φ^n)  Space O(n) stack
 *  APPROACH 2 · MEMOIZATION                              Time O(n)    Space O(n)
 *  APPROACH 3 · BOTTOM-UP WITH TWO VARIABLES             Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 45 needs ~3.6 billion plain calls; the memo version makes about 2n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Recursion: "Split by the last move: from n−1 or from n−2."
 *    Memo:      "ways(k) is asked for many times; cache it."
 *    Loop:      "Each value only needs the previous two, so I keep two variables."
 *
 *  EDGE CASES   n = 1 -> 1; n = 45 fits in int (1836311903).
 * ============================================================================
 */

import java.util.*;

public class E02_ClimbingStairs {

    static int plain(int n) { return n <= 1 ? 1 : plain(n - 1) + plain(n - 2); }

    static int climbStairs(int n) { return memo(n, new int[n + 1]); }
    private static int memo(int n, int[] m) {
        if (n <= 1) return 1;
        if (m[n] != 0) return m[n];
        return m[n] = memo(n - 1, m) + memo(n - 2, m);
    }

    static int loop(int n) { int a = 1, b = 1; for (int i = 2; i <= n; i++) { int c = a + b; a = b; b = c; } return b; }

    public static void main(String[] args) {
        check("example 1", 2, climbStairs(2));
        check("example 2", 3, climbStairs(3));
        check("n = 45", 1836311903, climbStairs(45));
        for (int n = 1; n <= 30; n++) { int want = plain(n); same("memo", want, climbStairs(n)); same("loop", want, loop(n)); }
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
