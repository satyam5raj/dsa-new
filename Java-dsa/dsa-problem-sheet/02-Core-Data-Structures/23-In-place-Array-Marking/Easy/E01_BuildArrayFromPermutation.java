/*
 * ============================================================================
 *  EASY 01 : BUILD ARRAY FROM PERMUTATION                     LeetCode #1920
 *  https://leetcode.com/problems/build-array-from-permutation/
 *  Stage 2 · Pattern 23 · In-place Array Marking
 *  Run:  java E01_BuildArrayFromPermutation.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums is a permutation of 0..n-1. Return ans with ans[i] = nums[nums[i]].
 *    Follow-up: O(1) extra space (overwrite nums).
 *      [0,2,1,5,3,4] -> [0,1,2,4,5,3]
 *
 *  HOW TO THINK ABOUT IT
 *    Overwriting nums[i] directly destroys a value someone else still needs.
 *    Store BOTH values in one int: every value is < n, so
 *        nums[i] = old + n * new        old = nums[i] % n,  new = nums[i] / n
 *
 *      n = 6, i = 1: old = 2, new = nums[2] % 6 = 1  ->  nums[1] = 2 + 6·1 = 8
 *      later reads of nums[1] use 8 % 6 = 2 (the original), so nothing breaks.
 *      final pass: nums[i] /= n  ->  only the new values remain.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: new array ans[i] = nums[nums[i]] -> O(n) space.
 *    2. Encode new values in the upper part of each int -> O(1) extra space.
 *    3. Mention overflow: n·n must fit in int (n <= 1000 here; use long otherwise).
 *
 *  APPROACH 1 · BRUTE FORCE — new array                   Time O(n)  Space O(n)
 *  APPROACH 2 · ENCODE TWO VALUES PER CELL (best)         Time O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The cell has room for two numbers below n: a "base n" two-digit number.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    New array: "Allocate ans and fill ans[i] = nums[nums[i]]: O(n) extra."
 *    Encoding:  "In one pass I add n × (nums[nums[i]] % n) to each cell; % n still gives the
 *                original, so later reads are unaffected. A second pass divides by n. O(1)
 *                extra space, as long as n² fits in an int."
 *
 *  EDGE CASES   n = 1; identity permutation.
 * ============================================================================
 */

import java.util.*;

public class E01_BuildArrayFromPermutation {

    static int[] buildArrayNew(int[] nums) {
        int[] ans = new int[nums.length];
        for (int i = 0; i < nums.length; i++) ans[i] = nums[nums[i]];
        return ans;
    }

    static int[] buildArray(int[] nums) {
        int n = nums.length;
        for (int i = 0; i < n; i++) nums[i] += n * (nums[nums[i]] % n);   // keep old in % n, new in / n
        for (int i = 0; i < n; i++) nums[i] /= n;
        return nums;
    }

    public static void main(String[] args) {
        check("[0,2,1,5,3,4]", new int[]{0, 1, 2, 4, 5, 3}, buildArray(new int[]{0, 2, 1, 5, 3, 4}));
        check("[5,0,1,2,3,4]", new int[]{4, 5, 0, 1, 2, 3}, buildArray(new int[]{5, 0, 1, 2, 3, 4}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(12);
            List<Integer> p = new ArrayList<>();
            for (int i = 0; i < n; i++) p.add(i);
            Collections.shuffle(p, r);
            int[] a = p.stream().mapToInt(Integer::intValue).toArray();
            same(Arrays.toString(a), buildArrayNew(a), buildArray(a.clone()));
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
