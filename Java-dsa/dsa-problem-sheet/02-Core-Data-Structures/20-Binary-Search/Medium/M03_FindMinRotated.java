/*
 * ============================================================================
 *  MEDIUM 03 : FIND MINIMUM IN ROTATED SORTED ARRAY           LeetCode #153
 *  https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java M03_FindMinRotated.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rotated sorted array of DISTINCT values. Return the minimum in O(log n).
 *      [3,4,5,1,2] -> 1      [4,5,6,7,0,1,2] -> 0      [11,13,15,17] -> 11
 *
 *  HOW TO THINK ABOUT IT
 *    Compare the middle with the RIGHT end:
 *      a[mid] > a[hi]  -> the drop (minimum) is strictly right of mid -> lo = mid + 1
 *      a[mid] < a[hi]  -> mid..hi is sorted, the minimum is mid or left -> hi = mid
 *
 *      [4 5 6 7 0 1 2]
 *       lo    m     hi    7 > 2 -> lo = 4
 *               lo m hi   1 < 2 -> hi = 5
 *               lo hi     m=4: 0 < 1 -> hi = 4 -> answer a[4] = 0
 *
 *    (Comparing with the LEFT end is ambiguous: a sorted, unrotated array also has
 *     a[mid] > a[lo].)
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear min -> O(n).
 *    2. Binary search comparing with the right end -> O(log n).
 *
 *  APPROACH 1 · BRUTE FORCE — linear minimum              Time O(n)      Space O(1)
 *  APPROACH 2 · BINARY SEARCH VS RIGHT END (best)         Time O(log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    "a[i] <= last element" is false…false true…true across the array, and the
 *    minimum is the first true: a boundary search.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Scan for the smallest value: O(n)."
 *    Binary: "If the middle is bigger than the right end, the rotation point is to its right;
 *             otherwise the right part is sorted and the minimum is at mid or before. When
 *             lo meets hi, that's the minimum. O(log n)."
 *
 *  EDGE CASES   not rotated; rotated by one; two elements.
 * ============================================================================
 */

import java.util.*;

public class M03_FindMinRotated {

    static int findMinLinear(int[] a) { int m = a[0]; for (int x : a) m = Math.min(m, x); return m; }

    static int findMin(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) lo = mid + 1;     // drop is to the right
            else hi = mid;                         // mid..hi sorted: min at mid or left
        }
        return a[lo];
    }

    public static void main(String[] args) {
        check("[3,4,5,1,2]", 1, findMin(new int[]{3, 4, 5, 1, 2}));
        check("[4,5,6,7,0,1,2]", 0, findMin(new int[]{4, 5, 6, 7, 0, 1, 2}));
        check("[11,13,15,17]", 11, findMin(new int[]{11, 13, 15, 17}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] s = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(10), -20, 20)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int k = r.nextInt(s.length), n = s.length;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = s[(i + k) % n];
            same(Arrays.toString(a), findMinLinear(a), findMin(a));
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
