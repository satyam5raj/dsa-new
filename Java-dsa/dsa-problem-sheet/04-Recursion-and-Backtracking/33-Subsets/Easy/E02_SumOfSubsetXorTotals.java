/*
 * ============================================================================
 *  EASY 02 : SUM OF ALL SUBSET XOR TOTALS                     LeetCode #1863
 *  https://leetcode.com/problems/sum-of-all-subset-xor-totals/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java E02_SumOfSubsetXorTotals.java
 * ============================================================================
 *
 *  PROBLEM
 *    The XOR total of a subset is the XOR of its elements (0 for the empty set).
 *    Return the sum of XOR totals over ALL subsets.
 *      [1,3] -> 6   (0 + 1 + 3 + 1^3=2)      [5,1,6] -> 28
 *
 *  HOW TO THINK ABOUT IT
 *    Brute force: enumerate subsets, carrying the running XOR down the recursion.
 *
 *    Math shortcut (per bit): a bit b contributes 2^b to a subset's XOR iff an ODD
 *    number of the chosen elements have bit b set. If at least one element has bit b,
 *    EXACTLY HALF of all 2^n subsets have an odd count (toggle that one element to
 *    pair the subsets up). So every bit present in ANY element contributes
 *    2^b · 2^(n-1):
 *        answer = (OR of all elements) · 2^(n-1)
 *
 *      [5,1,6]: OR = 101 | 001 | 110 = 111 = 7,  7 · 2^2 = 28 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Enumerate subsets (recursion or bitmask) -> O(2^n) with a running XOR.
 *    2. Per-bit counting argument -> OR · 2^(n-1) -> O(n).
 *
 *  APPROACH 1 · BITMASK ENUMERATION                       Time O(n · 2^n)
 *  APPROACH 2 · RECURSION WITH RUNNING XOR                Time O(2^n)
 *  APPROACH 3 · OR OF ALL × 2^(n-1) (best)                Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We only need an aggregate, not the subsets themselves, and each bit's
 *    contribution can be counted in closed form.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Enumerate: "Recurse include/exclude, passing the XOR so far; add it at the leaves."
 *    Math:      "Look at one bit. If any element has it, flipping that element's membership
 *                pairs subsets with odd and even counts of that bit, so exactly half of the
 *                2^n subsets have it set in their XOR. Summing over bits gives OR × 2^(n−1)."
 *
 *  EDGE CASES   n = 1; all zeros -> 0.
 * ============================================================================
 */

import java.util.*;

public class E02_SumOfSubsetXorTotals {

    static int subsetXORSumMask(int[] a) {
        int n = a.length, sum = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            int x = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) x ^= a[i];
            sum += x;
        }
        return sum;
    }

    static int subsetXORSumRec(int[] a) { return rec(a, 0, 0); }
    private static int rec(int[] a, int i, int xor) {
        if (i == a.length) return xor;
        return rec(a, i + 1, xor ^ a[i]) + rec(a, i + 1, xor);   // take + skip
    }

    static int subsetXORSum(int[] a) {
        int or = 0;
        for (int x : a) or |= x;
        return or << (a.length - 1);                              // OR · 2^(n-1)
    }

    public static void main(String[] args) {
        check("[1,3]", 6, subsetXORSum(new int[]{1, 3}));
        check("[5,1,6]", 28, subsetXORSum(new int[]{5, 1, 6}));
        check("[3,4,5,6,7,8]", 480, subsetXORSum(new int[]{3, 4, 5, 6, 7, 8}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 20);
            int want = subsetXORSumMask(a);
            same("recursion", want, subsetXORSumRec(a));
            same("math " + Arrays.toString(a), want, subsetXORSum(a));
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
