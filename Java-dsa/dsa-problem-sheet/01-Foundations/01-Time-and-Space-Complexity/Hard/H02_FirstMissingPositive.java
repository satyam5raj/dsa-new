/*
 * ============================================================================
 *  HARD 02 : FIRST MISSING POSITIVE                           LeetCode #41
 *  https://leetcode.com/problems/first-missing-positive/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java H02_FirstMissingPositive.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the smallest positive integer NOT in nums, in O(n) time and O(1)
 *    extra space.
 *      [1,2,0] -> 3        [3,4,-1,1] -> 2        [7,8,9,11,12] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    With n numbers, the answer is always in 1..n+1 (pigeonhole: to "use up"
 *    1..n you need all n slots). So only values 1..n matter, and the array
 *    itself can be the hash table: value v lives at index v-1.
 *
 *      start            [ 3,  4, -1,  1]
 *      i=0: 3 -> idx 2  [-1,  4,  3,  1]
 *      i=0: -1 stays    (out of range)
 *      i=1: 4 -> idx 3  [-1,  1,  3,  4]
 *      i=1: 1 -> idx 0  [ 1, -1,  3,  4]
 *      scan:  idx0 = 1 ✓   idx1 = -1 ✗  -> answer 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try k = 1, 2, 3 ... scanning the array for each -> O(n^2).
 *    2. HashSet of all values, then count up from 1 -> O(n) time, O(n) space.
 *    3. Space limit -> "can I use the input as the set?" Pigeonhole says the
 *       answer is <= n+1, so values outside 1..n can be ignored.
 *    4. Cyclic sort: swap each in-range value to its home index, then scan.
 *    5. Explain why the while-inside-for is still O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — test k = 1, 2, ...          Time O(n^2)  Space O(1)
 *  APPROACH 2 · HASHSET                                   Time O(n)    Space O(n)
 *  APPROACH 3 · CYCLIC SORT IN PLACE (best)               Time O(n)    Space O(1)
 *  (Alternative O(1)-space trick: mark presence by negating nums[v-1] after
 *   replacing non-positives with n+1 — see pattern 23, In-place Array Marking.)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Same O(n) time as the set, but no extra memory: the input array doubles
 *    as the lookup table. Every swap puts one value in its final home, so
 *    there are at most n swaps in total -> O(n) amortized.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check 1, 2, 3 ... with a linear scan each: O(n^2) time, O(1) space."
 *    Set:   "Put everything in a HashSet and count up from 1 until a miss:
 *            O(n) time, O(n) space."
 *    Cyclic:"The answer is in [1, n+1], so I place each value v in 1..n at
 *            index v-1 by swapping, skipping out-of-range values and
 *            duplicates. Then the first index i with nums[i] != i+1 gives i+1.
 *            Each swap fixes one element for good, so it's O(n) time and O(1)
 *            space. It mutates the input, which I'd confirm is allowed."
 *
 *  EDGE CASES   duplicates [1,1]; already perfect [1,2,3] -> 4; all negative -> 1.
 * ============================================================================
 */

import java.util.*;

public class H02_FirstMissingPositive {

    // APPROACH 1: brute — test k = 1, 2, ... with a linear scan
    static int firstMissingBrute(int[] nums) {
        for (int k = 1; ; k++) {
            boolean found = false;
            for (int x : nums) if (x == k) { found = true; break; }
            if (!found) return k;
        }
    }

    // APPROACH 2: HashSet — O(n) time, O(n) space
    static int firstMissingSet(int[] nums) {
        Set<Integer> s = new HashSet<>();
        for (int x : nums) s.add(x);
        int k = 1;
        while (s.contains(k)) k++;
        return k;
    }

    // APPROACH 3: cyclic sort — O(n) time, O(1) space
    static int firstMissingPositive(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) {
            // keep sending nums[i] home while it's in range and its home doesn't already hold it
            while (nums[i] >= 1 && nums[i] <= n && nums[nums[i] - 1] != nums[i]) {
                int home = nums[i] - 1;
                int tmp = nums[home]; nums[home] = nums[i]; nums[i] = tmp;
            }
        }
        for (int i = 0; i < n; i++) if (nums[i] != i + 1) return i + 1;
        return n + 1;
    }

    public static void main(String[] args) {
        check("[1,2,0]", 3, firstMissingPositive(new int[]{1, 2, 0}));
        check("[3,4,-1,1]", 2, firstMissingPositive(new int[]{3, 4, -1, 1}));
        check("[7,8,9,11,12]", 1, firstMissingPositive(new int[]{7, 8, 9, 11, 12}));
        check("[1,1] duplicates", 2, firstMissingPositive(new int[]{1, 1}));
        check("[2,1,3] perfect", 4, firstMissingPositive(new int[]{2, 1, 3}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), -3, 10);
            int want = firstMissingBrute(a);
            same("set " + Arrays.toString(a), want, firstMissingSet(a));
            same("cyclic " + Arrays.toString(a), want, firstMissingPositive(a.clone()));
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
