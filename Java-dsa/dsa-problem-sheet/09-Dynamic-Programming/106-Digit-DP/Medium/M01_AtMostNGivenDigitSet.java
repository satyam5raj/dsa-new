/*
 * ============================================================================
 *  MEDIUM 01 : NUMBERS AT MOST N GIVEN DIGIT SET              LeetCode #902
 *  https://leetcode.com/problems/numbers-at-most-n-given-digit-set/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java M01_AtMostNGivenDigitSet.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted distinct digits from '1'..'9' (no 0). Count positive integers <= n (<= 10^9) that can be written
 *    using only those digits (each reusable).
 *      ["1","3","5","7"], 100 -> 20      ["1","4","9"], 1000000000 -> 29523      ["7"], 8 -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Let N have L digits and the set have k digits.
 *      Shorter numbers (length 1..L−1): any digit anywhere -> Σ k^len.
 *      Length L: walk N's digits with "tight": at position i, every set digit < N[i] frees the rest
 *      (k^(L−1−i) each); if N[i] itself is in the set, stay tight and continue; else stop.
 *      If we stay tight through all digits, N itself counts (+1).
 *
 *  APPROACH 1 · GENERATE ALL NUMBERS FROM THE DIGIT SET UP TO n   Time O(answer)
 *  APPROACH 2 · SHORTER LENGTHS + TIGHT WALK (best)               Time O(L · k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Numbers with fewer digits are unconstrained: k^len each. For full-length numbers I go digit by digit:
 *     choosing a smaller allowed digit frees all later positions; choosing N's own digit keeps me tight."
 *
 *  EDGE CASES   N's first digit smaller than every allowed digit; N made only of allowed digits (+1).
 * ============================================================================
 */

import java.util.*;

public class M01_AtMostNGivenDigitSet {

    static int brute(String[] d, int n) {
        int cnt = 0; Deque<Long> q = new ArrayDeque<>(); for (String s : d) q.add((long) (s.charAt(0) - '0'));
        while (!q.isEmpty()) { long x = q.poll(); if (x > n) continue; cnt++; for (String s : d) q.add(x * 10 + (s.charAt(0) - '0')); }
        return cnt;
    }

    static int atMostNGivenDigitSet(String[] digits, int n) {
        String N = String.valueOf(n); int L = N.length(), k = digits.length;
        long total = 0, pow = 1;
        for (int len = 1; len < L; len++) { pow *= k; total += pow; }                 // shorter numbers
        for (int i = 0; i < L; i++) {
            int cur = N.charAt(i) - '0'; long rest = (long) Math.pow(k, L - 1 - i); boolean same = false;
            for (String s : digits) { int d = s.charAt(0) - '0'; if (d < cur) total += rest; else if (d == cur) same = true; }
            if (!same) return (int) total;
        }
        return (int) (total + 1);                                                   // N itself
    }

    public static void main(String[] args) {
        check("example 1", 20, atMostNGivenDigitSet(new String[]{"1", "3", "5", "7"}, 100));
        check("example 2", 29523, atMostNGivenDigitSet(new String[]{"1", "4", "9"}, 1000000000));
        check("example 3", 1, atMostNGivenDigitSet(new String[]{"7"}, 8));
        Random r = new Random(531);
        for (int t = 0; t < 300; t++) {
            String[] d = r.ints(1 + r.nextInt(4), 1, 10).distinct().sorted().mapToObj(String::valueOf).toArray(String[]::new);
            int n = 1 + r.nextInt(5000);
            same("random", brute(d, n), atMostNGivenDigitSet(d, n));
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
