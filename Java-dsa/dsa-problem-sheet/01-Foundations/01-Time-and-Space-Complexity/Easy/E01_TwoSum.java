/*
 * ============================================================================
 *  EASY 01 : TWO SUM                                          LeetCode #1
 *  https://leetcode.com/problems/two-sum/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java E01_TwoSum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Given nums and target, return the indices [i, j] of the two numbers that
 *    add up to target. Exactly one answer exists; you can't use one element twice.
 *      nums = [2, 7, 11, 15], target = 9  ->  [0, 1]      (2 + 7 = 9)
 *      nums = [3, 3],         target = 6  ->  [0, 1]
 *
 *  HOW TO THINK ABOUT IT
 *    For each number x, its partner must be exactly  target - x  (the
 *    "complement"). So the real question is: "have I seen target - x already?"
 *    A question of the form "have I seen ...?" is a HashMap lookup.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify: exactly one answer? negatives? return indices, not values.
 *    2. Say the brute force (all pairs) and its cost: O(n^2).
 *    3. Point at the bottleneck: the inner loop is just SEARCHING for target-x.
 *    4. Make the search O(1) with a HashMap value -> index.
 *    5. Dry-run [3,3], target 6, to show you check BEFORE inserting.
 *
 *  APPROACH 1 · BRUTE FORCE — every pair                 Time O(n^2)  Space O(1)
 *    for i, for j > i: if nums[i] + nums[j] == target return [i, j]
 *
 *     j→   0    1    2    3
 *   i=0    .   2+7 2+11 2+15        n(n-1)/2 pairs
 *   i=1    .    .  7+11 7+15
 *   i=2    .    .    .  11+15
 *
 *  APPROACH 2 · SORT + TWO POINTERS                    Time O(n log n) Space O(n)
 *    Sort (value, index) pairs; L at the start, R at the end.
 *    sum too small -> L++, too big -> R--. We need extra space to remember the
 *    original indices, and sorting costs n log n: better, not best.
 *
 *  APPROACH 3 · ONE-PASS HASHMAP (best)                    Time O(n)  Space O(n)
 *    Walk once. For each x: if map has (target - x) -> done. Else store x -> i.
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 10^4: brute ≈ 5 * 10^7 pair checks, map ≈ 10^4 lookups.
 *    We spend O(n) memory to delete a whole factor of n from the running time.
 *
 *  DRY RUN   nums = [2, 7, 11, 15], target = 9
 *    i  x   need   map before      action
 *    0  2   7      {}              7 not seen -> put 2:0
 *    1  7   2      {2:0}           2 seen at 0 -> return [0, 1]
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "I try every pair i < j. That's n(n-1)/2 checks: O(n^2) time, O(1)
 *             space. Correct, but too slow for 10^4+ elements."
 *    Sort:   "If I sort, two pointers find the pair in one sweep because moving
 *             L raises the sum and moving R lowers it. But sorting is
 *             O(n log n) and I have to carry the original indices along."
 *    HashMap:"The inner loop only searches for target - x. A HashMap makes that
 *             search O(1), so one pass is enough: O(n) time, O(n) space. I check
 *             the map before inserting so an element never pairs with itself."
 *
 *  EDGE CASES   duplicates [3,3]; negatives; zeros [0,4,3,0] t=0; answer at the end.
 * ============================================================================
 */

import java.util.*;

public class E01_TwoSum {

    // APPROACH 1: brute force — O(n^2) time, O(1) space
    static int[] twoSumBrute(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++)
            for (int j = i + 1; j < nums.length; j++)          // j > i: no reuse, no repeats
                if (nums[i] + nums[j] == target) return new int[]{i, j};
        return new int[0];
    }

    // APPROACH 2: sort indices by value + two pointers — O(n log n) time, O(n) space
    static int[] twoSumSorted(int[] nums, int target) {
        Integer[] idx = new Integer[nums.length];
        for (int i = 0; i < nums.length; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> nums[i]));   // remember original positions
        int L = 0, R = nums.length - 1;
        while (L < R) {
            int sum = nums[idx[L]] + nums[idx[R]];
            if (sum == target) {
                int a = idx[L], b = idx[R];
                return new int[]{Math.min(a, b), Math.max(a, b)};
            }
            if (sum < target) L++; else R--;                        // too small -> bigger left value
        }
        return new int[0];
    }

    // APPROACH 3: one-pass HashMap — O(n) time, O(n) space
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> indexOf = new HashMap<>();   // value -> index where we saw it
        for (int i = 0; i < nums.length; i++) {
            int need = target - nums[i];
            if (indexOf.containsKey(need)) return new int[]{indexOf.get(need), i};
            indexOf.put(nums[i], i);                       // store AFTER checking
        }
        return new int[0];
    }

    public static void main(String[] args) {
        check("[2,7,11,15] t=9", new int[]{0, 1}, twoSum(new int[]{2, 7, 11, 15}, 9));
        check("[3,2,4] t=6", new int[]{1, 2}, twoSum(new int[]{3, 2, 4}, 6));
        check("[3,3] t=6 (duplicates)", new int[]{0, 1}, twoSum(new int[]{3, 3}, 6));
        check("[0,4,3,0] t=0 (zeros)", new int[]{0, 3}, twoSum(new int[]{0, 4, 3, 0}, 0));
        check("[-3,4,3,90] t=0 (negatives)", new int[]{0, 2}, twoSum(new int[]{-3, 4, 3, 90}, 0));
        check("sorted version [3,2,4] t=6", new int[]{1, 2}, twoSumSorted(new int[]{3, 2, 4}, 6));
        // Random: several pairs may be valid, so check every answer is a VALID pair.
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 2 + r.nextInt(10), -10, 10);
            int i = r.nextInt(a.length - 1), j = i + 1 + r.nextInt(a.length - i - 1), target = a[i] + a[j];
            for (int[] res : new int[][]{twoSumBrute(a, target), twoSumSorted(a, target), twoSum(a, target)})
                same("valid pair " + Arrays.toString(a), true, res.length == 2 && res[0] < res[1] && a[res[0]] + a[res[1]] == target);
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
