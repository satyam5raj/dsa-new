/*
 * ============================================================================
 *  EASY 01 : SUM OF ALL SUBSET XOR TOTALS  (revisited with bitmasks)   LeetCode #1863
 *  https://leetcode.com/problems/sum-of-all-subset-xor-totals/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java E01_SubsetXorSum.java
 *  Full write-up (recursion, OR trick): 04-Recursion-and-Backtracking/33-Subsets/Easy/E02_SumOfSubsetXorTotals.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The warm-up for bitmasks: every integer m in [0, 2^n) IS a subset (bit i = take nums[i]). Iterating
 *    masks replaces the recursion. A DP touch: xorOf[mask] = xorOf[mask without lowest bit] ^ nums[lowest
 *    bit] — each subset's XOR from a smaller subset in O(1).
 *    And the math: each bit set in ANY element is set in exactly half the subsets' XORs -> (OR of all) · 2^(n−1).
 *      [1,3] -> 6      [5,1,6] -> 28      [3,4,5,6,7,8] -> 480
 *
 *  APPROACH 1 · ENUMERATE MASKS, XOR EACH FROM SCRATCH   Time O(2^n · n)
 *  APPROACH 2 · xorOf[mask] FROM mask & (mask − 1)       Time O(2^n)
 *  APPROACH 3 · OR TRICK                                 Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Masks enumerate subsets; removing the lowest set bit gives a smaller subset whose XOR I already
 *     know. Mathematically each bit appears in half of the subset XORs, so it's OR·2^(n−1)."
 * ============================================================================
 */

import java.util.*;

public class E01_SubsetXorSum {

    static int scratch(int[] a) { int n = a.length, s = 0; for (int m = 0; m < 1 << n; m++) { int x = 0; for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) x ^= a[i]; s += x; } return s; }

    static int subsetXORSum(int[] nums) {
        int n = nums.length; int[] xorOf = new int[1 << n]; int sum = 0;
        for (int m = 1; m < 1 << n; m++) {
            int low = Integer.numberOfTrailingZeros(m);
            xorOf[m] = xorOf[m & (m - 1)] ^ nums[low];
            sum += xorOf[m];
        }
        return sum;
    }

    static int orTrick(int[] a) { int or = 0; for (int x : a) or |= x; return or << (a.length - 1); }

    public static void main(String[] args) {
        check("example 1", 6, subsetXORSum(new int[]{1, 3}));
        check("example 2", 28, subsetXORSum(new int[]{5, 1, 6}));
        check("example 3", 480, subsetXORSum(new int[]{3, 4, 5, 6, 7, 8}));
        Random r = new Random(523);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 1, 20); int want = scratch(a); same("dp", want, subsetXORSum(a)); same("or", want, orTrick(a)); }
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
