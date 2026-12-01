/*
 * ============================================================================
 *  EASY 01 : TWO SUM  (revisited as a HashMap problem)        LeetCode #1
 *  https://leetcode.com/problems/two-sum/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java E01_TwoSum.java
 *  First seen in: 01-Time-and-Space-Complexity/Easy/E01_TwoSum.java (sort + two
 *  pointers version is there). Here the focus is the HashMap itself.
 * ============================================================================
 *
 *  PROBLEM
 *    Return indices i < j with nums[i] + nums[j] == target (exactly one answer).
 *
 *  HOW TO THINK ABOUT IT
 *    "What goes with this?" -> the complement target - x. Store value -> index.
 *
 *      i=0 x=2 need 7  map {}       -> put 2:0
 *      i=1 x=7 need 2  map {2:0}    -> found -> [0, 1]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute pairs O(n^2).  2. Two-pass map: fill the map, then look up each
 *    complement (careful: not the same index).  3. One pass: look up BEFORE
 *    inserting, so self-pairs are impossible and you can exit early.
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)  Space O(1)
 *  APPROACH 2 · TWO-PASS HASHMAP                          Time O(n)    Space O(n)
 *  APPROACH 3 · ONE-PASS HASHMAP (best)                   Time O(n)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The map makes "is the complement here?" O(1). One pass also exits early
 *    and avoids the same-index check.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:   "Check every pair: O(n^2)."
 *    Two-pass:"Map every value to its index, then for each i look up target-nums[i],
 *              making sure it's a different index."
 *    One-pass:"Look up the complement first, insert after. That handles duplicates
 *              like [3,3] naturally: O(n) time, O(n) space."
 *
 *  EDGE CASES   duplicates; negatives; zero.
 * ============================================================================
 */

import java.util.*;

public class E01_TwoSum {

    static int[] twoSumBrute(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++)
            for (int j = i + 1; j < nums.length; j++)
                if (nums[i] + nums[j] == target) return new int[]{i, j};
        return new int[0];
    }

    static int[] twoSumTwoPass(int[] nums, int target) {
        Map<Integer, Integer> last = new HashMap<>();
        for (int i = 0; i < nums.length; i++) last.put(nums[i], i);        // last index of each value
        for (int i = 0; i < nums.length; i++) {
            Integer j = last.get(target - nums[i]);
            if (j != null && j != i) return new int[]{Math.min(i, j), Math.max(i, j)};
        }
        return new int[0];
    }

    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) return new int[]{j, i};
            seen.put(nums[i], i);
        }
        return new int[0];
    }

    public static void main(String[] args) {
        check("[2,7,11,15] t=9", new int[]{0, 1}, twoSum(new int[]{2, 7, 11, 15}, 9));
        check("[3,3] t=6", new int[]{0, 1}, twoSum(new int[]{3, 3}, 6));
        check("two-pass [3,2,4] t=6", new int[]{1, 2}, twoSumTwoPass(new int[]{3, 2, 4}, 6));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 2 + r.nextInt(10), -10, 10);
            int i = r.nextInt(a.length - 1), j = i + 1 + r.nextInt(a.length - i - 1), target = a[i] + a[j];
            for (int[] res : new int[][]{twoSumBrute(a, target), twoSumTwoPass(a, target), twoSum(a, target)})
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
