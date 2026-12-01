/*
 * ============================================================================
 *  EASY 04 : GUESS NUMBER HIGHER OR LOWER                     LeetCode #374
 *  https://leetcode.com/problems/guess-number-higher-or-lower/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java E04_GuessNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    A number in 1..n is picked. guess(x) returns -1 if the pick is LOWER than x,
 *    1 if HIGHER, 0 if correct. Find the pick.
 *
 *  HOW TO THINK ABOUT IT
 *    Each answer tells you which half the pick is in — classic binary search with
 *    a three-way comparison:
 *
 *      n = 10, pick 6
 *      guess(5) ->  1 (higher)  lo = 6
 *      guess(8) -> -1 (lower)   hi = 7
 *      guess(6) ->  0           found
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear: guess 1, 2, 3 ... -> O(n) calls.
 *    2. Binary search on [1, n] -> O(log n) calls.
 *    3. If asked: ternary search uses MORE calls in the worst case
 *       (2·log3 n > log2 n), so binary search is optimal for this API.
 *
 *  APPROACH 1 · BRUTE FORCE — guess every number           Calls O(n)
 *  APPROACH 2 · BINARY SEARCH (best)                       Calls O(log n)
 *  APPROACH 3 · TERNARY SEARCH (not better!)               Calls ~2·log3(n) ≈ 1.26·log2(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Every call removes half of the remaining candidates.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear:  "Try every number: up to n calls."
 *    Binary:  "Guess the middle; 'higher' discards the lower half, 'lower' the upper half.
 *              About log2(n) calls, with lo + (hi − lo)/2 for overflow safety."
 *    Ternary: "Splitting in three needs two calls per round, which works out worse."
 *
 *  EDGE CASES   pick = 1 or n; n = 2^31 - 1.
 * ============================================================================
 */

import java.util.*;

public class E04_GuessNumber {

    static int pick;
    static long calls;
    static int guess(int x) { calls++; return Integer.compare(pick, x); }   // -1 lower, 1 higher, 0 equal

    static int guessLinear(int n) {
        for (int x = 1; x <= n; x++) if (guess(x) == 0) return x;
        return -1;
    }

    static int guessNumber(int n) {
        int lo = 1, hi = n;
        while (true) {
            int mid = lo + (hi - lo) / 2, g = guess(mid);
            if (g == 0) return mid;
            if (g < 0) hi = mid - 1; else lo = mid + 1;
        }
    }

    static int guessTernary(int n) {
        int lo = 1, hi = n;
        while (true) {
            int m1 = lo + (hi - lo) / 3, m2 = hi - (hi - lo) / 3;
            int g1 = guess(m1);
            if (g1 == 0) return m1;
            if (g1 < 0) { hi = m1 - 1; continue; }
            int g2 = guess(m2);
            if (g2 == 0) return m2;
            if (g2 > 0) lo = m2 + 1; else { lo = m1 + 1; hi = m2 - 1; }
        }
    }

    public static void main(String[] args) {
        pick = 6; check("n=10 pick=6", 6, guessNumber(10));
        pick = 1; check("n=1 pick=1", 1, guessNumber(1));
        pick = Integer.MAX_VALUE; calls = 0;
        check("n=2^31-1", Integer.MAX_VALUE, guessNumber(Integer.MAX_VALUE));
        check("<= 32 calls", true, calls <= 32);
        long binCalls = 0, terCalls = 0;
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(1000);
            pick = 1 + r.nextInt(n);
            same("binary", guessLinear(n), guessNumber(n));
            calls = 0; guessNumber(n); binCalls += calls;
            calls = 0; same("ternary", pick, guessTernary(n)); terCalls += calls;
        }
        check("ternary uses more calls on average", true, terCalls > binCalls);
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
