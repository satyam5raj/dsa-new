/*
 * ============================================================================
 *  EASY 01 : RANGE SUM QUERY - IMMUTABLE                      LeetCode #303
 *  https://leetcode.com/problems/range-sum-query-immutable/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java E01_RangeSumQueryImmutable.java
 * ============================================================================
 *
 *  PROBLEM
 *    Build NumArray(nums), then answer many sumRange(left, right) queries
 *    (inclusive). nums never changes.
 *      nums = [-2,0,3,-5,2,-1]   sumRange(0,2)=1  sumRange(2,5)=-1  sumRange(0,5)=-3
 *
 *  HOW TO THINK ABOUT IT
 *    Precompute pre[i] = sum of the first i elements. Then any range is ONE
 *    subtraction:
 *
 *      nums:     -2   0   3  -5   2  -1
 *      pre:    0  -2  -2   1  -4  -2  -3
 *      sumRange(2,5) = pre[6] - pre[2] = -3 - (-2) = -1
 *
 *    The extra leading 0 means no special case for left = 0.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: loop from left to right per query -> O(n) each.
 *    2. "Many queries, data doesn't change" -> precompute once.
 *    3. Mention: if nums CAN change, use a Fenwick/segment tree (patterns 116-117).
 *
 *  APPROACH 1 · BRUTE FORCE — sum each query              Build O(1), Query O(n)
 *  APPROACH 2 · PREFIX SUM ARRAY (best)                   Build O(n), Query O(1), Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    10^4 queries on 10^4 elements: 10^8 additions vs 10^4 subtractions. Work done
 *    once at build time is shared by every query.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Each query loops over the range: O(n) per query."
 *    Prefix:"I precompute pre[i] = sum of the first i numbers, with pre[0] = 0. A range
 *            sum is pre[right+1] − pre[left]: O(1) per query after O(n) setup."
 *
 *  EDGE CASES   left == right; whole array; negative numbers.
 * ============================================================================
 */

import java.util.*;

public class E01_RangeSumQueryImmutable {

    static class NumArrayBrute {
        final int[] nums;
        NumArrayBrute(int[] nums) { this.nums = nums; }
        int sumRange(int l, int r) { int s = 0; for (int i = l; i <= r; i++) s += nums[i]; return s; }
    }

    static class NumArray {
        final int[] pre;                       // pre[i] = nums[0] + ... + nums[i-1]
        NumArray(int[] nums) {
            pre = new int[nums.length + 1];
            for (int i = 0; i < nums.length; i++) pre[i + 1] = pre[i] + nums[i];
        }
        int sumRange(int l, int r) { return pre[r + 1] - pre[l]; }
    }

    public static void main(String[] args) {
        NumArray na = new NumArray(new int[]{-2, 0, 3, -5, 2, -1});
        check("sumRange(0,2)", 1, na.sumRange(0, 2));
        check("sumRange(2,5)", -1, na.sumRange(2, 5));
        check("sumRange(0,5)", -3, na.sumRange(0, 5));
        Random r = new Random(1);
        for (int t = 0; t < 100; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -9, 9);
            NumArrayBrute b = new NumArrayBrute(a);
            NumArray f = new NumArray(a);
            for (int q = 0; q < 10; q++) {
                int l = r.nextInt(a.length), rr = l + r.nextInt(a.length - l);
                same("range " + l + ".." + rr, b.sumRange(l, rr), f.sumRange(l, rr));
            }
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
