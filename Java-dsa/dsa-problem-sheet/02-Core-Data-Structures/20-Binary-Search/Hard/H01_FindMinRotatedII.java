/*
 * ============================================================================
 *  HARD 01 : FIND MINIMUM IN ROTATED SORTED ARRAY II          LeetCode #154
 *  https://leetcode.com/problems/find-minimum-in-rotated-sorted-array-ii/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java H01_FindMinRotatedII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Like LC 153, but the array MAY CONTAIN DUPLICATES.
 *      [1,3,5] -> 1      [2,2,2,0,1] -> 0      [3,3,1,3] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Same comparison with the right end, plus a third case:
 *      a[mid] > a[hi] -> min is right of mid     (lo = mid + 1)
 *      a[mid] < a[hi] -> min is at mid or left   (hi = mid)
 *      a[mid] == a[hi] -> can't tell!  e.g. [3,3,1,3] vs [3,1,3,3]
 *                         but a[hi] has a duplicate at mid, so dropping hi is safe: hi--
 *
 *      [3 3 1 3]   mid=1 (3) == a[hi]=3 -> hi = 2
 *                  mid=1 (3) > a[hi]=1  -> lo = 2   -> min a[2] = 1
 *
 *    Worst case (all equal except one) degrades to O(n): no algorithm can do better,
 *    because one different element can hide anywhere among equal values.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear min -> O(n).
 *    2. LC 153's binary search + "hi--" on equality -> O(log n) average, O(n) worst.
 *    3. Explain the lower bound argument for the worst case.
 *
 *  APPROACH 1 · BRUTE FORCE — linear minimum              Time O(n)                Space O(1)
 *  APPROACH 2 · BINARY SEARCH WITH hi-- ON TIES (best)    Time O(log n) avg, O(n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    It's logarithmic whenever the values give information, and never worse than linear.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Scan: O(n)."
 *    Binary: "Same as without duplicates, comparing mid with the right end. When they're
 *             equal I can't pick a side, but the right end has a copy at mid, so I shrink hi
 *             by one without losing the minimum. Usually O(log n); O(n) for inputs like
 *             [1,1,1,0,1,1], which no algorithm can avoid."
 *
 *  EDGE CASES   all equal; minimum hidden among duplicates; not rotated.
 * ============================================================================
 */

import java.util.*;

public class H01_FindMinRotatedII {

    static int findMinLinear(int[] a) { int m = a[0]; for (int x : a) m = Math.min(m, x); return m; }

    static int findMin(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) lo = mid + 1;
            else if (a[mid] < a[hi]) hi = mid;
            else hi--;                                // a[hi] has a twin at mid: safe to drop
        }
        return a[lo];
    }

    public static void main(String[] args) {
        check("[1,3,5]", 1, findMin(new int[]{1, 3, 5}));
        check("[2,2,2,0,1]", 0, findMin(new int[]{2, 2, 2, 0, 1}));
        check("[3,3,1,3]", 1, findMin(new int[]{3, 3, 1, 3}));
        check("[1,1,1,0,1,1]", 0, findMin(new int[]{1, 1, 1, 0, 1, 1}));
        Random r = new Random(10);
        for (int t = 0; t < 600; t++) {
            int[] s = randArray(r, 1 + r.nextInt(10), 0, 4);
            Arrays.sort(s);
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
