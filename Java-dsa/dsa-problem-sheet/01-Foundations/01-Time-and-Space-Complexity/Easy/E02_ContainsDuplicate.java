/*
 * ============================================================================
 *  EASY 02 : CONTAINS DUPLICATE                               LeetCode #217
 *  https://leetcode.com/problems/contains-duplicate/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java E02_ContainsDuplicate.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return true if any value appears at least twice.
 *      [1,2,3,1] -> true        [1,2,3,4] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    This is the cleanest demo of the time/space trade-off. Three solutions,
 *    three complexities, and each one is "right" under different limits:
 *
 *      all pairs   [1,2,3,1]  compare 1-2, 1-3, 1-1 ✓     O(n^2)     O(1) space
 *      sort        [1,1,2,3]  equal neighbours? ✓        O(n log n) O(1)* space
 *      hash set    {1,2,3} + 1 -> already there ✓        O(n)       O(n) space
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute force: compare every pair.
 *    2. "Equal values are hard to find because they're far apart" -> sort, and
 *       they become neighbours.
 *    3. "Seen before?" in O(1) -> HashSet, with an early exit.
 *    4. Ask about memory: if it's tight, the sort answer wins.
 *
 *  APPROACH 1 · BRUTE FORCE — every pair                 Time O(n^2)  Space O(1)
 *  APPROACH 2 · SORT, COMPARE NEIGHBOURS             Time O(n log n)  Space O(1)*
 *     *in-place sort mutates the input; Java's dual-pivot quicksort uses O(log n) stack
 *  APPROACH 3 · HASHSET (best time)                       Time O(n)   Space O(n)
 *    set.add(x) returns false when x is already present -> duplicate found.
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n^2 -> n log n (sorting groups equal values) -> n (hashing gives O(1)
 *    membership). Each step removes repeated scanning.
 *
 *  DRY RUN (HashSet)   [1, 2, 3, 1]
 *    x=1 add -> {1}   x=2 add -> {1,2}   x=3 add -> {1,2,3}   x=1 add fails -> true
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Compare every pair: O(n^2) time, O(1) space."
 *    Sort:  "Sorting puts duplicates next to each other, so one scan of
 *            neighbours finds them: O(n log n) time, O(1) extra space if I may
 *            mutate the input."
 *    Set:   "A HashSet gives O(1) 'have I seen this'. One pass, exit on the
 *            first repeat: O(n) time, O(n) space. I'd choose this unless
 *            memory is the constraint."
 *
 *  EDGE CASES   single element; all equal; negatives.
 * ============================================================================
 */

import java.util.*;

public class E02_ContainsDuplicate {

    // APPROACH 1: all pairs — O(n^2)
    static boolean containsDuplicateBrute(int[] nums) {
        for (int i = 0; i < nums.length; i++)
            for (int j = i + 1; j < nums.length; j++)
                if (nums[i] == nums[j]) return true;
        return false;
    }

    // APPROACH 2: sort then compare neighbours — O(n log n)
    static boolean containsDuplicateSort(int[] nums) {
        int[] a = nums.clone();                 // clone so the caller's array is untouched
        Arrays.sort(a);
        for (int i = 1; i < a.length; i++) if (a[i] == a[i - 1]) return true;
        return false;
    }

    // APPROACH 3: HashSet — O(n) time, O(n) space
    static boolean containsDuplicate(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        for (int x : nums) if (!seen.add(x)) return true;   // add() == false -> already present
        return false;
    }

    public static void main(String[] args) {
        check("[1,2,3,1]", true, containsDuplicate(new int[]{1, 2, 3, 1}));
        check("[1,2,3,4]", false, containsDuplicate(new int[]{1, 2, 3, 4}));
        check("[1,1,1,3,3,4,3,2,4,2]", true, containsDuplicate(new int[]{1, 1, 1, 3, 3, 4, 3, 2, 4, 2}));
        check("[7] single", false, containsDuplicate(new int[]{7}));
        check("sort version [10,9,100,10]", true, containsDuplicateSort(new int[]{10, 9, 100, 10}));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 15);
            boolean want = containsDuplicateBrute(a);
            same("set " + Arrays.toString(a), want, containsDuplicate(a));
            same("sort " + Arrays.toString(a), want, containsDuplicateSort(a));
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
