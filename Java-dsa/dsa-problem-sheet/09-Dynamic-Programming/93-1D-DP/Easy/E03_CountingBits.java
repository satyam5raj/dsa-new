/*
 * ============================================================================
 *  EASY 03 : COUNTING BITS                                    LeetCode #338
 *  https://leetcode.com/problems/counting-bits/
 *  Stage 9 · Pattern 93 · 1D DP
 *  Run:  java E03_CountingBits.java
 * ============================================================================
 *
 *  PROBLEM
 *    For every i in 0..n return the number of 1 bits in i. Follow-up: O(n), no built-in popcount.
 *      n 2 -> [0,1,1]        n 5 -> [0,1,1,2,1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Reuse the answer for a SMALLER number that differs by a known bit:
 *      i >> 1 drops the last bit:          bits[i] = bits[i >> 1] + (i & 1)
 *      i & (i − 1) clears the lowest 1:    bits[i] = bits[i & (i − 1)] + 1
 *    Both smaller numbers are already computed when we go i = 1, 2, ..., n.
 *
 *  APPROACH 1 · COUNT BITS OF EACH NUMBER                Time O(n log n)
 *  APPROACH 2 · dp[i] = dp[i >> 1] + (i & 1)             Time O(n)  Space O(1) extra
 *  APPROACH 3 · dp[i] = dp[i & (i − 1)] + 1              Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "i has the same bits as i/2 plus its last bit, and i/2 < i is already in the table — a 1D DP whose
 *     'previous state' is i >> 1 instead of i − 1."
 *
 *  EDGE CASES   n = 0 -> [0].
 * ============================================================================
 */

import java.util.*;

public class E03_CountingBits {

    static int[] naive(int n) { int[] a = new int[n + 1]; for (int i = 0; i <= n; i++) { int x = i, c = 0; while (x > 0) { c += x & 1; x >>= 1; } a[i] = c; } return a; }

    static int[] countBits(int n) { int[] dp = new int[n + 1]; for (int i = 1; i <= n; i++) dp[i] = dp[i >> 1] + (i & 1); return dp; }

    static int[] lowestBit(int n) { int[] dp = new int[n + 1]; for (int i = 1; i <= n; i++) dp[i] = dp[i & (i - 1)] + 1; return dp; }

    public static void main(String[] args) {
        check("example 1", "[0, 1, 1]", Arrays.toString(countBits(2)));
        check("example 2", "[0, 1, 1, 2, 1, 2]", Arrays.toString(countBits(5)));
        for (int n = 0; n <= 300; n += 7) { String want = Arrays.toString(naive(n)); same(">>1", want, Arrays.toString(countBits(n))); same("&(i-1)", want, Arrays.toString(lowestBit(n))); }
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
