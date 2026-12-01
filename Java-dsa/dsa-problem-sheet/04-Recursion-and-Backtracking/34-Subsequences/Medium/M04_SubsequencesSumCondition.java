/*
 * ============================================================================
 *  MEDIUM 04 : NUMBER OF SUBSEQUENCES THAT SATISFY THE GIVEN SUM CONDITION   LC #1498
 *  https://leetcode.com/problems/number-of-subsequences-that-satisfy-the-given-sum-condition/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java M04_SubsequencesSumCondition.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count non-empty subsequences whose min + max <= target, mod 10^9 + 7.
 *      [3,5,6,7], target 9 -> 4   ([3],[3,5],[3,5,6],[3,6])
 *
 *  HOW TO THINK ABOUT IT
 *    The condition depends only on min and max, not on order, so a subsequence is
 *    just a subset -> SORT. Fix the minimum at index L. The valid maximums are
 *    a[L..R] where R is the largest index with a[L] + a[R] <= target. Elements
 *    between L+1 and R can be in or out freely: 2^(R - L) subsets have min a[L].
 *
 *      sorted [3,5,6,7], target 9
 *      L=0 (3): R=2 (3+6 <= 9) -> 2^2 = 4 subsets   {3}, {3,5}, {3,6}, {3,5,6}
 *      L=1 (5): 5+5 > 9 -> stop (R < L)
 *
 *    Two pointers: as L grows, R only shrinks.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subset, track min and max -> O(n · 2^n).
 *    2. Sort + for each L binary search R -> O(n log n).
 *    3. Sort + two pointers + precomputed powers of two mod M -> O(n log n) (sort-bound).
 *
 *  APPROACH 1 · BRUTE FORCE — every subset                Time O(n · 2^n)
 *  APPROACH 2 · SORT + BINARY SEARCH PER MINIMUM          Time O(n log n)
 *  APPROACH 3 · SORT + TWO POINTERS + POW2 TABLE (best)   Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Instead of listing subsets we count them in bulk: with the minimum fixed, the
 *    free middle elements contribute a power of two.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Enumerate subsets and test min + max."
 *    Best:  "Order doesn't matter, so I sort. For a minimum at L, any subset of the elements
 *            L+1..R works as long as a[L] + a[R] <= target, giving 2^(R−L) subsets. When the
 *            sum is too big I move R left, otherwise count and move L right. Precompute powers
 *            of two mod 1e9+7."
 *
 *  EDGE CASES   single element (counted when 2·x <= target); nothing valid -> 0; the mod.
 * ============================================================================
 */

import java.util.*;

public class M04_SubsequencesSumCondition {

    static final long MOD = 1_000_000_007L;

    static int numSubseqBrute(int[] a, int target) {
        long cnt = 0;
        for (int mask = 1; mask < (1 << a.length); mask++) {
            int mn = Integer.MAX_VALUE, mx = Integer.MIN_VALUE;
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) { mn = Math.min(mn, a[i]); mx = Math.max(mx, a[i]); }
            if (mn + mx <= target) cnt++;
        }
        return (int) (cnt % MOD);
    }

    static int numSubseqBinary(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        long[] pow = pow2(a.length);
        long cnt = 0;
        for (int L = 0; L < a.length; L++) {
            int lo = L, hi = a.length - 1, R = -1;               // largest R with a[L] + a[R] <= target
            while (lo <= hi) { int mid = (lo + hi) >>> 1; if (a[L] + a[mid] <= target) { R = mid; lo = mid + 1; } else hi = mid - 1; }
            if (R >= L) cnt = (cnt + pow[R - L]) % MOD;
        }
        return (int) cnt;
    }

    static int numSubseq(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        long[] pow = pow2(a.length);
        long cnt = 0;
        int L = 0, R = a.length - 1;
        while (L <= R) {
            if (a[L] + a[R] > target) R--;                       // max too big for this min
            else { cnt = (cnt + pow[R - L]) % MOD; L++; }        // all subsets of (L, R] with min a[L]
        }
        return (int) cnt;
    }

    static long[] pow2(int n) { long[] p = new long[n + 1]; p[0] = 1; for (int i = 1; i <= n; i++) p[i] = p[i - 1] * 2 % MOD; return p; }

    public static void main(String[] args) {
        check("[3,5,6,7] t=9", 4, numSubseq(new int[]{3, 5, 6, 7}, 9));
        check("[3,3,6,8] t=10", 6, numSubseq(new int[]{3, 3, 6, 8}, 10));
        check("[2,3,3,4,6,7] t=12", 61, numSubseq(new int[]{2, 3, 3, 4, 6, 7}, 12));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 10);
            int target = 1 + r.nextInt(20);
            int want = numSubseqBrute(a, target);
            same("binary", want, numSubseqBinary(a, target));
            same("two pointers " + Arrays.toString(a) + " t=" + target, want, numSubseq(a, target));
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
