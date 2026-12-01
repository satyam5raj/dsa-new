/*
 * ============================================================================
 *  MEDIUM 01 : PARTITION EQUAL SUBSET SUM                     LeetCode #416
 *  https://leetcode.com/problems/partition-equal-subset-sum/
 *  Stage 9 · Pattern 94 · 0/1 Knapsack
 *  Run:  java M01_PartitionEqualSubsetSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Can nums (n <= 200, values <= 100) be split into two subsets with equal sums?
 *      [1,5,11,5] -> true ([1,5,5] and [11])        [1,2,3,5] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Equal halves <=> some subset sums to S/2 (S must be even). Boolean 0/1 knapsack:
 *        can[c] |= can[c − x]   for c from S/2 down to x,   can[0] = true
 *    Bitset trick: the set of reachable sums is a bit mask; adding x = OR with itself shifted left by x.
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n)
 *  APPROACH 2 · BOOLEAN KNAPSACK TO S/2                  Time O(n · S)  Space O(S)
 *  APPROACH 3 · BITSET SHIFT-OR                          Time O(n · S / 64)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If the total is odd, no. Otherwise I need a subset summing to half. I track which sums are reachable,
 *     adding numbers one at a time and updating sums from high to low so each number is used once."
 *
 *  EDGE CASES   odd total; single element; a number bigger than S/2 -> skip it.
 * ============================================================================
 */

import java.util.*;

public class M01_PartitionEqualSubsetSum {

    static boolean brute(int[] a) { int S = Arrays.stream(a).sum(); if (S % 2 == 1) return false; for (int m = 0; m < 1 << a.length; m++) { int s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (2 * s == S) return true; } return false; }

    static boolean canPartition(int[] nums) {
        int S = 0; for (int x : nums) S += x;
        if (S % 2 == 1) return false;
        int half = S / 2; boolean[] can = new boolean[half + 1]; can[0] = true;
        for (int x : nums) for (int c = half; c >= x; c--) can[c] |= can[c - x];
        return can[half];
    }

    static boolean bitset(int[] nums) {
        int S = Arrays.stream(nums).sum(); if (S % 2 == 1) return false;
        java.math.BigInteger reach = java.math.BigInteger.ONE;                 // bit s = sum s reachable
        for (int x : nums) reach = reach.or(reach.shiftLeft(x));
        return reach.testBit(S / 2);
    }

    public static void main(String[] args) {
        check("example 1", true, canPartition(new int[]{1, 5, 11, 5}));
        check("example 2", false, canPartition(new int[]{1, 2, 3, 5}));
        Random r = new Random(447);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 1, 20); boolean want = brute(a); same("knapsack", want, canPartition(a)); same("bitset", want, bitset(a)); }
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
