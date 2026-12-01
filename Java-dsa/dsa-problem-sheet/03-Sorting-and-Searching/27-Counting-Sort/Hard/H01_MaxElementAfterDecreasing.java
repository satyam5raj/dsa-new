/*
 * ============================================================================
 *  HARD 01 : MAXIMUM ELEMENT AFTER DECREASING AND REARRANGING   LeetCode #1846
 *  https://leetcode.com/problems/maximum-element-after-decreasing-and-rearranging/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java H01_MaxElementAfterDecreasing.java
 * ============================================================================
 *
 *  PROBLEM
 *    You may rearrange arr and DECREASE any element. Required: arr[0] == 1 and
 *    |arr[i] - arr[i-1]| <= 1. Return the largest possible maximum.
 *      [2,2,1,2,1] -> 2      [100,1,1000] -> 3      [1,2,3,4,5] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Sort ascending and build a staircase: the first value becomes 1, each next value
 *    becomes min(itself, previous + 1). The last value is the answer.
 *
 *      sorted [1, 100, 1000] -> 1, min(100, 2) = 2, min(1000, 3) = 3   -> 3
 *
 *    The answer can never exceed n, so values > n can be capped at n -> counting sort
 *    over 1..n replaces the comparison sort.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort + greedy staircase -> O(n log n).
 *    2. Cap at n, count, walk values 1..n keeping the staircase height -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — sort + greedy               Time O(n log n)  Space O(1)*
 *  APPROACH 2 · CAPPED COUNTING + GREEDY (best)           Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Only the relative order of values up to n matters; counting provides that order
 *    in linear time.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort ascending; set the first to 1 and every next to min(value, prev + 1). Since
 *            we can only decrease, that greedy gives the tallest possible staircase."
 *    Count: "The result is at most n, so values above n act like n. Count values 1..n, then
 *            walk v upward: each of the cnt[v] elements can raise the height by one, but not
 *            above v. O(n)."
 *
 *  EDGE CASES   one element -> 1; all huge values -> n.
 * ============================================================================
 */

import java.util.*;

public class H01_MaxElementAfterDecreasing {

    static int maxElementSort(int[] arr) {
        int[] a = arr.clone();
        Arrays.sort(a);
        int h = 0;
        for (int x : a) h = Math.min(x, h + 1);
        return h;
    }

    static int maximumElementAfterDecrementingAndRearranging(int[] arr) {
        int n = arr.length;
        int[] cnt = new int[n + 1];
        for (int x : arr) cnt[Math.min(x, n)]++;      // cap at n
        int h = 0;
        for (int v = 1; v <= n; v++) h = Math.min(v, h + cnt[v]);   // each element can add one step, up to v
        return h;
    }

    public static void main(String[] args) {
        check("[2,2,1,2,1]", 2, maximumElementAfterDecrementingAndRearranging(new int[]{2, 2, 1, 2, 1}));
        check("[100,1,1000]", 3, maximumElementAfterDecrementingAndRearranging(new int[]{100, 1, 1000}));
        check("[1,2,3,4,5]", 5, maximumElementAfterDecrementingAndRearranging(new int[]{1, 2, 3, 4, 5}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 20);
            same(Arrays.toString(a), maxElementSort(a), maximumElementAfterDecrementingAndRearranging(a));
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
