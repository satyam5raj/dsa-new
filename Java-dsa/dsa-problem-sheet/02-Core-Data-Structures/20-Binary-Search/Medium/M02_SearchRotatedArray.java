/*
 * ============================================================================
 *  MEDIUM 02 : SEARCH IN ROTATED SORTED ARRAY                 LeetCode #33
 *  https://leetcode.com/problems/search-in-rotated-sorted-array/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java M02_SearchRotatedArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    A sorted array of DISTINCT values was rotated at an unknown pivot. Find target's
 *    index or -1 in O(log n).
 *      [4,5,6,7,0,1,2], 0 -> 4       3 -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Cut at any mid: at least ONE half is normally sorted. Check if target lies in
 *    the sorted half's range; if yes, search there, else search the other half.
 *
 *      [4 5 6 7 0 1 2], t = 0
 *       L     M     R       a[L]=4 <= a[M]=7 -> left half sorted [4..7]; 0 not in it -> L = M+1
 *               L M R       a[L]=0 <= a[M]=1 -> left half sorted [0..1]; 0 in it -> R = M
 *               ...found at 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear scan -> O(n).
 *    2. Two passes: binary search the rotation point (minimum, LC 153), then a normal
 *       binary search in the right segment -> O(log n).
 *    3. One pass with the "which half is sorted" rule -> O(log n).
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(n)      Space O(1)
 *  APPROACH 2 · FIND PIVOT, THEN BINARY SEARCH            Time O(log n)  Space O(1)
 *  APPROACH 3 · ONE-PASS SORTED-HALF RULE (best)          Time O(log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Even though the whole array isn't sorted, one half always is, which is enough to
 *    decide where the target can't be.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Scan: O(n)."
 *    Pivot:  "Find the index of the minimum with binary search, then the array is two sorted
 *             runs; pick the run whose range contains the target and binary search it."
 *    One:    "At each step compare a[lo] with a[mid]. If a[lo] <= a[mid], the left half is
 *             sorted: if lo-value <= target < mid-value go left, else right. Otherwise the
 *             right half is sorted and I do the mirror check. O(log n)."
 *
 *  EDGE CASES   no rotation; single element; target at the pivot.
 * ============================================================================
 */

import java.util.*;

public class M02_SearchRotatedArray {

    static int searchLinear(int[] a, int t) { for (int i = 0; i < a.length; i++) if (a[i] == t) return i; return -1; }

    static int searchPivot(int[] a, int t) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {                                   // index of the minimum
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) lo = mid + 1; else hi = mid;
        }
        int pivot = lo, n = a.length;
        int L = (t >= a[pivot] && t <= a[n - 1]) ? pivot : 0;
        int R = (L == pivot) ? n - 1 : pivot - 1;
        while (L <= R) {
            int mid = L + (R - L) / 2;
            if (a[mid] == t) return mid;
            if (a[mid] < t) L = mid + 1; else R = mid - 1;
        }
        return -1;
    }

    static int search(int[] a, int t) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == t) return mid;
            if (a[lo] <= a[mid]) {                          // left half [lo..mid] is sorted
                if (a[lo] <= t && t < a[mid]) hi = mid - 1;
                else lo = mid + 1;
            } else {                                        // right half [mid..hi] is sorted
                if (a[mid] < t && t <= a[hi]) lo = mid + 1;
                else hi = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        check("find 0", 4, search(new int[]{4, 5, 6, 7, 0, 1, 2}, 0));
        check("missing 3", -1, search(new int[]{4, 5, 6, 7, 0, 1, 2}, 3));
        check("single, missing", -1, search(new int[]{1}, 0));
        Random r = new Random(6);
        for (int t = 0; t < 600; t++) {
            int[] s = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(10), 0, 20)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int k = r.nextInt(s.length), n = s.length;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = s[(i + k) % n];   // rotate
            int target = r.nextInt(22) - 1;
            int want = searchLinear(a, target);
            same("pivot", want, searchPivot(a, target));
            same("one pass " + Arrays.toString(a) + " t=" + target, want, search(a, target));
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
