/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM SWAP                                   LeetCode #670
 *  https://leetcode.com/problems/maximum-swap/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java M02_MaximumSwap.java
 * ============================================================================
 *
 *  PROBLEM
 *    Swap two digits of num at most once to get the maximum value. num ≤ 10^8.
 *      2736 -> 7236       9973 -> 9973
 *
 *  HOW TO THINK ABOUT IT
 *    The most significant position that can be improved should be improved, with the LARGEST larger
 *    digit available later — and if that digit appears several times, use its LAST occurrence (so the
 *    smaller digit lands as far right as possible).
 *    last[d] = last index of digit d. For i from left: for d from 9 down to digit[i] + 1: if
 *    last[d] > i -> swap i with last[d], done.
 *
 *  APPROACH 1 · TRY ALL PAIRS OF POSITIONS               Time O(d^2)
 *  APPROACH 2 · LAST OCCURRENCE OF EACH DIGIT (best)     Time O(d · 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Scanning from the most significant digit, the first digit that has a bigger digit somewhere to its
 *     right is where the swap must happen. Pair it with the biggest such digit, using its last
 *     occurrence."
 *
 *  EDGE CASES   already maximal (non-increasing digits); repeated max digits (98368 -> 98863).
 * ============================================================================
 */

import java.util.*;

public class M02_MaximumSwap {

    static int brute(int num) {
        char[] c = String.valueOf(num).toCharArray(); int best = num;
        for (int i = 0; i < c.length; i++) for (int j = i + 1; j < c.length; j++) {
            char t = c[i]; c[i] = c[j]; c[j] = t; best = Math.max(best, Integer.parseInt(new String(c))); t = c[i]; c[i] = c[j]; c[j] = t;
        }
        return best;
    }

    static int maximumSwap(int num) {
        char[] c = String.valueOf(num).toCharArray();
        int[] last = new int[10];
        for (int i = 0; i < c.length; i++) last[c[i] - '0'] = i;
        for (int i = 0; i < c.length; i++)
            for (int d = 9; d > c[i] - '0'; d--)
                if (last[d] > i) { char t = c[i]; c[i] = c[last[d]]; c[last[d]] = t; return Integer.parseInt(new String(c)); }
        return num;
    }

    public static void main(String[] args) {
        check("example 1", 7236, maximumSwap(2736));
        check("example 2", 9973, maximumSwap(9973));
        check("last occurrence", 98863, maximumSwap(98368));
        Random r = new Random(365);
        for (int t = 0; t < 500; t++) { int x = r.nextInt(100_000_001); same("random " + x, brute(x), maximumSwap(x)); }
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
