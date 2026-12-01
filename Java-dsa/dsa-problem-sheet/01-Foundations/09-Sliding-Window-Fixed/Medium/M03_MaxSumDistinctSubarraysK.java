/*
 * ============================================================================
 *  MEDIUM 03 : MAXIMUM SUM OF DISTINCT SUBARRAYS WITH LENGTH K   LeetCode #2461
 *  https://leetcode.com/problems/maximum-sum-of-distinct-subarrays-with-length-k/
 *  Stage 1 · Pattern 09 · Sliding Window — Fixed Size
 *  Run:  java M03_MaxSumDistinctSubarraysK.java
 * ============================================================================
 *
 *  PROBLEM
 *    Among subarrays of length k whose elements are ALL DISTINCT, return the
 *    maximum sum (0 if none).
 *      [1,5,4,2,9,9,9], k = 3 -> 15   ([4,2,9])
 *
 *  HOW TO THINK ABOUT IT
 *    Slide a window of size k keeping two things up to date:
 *      sum            (rolling)
 *      count map      value -> occurrences; window is distinct iff map.size() == k
 *
 *      [1 5 4] sum 10 distinct ✓
 *        [5 4 2] 11 ✓
 *          [4 2 9] 15 ✓  ← best
 *            [2 9 9] ✗ (size 2)
 *              [9 9 9] ✗
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each window build a set and a sum -> O(n·k).
 *    2. Rolling sum + HashMap counts; remove keys whose count hits 0 so size()
 *       is the distinct count. Use long for the sum (values up to 10^5, k up to 10^5).
 *
 *  APPROACH 1 · BRUTE FORCE — set + sum per window        Time O(n·k)  Space O(k)
 *  APPROACH 2 · ROLLING SUM + COUNT MAP (best)            Time O(n)    Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Both the sum and the distinct-check are maintained incrementally: O(1)
 *    average per slide instead of O(k).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For every window of length k, put elements in a set; if the set has k
 *            elements, compare the sum. O(n·k)."
 *    Best:  "Maintain a rolling sum and a value→count map. When an element leaves and
 *            its count drops to 0 I remove the key, so map.size() equals the number of
 *            distinct values. If it equals k, the window qualifies. O(n), long sum."
 *
 *  EDGE CASES   no distinct window -> 0; k = 1; large sums (long).
 * ============================================================================
 */

import java.util.*;

public class M03_MaxSumDistinctSubarraysK {

    static long maximumSubarraySumBrute(int[] a, int k) {
        long best = 0;
        for (int i = 0; i + k <= a.length; i++) {
            Set<Integer> s = new HashSet<>();
            long sum = 0;
            for (int j = i; j < i + k; j++) { s.add(a[j]); sum += a[j]; }
            if (s.size() == k) best = Math.max(best, sum);
        }
        return best;
    }

    static long maximumSubarraySum(int[] a, int k) {
        Map<Integer, Integer> cnt = new HashMap<>();
        long sum = 0, best = 0;
        for (int r = 0; r < a.length; r++) {
            sum += a[r];
            cnt.merge(a[r], 1, Integer::sum);                     // enters
            if (r >= k) {
                int out = a[r - k];
                sum -= out;
                if (cnt.merge(out, -1, Integer::sum) == 0) cnt.remove(out);   // leaves
            }
            if (r >= k - 1 && cnt.size() == k) best = Math.max(best, sum);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[1,5,4,2,9,9,9] k=3", 15L, maximumSubarraySum(new int[]{1, 5, 4, 2, 9, 9, 9}, 3));
        check("[4,4,4] k=3", 0L, maximumSubarraySum(new int[]{4, 4, 4}, 3));
        check("[7] k=1", 7L, maximumSubarraySum(new int[]{7}, 1));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            int k = 1 + r.nextInt(a.length);
            same(Arrays.toString(a) + " k=" + k, maximumSubarraySumBrute(a, k), maximumSubarraySum(a, k));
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
