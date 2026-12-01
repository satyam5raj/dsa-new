/*
 * ============================================================================
 *  EASY 02 : FIND PIVOT INDEX                                 LeetCode #724
 *  https://leetcode.com/problems/find-pivot-index/
 *  Stage 1 · Pattern 07 · Prefix Sum
 *  Run:  java E02_FindPivotIndex.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the leftmost index where (sum of elements strictly left) ==
 *    (sum strictly right), or -1.
 *      [1,7,3,6,5,6] -> 3     (1+7+3 = 11 = 5+6)
 *
 *  HOW TO THINK ABOUT IT
 *    right = total - left - nums[i]. So we only need the running LEFT sum:
 *
 *      i     0   1   2   3   4   5          total = 28
 *      nums  1   7   3   6   5   6
 *      left  0   1   8  11  17  22
 *      right 27 20  17  11   6   0         i=3: left 11 == right 11 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i, sum left and right separately -> O(n^2).
 *    2. Prefix array -> each side in O(1).
 *    3. Running left sum + total -> O(1) extra space.
 *
 *  APPROACH 1 · BRUTE FORCE — sum both sides per index    Time O(n^2)  Space O(1)
 *  APPROACH 2 · PREFIX SUM ARRAY                          Time O(n)    Space O(n)
 *  APPROACH 3 · TOTAL + RUNNING LEFT SUM (best)           Time O(n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The right sum is determined by the total and the left sum; no need to compute
 *    it separately or store all prefixes.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "For each index, add up both sides: O(n^2)."
 *    Prefix: "With a prefix array both sides are O(1) lookups: O(n) time and space."
 *    Running:"I compute the total once. Walking left to right, the right sum is
 *             total − left − nums[i]; when it equals left I return i. O(n), O(1)."
 *
 *  EDGE CASES   pivot at 0 (left sum is 0); pivot at the end; no pivot; negatives.
 * ============================================================================
 */

import java.util.*;

public class E02_FindPivotIndex {

    static int pivotBrute(int[] a) {
        for (int i = 0; i < a.length; i++) {
            int L = 0, R = 0;
            for (int j = 0; j < i; j++) L += a[j];
            for (int j = i + 1; j < a.length; j++) R += a[j];
            if (L == R) return i;
        }
        return -1;
    }

    static int pivotPrefix(int[] a) {
        int n = a.length;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        for (int i = 0; i < n; i++) if (pre[i] == pre[n] - pre[i + 1]) return i;
        return -1;
    }

    static int pivotIndex(int[] a) {
        int total = 0, left = 0;
        for (int x : a) total += x;
        for (int i = 0; i < a.length; i++) {
            if (left == total - left - a[i]) return i;
            left += a[i];
        }
        return -1;
    }

    public static void main(String[] args) {
        check("[1,7,3,6,5,6]", 3, pivotIndex(new int[]{1, 7, 3, 6, 5, 6}));
        check("[1,2,3]", -1, pivotIndex(new int[]{1, 2, 3}));
        check("[2,1,-1] pivot at 0", 0, pivotIndex(new int[]{2, 1, -1}));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(8), -3, 3);
            int want = pivotBrute(a);
            same("prefix " + Arrays.toString(a), want, pivotPrefix(a));
            same("running " + Arrays.toString(a), want, pivotIndex(a));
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
