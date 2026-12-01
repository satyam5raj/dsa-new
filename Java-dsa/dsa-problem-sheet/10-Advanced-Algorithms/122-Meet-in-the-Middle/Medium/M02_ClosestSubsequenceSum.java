/*
 * ============================================================================
 *  MEDIUM 02 : CLOSEST SUBSEQUENCE SUM                        LeetCode #1755
 *  https://leetcode.com/problems/closest-subsequence-sum/
 *  Stage 10 · Pattern 122 · Meet in the Middle
 *  Run:  java M02_ClosestSubsequenceSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    n <= 40 numbers in [−10^7, 10^7], goal in [−10^9, 10^9]. Minimise |sum(subsequence) − goal| (the empty
 *    subsequence counts).
 *      [5,-7,3,5], 6 -> 0      [7,-9,15,-2], -5 -> 1      [1,2,3], -7 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Halves of 20: all subset sums L and R, both sorted. Two pointers: i from the smallest L, j from the
 *    largest R; if L[i] + R[j] < goal move i up, else move j down — tracking the best difference. Each
 *    pointer moves at most 2^20 times.
 *
 *  APPROACH 1 · ALL 2^n SUBSETS                          Time O(2^n)
 *  APPROACH 2 · HALVES + SORT + TWO POINTERS (best)      Time O(2^(n/2) · n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A subsequence sum is a left-half sum plus a right-half sum. With both lists sorted, finding the pair
 *     whose total is closest to the goal is the classic two-sum-closest two-pointer walk."
 *
 *  EDGE CASES   goal reachable exactly -> 0; empty subsequence (sum 0) is allowed.
 * ============================================================================
 */

import java.util.*;

public class M02_ClosestSubsequenceSum {

    static long brute(int[] a, int goal) { long best = Long.MAX_VALUE; for (int m = 0; m < 1 << a.length; m++) { long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; best = Math.min(best, Math.abs(s - goal)); } return best; }

    static int[] sums(int[] a, int from, int to) { int len = to - from; int[] out = new int[1 << len]; for (int m = 1; m < 1 << len; m++) out[m] = out[m & (m - 1)] + a[from + Integer.numberOfTrailingZeros(m)]; Arrays.sort(out); return out; }

    static int minAbsDifference(int[] nums, int goal) {
        int n = nums.length; int[] L = sums(nums, 0, n / 2), R = sums(nums, n / 2, n);
        long best = Long.MAX_VALUE;
        for (int i = 0, j = R.length - 1; i < L.length && j >= 0; ) {
            long s = (long) L[i] + R[j];
            best = Math.min(best, Math.abs(s - goal));
            if (s < goal) i++; else if (s > goal) j--; else return 0;
        }
        return (int) best;
    }

    public static void main(String[] args) {
        check("example 1", 0, minAbsDifference(new int[]{5, -7, 3, 5}, 6));
        check("example 2", 1, minAbsDifference(new int[]{7, -9, 15, -2}, -5));
        check("example 3", 7, minAbsDifference(new int[]{1, 2, 3}, -7));
        Random r = new Random(656);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(14), -50, 50); int g = r.nextInt(401) - 200; same("random", (int) brute(a, g), minAbsDifference(a, g)); }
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
