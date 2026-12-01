/*
 * ============================================================================
 *  MEDIUM 01 : SORT AN ARRAY  (merge sort in depth)           LeetCode #912
 *  https://leetcode.com/problems/sort-an-array/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java M01_SortAnArray.java
 *  Heap sort and counting sort versions: 01-Foundations/12-Sorting-Fundamentals/Medium/M01_SortAnArray.java
 * ============================================================================
 *
 *  HOW MERGE SORT WORKS
 *    Top-down: split [lo..hi] at mid, sort both halves recursively, merge.
 *    Bottom-up: no recursion — merge runs of width 1, 2, 4, 8 ... until width >= n.
 *
 *      width 1:  [5][2][3][1]  ->  [2 5][1 3]
 *      width 2:  [2 5][1 3]    ->  [1 2 3 5]
 *
 *    Each level touches all n elements once while merging; there are log2(n) levels
 *    -> O(n log n) in EVERY case (unlike quicksort's O(n^2) worst case).
 *    Space: one shared buffer of size n (allocate it once, not per call!).
 *
 *  APPROACH 1 · BRUTE FORCE — insertion sort              Time O(n^2)      Space O(1)
 *  APPROACH 2 · TOP-DOWN MERGE SORT                       Time O(n log n)  Space O(n) + O(log n) stack
 *  APPROACH 3 · BOTTOM-UP MERGE SORT (no recursion)       Time O(n log n)  Space O(n)
 *  (Optimisation used by TimSort: skip the merge when a[mid] <= a[mid+1], already in order.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Insertion: "Grow a sorted prefix by shifting: O(n^2)."
 *    Top-down:  "Sort each half recursively and merge with two pointers into a shared buffer;
 *                log n levels × O(n) merging = O(n log n), stable, worst case guaranteed."
 *    Bottom-up: "Same merges done iteratively with widths 1, 2, 4, …, so no recursion stack.
 *                If the last element of the left run is <= the first of the right run, the
 *                merge can be skipped, which makes nearly-sorted input fast."
 * ============================================================================
 */

import java.util.*;

public class M01_SortAnArray {

    static int[] insertionSort(int[] nums) {
        int[] a = nums.clone();
        for (int i = 1; i < a.length; i++) {
            int x = a[i], j = i - 1;
            while (j >= 0 && a[j] > x) { a[j + 1] = a[j]; j--; }
            a[j + 1] = x;
        }
        return a;
    }

    static void merge(int[] a, int[] buf, int lo, int mid, int hi) {
        if (a[mid] <= a[mid + 1]) return;                  // already ordered: skip
        System.arraycopy(a, lo, buf, lo, hi - lo + 1);
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) a[k] = buf[j++];
            else if (j > hi) a[k] = buf[i++];
            else a[k] = buf[i] <= buf[j] ? buf[i++] : buf[j++];   // <= keeps it stable
        }
    }

    static int[] sortTopDown(int[] nums) {
        int[] a = nums.clone(), buf = new int[a.length];
        topDown(a, buf, 0, a.length - 1);
        return a;
    }
    private static void topDown(int[] a, int[] buf, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        topDown(a, buf, lo, mid);
        topDown(a, buf, mid + 1, hi);
        merge(a, buf, lo, mid, hi);
    }

    static int[] sortArray(int[] nums) {
        int[] a = nums.clone(), buf = new int[a.length];
        int n = a.length;
        for (int width = 1; width < n; width *= 2)
            for (int lo = 0; lo + width < n; lo += 2 * width)
                merge(a, buf, lo, lo + width - 1, Math.min(lo + 2 * width - 1, n - 1));
        return a;
    }

    public static void main(String[] args) {
        check("[5,2,3,1]", new int[]{1, 2, 3, 5}, sortArray(new int[]{5, 2, 3, 1}));
        check("[5,1,1,2,0,0]", new int[]{0, 0, 1, 1, 2, 5}, sortTopDown(new int[]{5, 1, 1, 2, 0, 0}));
        Random r = new Random(3);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -50, 50);
            int[] want = insertionSort(a);
            same("top-down", want, sortTopDown(a));
            same("bottom-up", want, sortArray(a));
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
