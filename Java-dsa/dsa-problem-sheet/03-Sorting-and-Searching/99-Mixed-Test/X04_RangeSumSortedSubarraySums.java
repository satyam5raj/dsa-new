/*
 * ============================================================================
 *  MIXED 04 : RANGE SUM OF SORTED SUBARRAY SUMS               LeetCode #1508
 *  https://leetcode.com/problems/range-sum-of-sorted-subarray-sums/
 *  Stage 3 · Mixed Test   ->  PATTERN: K-way merge with a heap
 *  Run:  java X04_RangeSumSortedSubarraySums.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums are positive. Take all n(n+1)/2 subarray sums, sort them, and return the
 *    sum of positions left..right (1-indexed), mod 10^9 + 7.
 *      [1,2,3,4], n=4, left 1, right 5 -> 13   (sorted sums 1,2,3,3,4,5,6,7,9,10)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    For a fixed START index i, the sums nums[i], nums[i]+nums[i+1], ... are
 *    INCREASING (positive numbers) -> n sorted lists -> k-way merge; pop exactly
 *    `right` times, adding the popped values from position `left` on.
 *
 *  HOW TO THINK ABOUT IT
 *      start 0: 1  3  6  10
 *      start 1: 2  5  9
 *      start 2: 3  7
 *      start 3: 4
 *      heap of heads (1, 2, 3, 4): pop 1 -> push 3; pop 2 -> push 5; pop 3; pop 3 -> ...
 *
 *  APPROACH 1 · BRUTE FORCE — all sums, sort                 Time O(n^2 log n)   Space O(n^2)
 *  APPROACH 2 · K-WAY MERGE OF START-INDEX LISTS (best here) Time O(right · log n)  Space O(n)
 *  (Binary search on the sum value + two-pointer counting gives O(n log S) — see pattern 21.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Generate all n(n+1)/2 subarray sums, sort, add up positions left..right."
 *    Merge: "Each start index yields an increasing sequence of sums, so the sorted list of all
 *            sums is a k-way merge of n sorted lists. A min-heap of (sum, start, end) pops them
 *            in order; I pop right times and add the ones from position left. O(right log n)."
 *
 *  EDGE CASES   left == right; the mod; n = 1.
 * ============================================================================
 */

import java.util.*;

public class X04_RangeSumSortedSubarraySums {

    static final long MOD = 1_000_000_007L;

    static int rangeSumBrute(int[] nums, int n, int left, int right) {
        List<Long> sums = new ArrayList<>();
        for (int i = 0; i < n; i++) { long s = 0; for (int j = i; j < n; j++) sums.add(s += nums[j]); }
        Collections.sort(sums);
        long total = 0;
        for (int p = left; p <= right; p++) total = (total + sums.get(p - 1)) % MOD;
        return (int) total;
    }

    static int rangeSum(int[] nums, int n, int left, int right) {
        PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(x -> x[0]));   // {sum, start, end}
        for (int i = 0; i < n; i++) pq.offer(new long[]{nums[i], i, i});
        long total = 0;
        for (int p = 1; p <= right; p++) {
            long[] top = pq.poll();
            if (p >= left) total = (total + top[0]) % MOD;
            int end = (int) top[2] + 1;
            if (end < n) pq.offer(new long[]{top[0] + nums[end], top[1], end});   // extend the same start
        }
        return (int) total;
    }

    public static void main(String[] args) {
        check("example 1", 13, rangeSum(new int[]{1, 2, 3, 4}, 4, 1, 5));
        check("example 2", 6, rangeSum(new int[]{1, 2, 3, 4}, 4, 3, 4));
        check("example 3", 50, rangeSum(new int[]{1, 2, 3, 4}, 4, 1, 10));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(8);
            int[] a = randArray(r, n, 1, 20);
            int total = n * (n + 1) / 2, L = 1 + r.nextInt(total), R = L + r.nextInt(total - L + 1);
            same(Arrays.toString(a) + " [" + L + "," + R + "]", rangeSumBrute(a, n, L, R), rangeSum(a, n, L, R));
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
