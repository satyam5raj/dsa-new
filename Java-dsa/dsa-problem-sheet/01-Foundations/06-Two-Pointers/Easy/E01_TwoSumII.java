/*
 * ============================================================================
 *  EASY 01 : TWO SUM II - INPUT ARRAY IS SORTED               LeetCode #167
 *  https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/
 *  Stage 1 · Pattern 06 · Two Pointers
 *  Run:  java E01_TwoSumII.java
 * ============================================================================
 *
 *  PROBLEM
 *    numbers is sorted ascending. Return 1-based indices [i, j] (i < j) with
 *    numbers[i] + numbers[j] == target. Exactly one answer. O(1) extra space.
 *      [2,7,11,15], 9 -> [1,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Start at both ends. The sum tells you which pointer is useless:
 *
 *      [ 2   7   11   15 ]  target 9
 *        L            R      2+15=17 > 9 -> 15 is too big for ANY partner (2 is the smallest) -> R--
 *        L        R          2+11=13 > 9 -> R--
 *        L    R              2+7 = 9    -> found
 *
 *    Every step throws one number away permanently, so at most n steps.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute pairs O(n^2). 2. HashMap works but uses O(n) space — and ignores
 *    "sorted". 3. For each i, binary search target - nums[i]: O(n log n), O(1).
 *    4. Two pointers: O(n), O(1). Explain why discarding is safe.
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)      Space O(1)
 *  APPROACH 2 · BINARY SEARCH THE COMPLEMENT              Time O(n log n)  Space O(1)
 *  APPROACH 3 · TWO POINTERS FROM BOTH ENDS (best)        Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sortedness gives a direction: too big means "drop the right end", too
 *    small means "drop the left end". No search needed at all.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try all pairs: O(n^2)."
 *    Binary: "For each i the partner is target − nums[i], which I can binary search in
 *             the sorted suffix: O(n log n), O(1) space."
 *    Two:    "L at the start, R at the end. If the sum is too big, nums[R] is too big
 *             even with the smallest remaining value, so R--. If too small, L++. Each
 *             step eliminates one index: O(n) time, O(1) space."
 *
 *  EDGE CASES   negatives; duplicates [1,1,...]; answer uses the two ends.
 * ============================================================================
 */

import java.util.*;

public class E01_TwoSumII {

    static int[] twoSumBrute(int[] a, int target) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                if (a[i] + a[j] == target) return new int[]{i + 1, j + 1};
        return new int[0];
    }

    static int[] twoSumBinary(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            int lo = i + 1, hi = a.length - 1, need = target - a[i];
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                if (a[mid] == need) return new int[]{i + 1, mid + 1};
                if (a[mid] < need) lo = mid + 1; else hi = mid - 1;
            }
        }
        return new int[0];
    }

    static int[] twoSum(int[] a, int target) {
        int L = 0, R = a.length - 1;
        while (L < R) {
            int sum = a[L] + a[R];
            if (sum == target) return new int[]{L + 1, R + 1};
            if (sum < target) L++;      // need bigger
            else R--;                    // need smaller
        }
        return new int[0];
    }

    public static void main(String[] args) {
        check("[2,7,11,15] t=9", new int[]{1, 2}, twoSum(new int[]{2, 7, 11, 15}, 9));
        check("[2,3,4] t=6", new int[]{1, 3}, twoSum(new int[]{2, 3, 4}, 6));
        check("[-1,0] t=-1", new int[]{1, 2}, twoSum(new int[]{-1, 0}, -1));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 2 + r.nextInt(10), -10, 10);
            Arrays.sort(a);
            int i = r.nextInt(a.length - 1), j = i + 1 + r.nextInt(a.length - i - 1), target = a[i] + a[j];
            for (int[] res : new int[][]{twoSumBrute(a, target), twoSumBinary(a, target), twoSum(a, target)})
                same("valid " + Arrays.toString(a) + " t=" + target, true,
                        res.length == 2 && res[0] < res[1] && a[res[0] - 1] + a[res[1] - 1] == target);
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
