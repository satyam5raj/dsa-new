/*
 * ============================================================================
 *  HARD 01 : PERMUTATION SEQUENCE                             LeetCode #60
 *  https://leetcode.com/problems/permutation-sequence/
 *  Stage 4 · Pattern 35 · Permutations
 *  Run:  java H01_PermutationSequence.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the k-th permutation (1-indexed, lexicographic) of 1..n as a string. n <= 9.
 *      n=3, k=3 -> "213"     n=4, k=9 -> "2314"
 *
 *  HOW TO THINK ABOUT IT
 *    Permutations come in BLOCKS: the (n-1)! permutations starting with 1, then the
 *    (n-1)! starting with 2, ... So the first digit is block number (k-1) / (n-1)!.
 *    Remove it and repeat with k' = (k-1) % (n-1)! on the remaining digits
 *    (the "factorial number system").
 *
 *      n=4, k=9 -> k-1 = 8, digits [1,2,3,4]
 *      3! = 6:  8 / 6 = 1 -> digit 2,   8 % 6 = 2,   left [1,3,4]
 *      2! = 2:  2 / 2 = 1 -> digit 3,   2 % 2 = 0,   left [1,4]
 *      1! = 1:  0 / 1 = 0 -> digit 1,                left [4]
 *      0!:      digit 4                -> "2314"
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: generate permutations in order until the k-th -> O(n · k) with next
 *       permutation (k up to 9! = 362880).
 *    2. Factorial number system -> O(n^2) (removing from a list), no enumeration.
 *
 *  APPROACH 1 · BRUTE FORCE — next permutation k-1 times   Time O(n · k)
 *  APPROACH 2 · FACTORIAL NUMBER SYSTEM (best)             Time O(n^2)   Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We skip whole blocks of (n-1)! permutations with one division instead of walking
 *    through them.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Start from 123…n and apply next permutation k−1 times."
 *    Math:  "Each leading digit owns a block of (n−1)! permutations, so index (k−1)/(n−1)! in
 *            the remaining digits is the first digit; continue with the remainder on the
 *            remaining digits and smaller factorials."
 *
 *  EDGE CASES   k = 1 (sorted); k = n! (reverse sorted); use k-1 (0-indexed) to avoid off-by-one.
 * ============================================================================
 */

import java.util.*;

public class H01_PermutationSequence {

    static String getPermutationBrute(int n, int k) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        for (int step = 1; step < k; step++) next(a);
        StringBuilder sb = new StringBuilder();
        for (int x : a) sb.append(x);
        return sb.toString();
    }
    private static void next(int[] a) {
        int i = a.length - 2;
        while (i >= 0 && a[i] >= a[i + 1]) i--;
        if (i >= 0) { int j = a.length - 1; while (a[j] <= a[i]) j--; int t = a[i]; a[i] = a[j]; a[j] = t; }
        for (int L = i + 1, R = a.length - 1; L < R; L++, R--) { int t = a[L]; a[L] = a[R]; a[R] = t; }
    }

    static String getPermutation(int n, int k) {
        List<Integer> digits = new ArrayList<>();
        int[] fact = new int[n + 1];
        fact[0] = 1;
        for (int i = 1; i <= n; i++) { fact[i] = fact[i - 1] * i; digits.add(i); }
        k--;                                              // 0-indexed
        StringBuilder sb = new StringBuilder();
        for (int len = n; len >= 1; len--) {
            int block = k / fact[len - 1];                // which leading digit
            sb.append(digits.remove(block));
            k %= fact[len - 1];
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        check("n=3 k=3", "213", getPermutation(3, 3));
        check("n=4 k=9", "2314", getPermutation(4, 9));
        check("n=3 k=1", "123", getPermutation(3, 1));
        check("n=9 k=9!", "987654321", getPermutation(9, 362880));
        for (int n = 1; n <= 6; n++) {
            int f = 1;
            for (int i = 2; i <= n; i++) f *= i;
            for (int k = 1; k <= f; k++) same("n=" + n + " k=" + k, getPermutationBrute(n, k), getPermutation(n, k));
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
