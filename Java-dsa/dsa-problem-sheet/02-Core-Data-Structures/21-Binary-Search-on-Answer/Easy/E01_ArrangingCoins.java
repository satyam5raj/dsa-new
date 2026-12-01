/*
 * ============================================================================
 *  EASY 01 : ARRANGING COINS                                  LeetCode #441
 *  https://leetcode.com/problems/arranging-coins/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java E01_ArrangingCoins.java
 * ============================================================================
 *
 *  PROBLEM
 *    Build a staircase with n coins: row i has i coins. Return the number of
 *    COMPLETE rows.   n = 5 -> 2  (1 + 2 = 3, the 3rd row needs 3 but only 2 left)
 *
 *  HOW TO THINK ABOUT IT
 *    k complete rows need k(k+1)/2 coins. Find the largest k with k(k+1)/2 <= n.
 *    "Largest k such that a monotone condition holds" -> binary search on k.
 *
 *      k          1  2  3  4
 *      coins      1  3  6  10      n = 8 -> largest k with coins <= 8 is 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: subtract 1, 2, 3, ... until you can't -> O(√n).
 *    2. Binary search k in [0, n] with long arithmetic -> O(log n).
 *    3. Math: k = floor((sqrt(8n + 1) - 1) / 2) -> O(1) (watch floating error).
 *
 *  APPROACH 1 · BRUTE FORCE — build row by row            Time O(√n)     Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON k                        Time O(log n)  Space O(1)
 *  APPROACH 3 · QUADRATIC FORMULA (best)                  Time O(1)      Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The answer is defined by a monotone inequality, so it can be searched, and here
 *    even solved in closed form.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Keep subtracting the next row size: about √n steps."
 *    Binary: "k rows cost k(k+1)/2, which grows with k, so I binary search the largest k
 *             whose cost fits in n, using long to avoid overflow."
 *    Math:   "Solving k² + k − 2n <= 0 gives k = ⌊(√(8n+1) − 1)/2⌋; I'd double-check the
 *             integer result because of floating point."
 *
 *  EDGE CASES   n = 1; n = 2^31 - 1 (overflow in k(k+1)/2).
 * ============================================================================
 */

import java.util.*;

public class E01_ArrangingCoins {

    static int arrangeBrute(int n) {
        long left = n;
        int row = 0;
        while (left >= row + 1) { row++; left -= row; }
        return row;
    }

    static int arrangeCoins(int n) {
        long lo = 0, hi = n;
        while (lo < hi) {                                  // largest k with k(k+1)/2 <= n
            long mid = lo + (hi - lo + 1) / 2;             // upper mid for "maximise"
            if (mid * (mid + 1) / 2 <= n) lo = mid; else hi = mid - 1;
        }
        return (int) lo;
    }

    static int arrangeMath(int n) {
        long k = (long) ((Math.sqrt(8.0 * n + 1) - 1) / 2);
        while (k * (k + 1) / 2 > n) k--;                   // guard against rounding up
        while ((k + 1) * (k + 2) / 2 <= n) k++;            // and rounding down
        return (int) k;
    }

    public static void main(String[] args) {
        check("n=5", 2, arrangeCoins(5));
        check("n=8", 3, arrangeCoins(8));
        check("n=1", 1, arrangeCoins(1));
        check("n=2^31-1", 65535, arrangeCoins(Integer.MAX_VALUE));
        check("math n=2^31-1", 65535, arrangeMath(Integer.MAX_VALUE));
        Random r = new Random(1);
        for (int t = 0; t < 1000; t++) {
            int n = t < 300 ? t + 1 : 1 + r.nextInt(Integer.MAX_VALUE);
            int want = arrangeBrute(n);
            same("binary n=" + n, want, arrangeCoins(n));
            same("math n=" + n, want, arrangeMath(n));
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
