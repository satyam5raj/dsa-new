/*
 * ============================================================================
 *  MEDIUM 01 : FIND FIRST AND LAST POSITION OF ELEMENT IN SORTED ARRAY   LC #34
 *  https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java M01_FirstLastPosition.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted nums with duplicates. Return [first, last] index of target, or [-1,-1].
 *    O(log n).
 *      [5,7,7,8,8,10], 8 -> [3,4]       6 -> [-1,-1]
 *
 *  HOW TO THINK ABOUT IT
 *    Two boundaries:
 *      first = lowerBound(target)     = first index with a[i] >= target
 *      last  = lowerBound(target + 1) - 1  (= first index with a[i] > target, minus 1)
 *
 *      a        5  7  7  8  8  10
 *      >= 8     F  F  F  T  T  T     -> first = 3
 *      >  8     F  F  F  F  F  T     -> 5 - 1 = 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear scan -> O(n).
 *    2. Find any match with binary search, then expand left/right -> O(n) worst
 *       (all elements equal) — a common wrong "optimisation".
 *    3. Two lower-bound searches -> O(log n) guaranteed.
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(n)        Space O(1)
 *  APPROACH 2 · BINARY SEARCH THEN EXPAND                 Time O(log n + run) = O(n) worst
 *  APPROACH 3 · TWO BOUNDARY SEARCHES (best)              Time O(log n)    Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Expanding walks the whole run of duplicates; two boundary searches never look
 *    at more than 2·log n elements regardless of duplicates.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Scan for the first and last match: O(n)."
 *    Expand: "Find one match and walk outward — but that's O(n) if all values are equal."
 *    Bounds: "First is the lower bound of target; last is the lower bound of target + 1,
 *             minus one. If first is n or a[first] != target, return [−1,−1]. Two O(log n)
 *             searches."
 *
 *  EDGE CASES   empty array; target absent; all elements equal to target.
 * ============================================================================
 */

import java.util.*;

public class M01_FirstLastPosition {

    static int[] searchRangeLinear(int[] a, int t) {
        int first = -1, last = -1;
        for (int i = 0; i < a.length; i++) if (a[i] == t) { if (first < 0) first = i; last = i; }
        return new int[]{first, last};
    }

    static int[] searchRangeExpand(int[] a, int t) {
        int i = Arrays.binarySearch(a, t);
        if (i < 0) return new int[]{-1, -1};
        int L = i, R = i;
        while (L > 0 && a[L - 1] == t) L--;
        while (R + 1 < a.length && a[R + 1] == t) R++;
        return new int[]{L, R};
    }

    static int lowerBound(int[] a, long x) {               // first index with a[i] >= x
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= x) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    static int[] searchRange(int[] a, int t) {
        int first = lowerBound(a, t);
        if (first == a.length || a[first] != t) return new int[]{-1, -1};
        return new int[]{first, lowerBound(a, (long) t + 1) - 1};   // long: t + 1 may overflow
    }

    public static void main(String[] args) {
        check("8", new int[]{3, 4}, searchRange(new int[]{5, 7, 7, 8, 8, 10}, 8));
        check("6", new int[]{-1, -1}, searchRange(new int[]{5, 7, 7, 8, 8, 10}, 6));
        check("empty", new int[]{-1, -1}, searchRange(new int[]{}, 0));
        check("all equal", new int[]{0, 3}, searchRange(new int[]{2, 2, 2, 2}, 2));
        check("MAX_VALUE", new int[]{1, 1}, searchRange(new int[]{1, Integer.MAX_VALUE}, Integer.MAX_VALUE));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, r.nextInt(12), 0, 5);
            Arrays.sort(a);
            int target = r.nextInt(7) - 1;
            int[] want = searchRangeLinear(a, target);
            same("expand", want, searchRangeExpand(a, target));
            same("bounds " + Arrays.toString(a) + " t=" + target, want, searchRange(a, target));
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
