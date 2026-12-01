/*
 * ============================================================================
 *  MIXED 08 : MAXIMUM SUM OBTAINED OF ANY PERMUTATION         LeetCode #1589
 *  https://leetcode.com/problems/maximum-sum-obtained-of-any-permutation/
 *  Stage 1 · Mixed Test   ->  PATTERN: Difference Array + Sorting (greedy)
 *  Run:  java X08_MaxSumOfAnyPermutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    requests[i] = [start, end] asks for sum(nums[start..end]). Permute nums to
 *    maximise the TOTAL of all request sums. Return it mod 10^9+7.
 *      nums [1,2,3,4,5], requests [[1,3],[0,1]] -> 19
 *
 *  SIGNAL YOU SHOULD SPOT
 *    The total = Σ nums[i] × (number of requests covering i). "How many ranges
 *    cover each index" = difference array. Then pair the biggest numbers with the
 *    most-covered indexes (sort both).
 *
 *  HOW TO THINK ABOUT IT
 *      index     0  1  2  3  4
 *      [1,3]        +  +  +
 *      [0,1]     +  +
 *      cover     1  2  1  1  0      sorted cover: 2 1 1 1 0
 *      nums sorted desc:              5 4 3 2 1
 *      total = 5·2 + 4·1 + 3·1 + 2·1 + 1·0 = 19
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every permutation -> O(n! · q·n). Only for tiny inputs.
 *    2. Coverage per index by looping each request -> O(q·n), then sort + pair.
 *    3. Coverage with a difference array -> O(n + q), then sort -> O(n log n).
 *
 *  APPROACH 1 · BRUTE FORCE — every permutation            Time O(n! · q · n)
 *  APPROACH 2 · COVERAGE BY LOOPING EACH REQUEST           Time O(q·n + n log n)
 *  APPROACH 3 · DIFFERENCE ARRAY COVERAGE + SORT (best)    Time O(n log n + q)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try all orders of nums: factorial."
 *    Loop:   "Each index contributes value × how many requests include it, so I compute
 *             coverage counts, then by the rearrangement inequality pair the largest
 *             numbers with the largest counts."
 *    Diff:   "Coverage is a range-update problem: +1 at start, −1 after end, prefix sum.
 *             Then sort counts and nums and multiply pairwise, mod 1e9+7. O(n log n + q)."
 *
 *  EDGE CASES   overlapping requests; uncovered indices get the smallest numbers.
 * ============================================================================
 */

import java.util.*;

public class X08_MaxSumOfAnyPermutation {

    static final long MOD = 1_000_000_007L;

    static int maxSumRangeQueryBrute(int[] nums, int[][] req) {
        long[] best = {0};
        permute(nums.clone(), 0, req, best);
        return (int) (best[0] % MOD);
    }
    private static void permute(int[] a, int i, int[][] req, long[] best) {
        if (i == a.length) {
            long s = 0;
            for (int[] q : req) for (int j = q[0]; j <= q[1]; j++) s += a[j];
            best[0] = Math.max(best[0], s);
            return;
        }
        for (int j = i; j < a.length; j++) {
            int t = a[i]; a[i] = a[j]; a[j] = t;
            permute(a, i + 1, req, best);
            t = a[i]; a[i] = a[j]; a[j] = t;
        }
    }

    static int maxSumRangeQueryLoop(int[] nums, int[][] req) {
        int n = nums.length;
        int[] cover = new int[n];
        for (int[] q : req) for (int j = q[0]; j <= q[1]; j++) cover[j]++;
        return pair(nums, cover);
    }

    static int maxSumRangeQuery(int[] nums, int[][] req) {
        int n = nums.length;
        int[] cover = new int[n + 1];
        for (int[] q : req) { cover[q[0]]++; cover[q[1] + 1]--; }
        for (int i = 1; i <= n; i++) cover[i] += cover[i - 1];
        return pair(nums, Arrays.copyOf(cover, n));
    }

    private static int pair(int[] nums, int[] cover) {
        int[] a = nums.clone(), c = cover.clone();
        Arrays.sort(a); Arrays.sort(c);                    // biggest with biggest
        long total = 0;
        for (int i = 0; i < a.length; i++) total = (total + (long) a[i] * c[i]) % MOD;
        return (int) total;
    }

    public static void main(String[] args) {
        check("example 1", 19, maxSumRangeQuery(new int[]{1, 2, 3, 4, 5}, new int[][]{{1, 3}, {0, 1}}));
        check("example 2", 11, maxSumRangeQuery(new int[]{1, 2, 3, 4, 5, 6}, new int[][]{{0, 1}}));
        check("example 3", 47, maxSumRangeQuery(new int[]{1, 2, 3, 4, 5, 10}, new int[][]{{0, 2}, {1, 3}, {1, 1}}));
        Random r = new Random(8);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(6);
            int[] nums = randArray(r, n, 0, 9);
            int[][] req = new int[1 + r.nextInt(4)][];
            for (int i = 0; i < req.length; i++) { int s = r.nextInt(n); req[i] = new int[]{s, s + r.nextInt(n - s)}; }
            int want = maxSumRangeQueryBrute(nums, req);
            same("loop", want, maxSumRangeQueryLoop(nums, req));
            same("diff #" + t, want, maxSumRangeQuery(nums, req));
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
