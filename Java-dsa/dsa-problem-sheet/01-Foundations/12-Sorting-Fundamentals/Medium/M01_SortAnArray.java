/*
 * ============================================================================
 *  MEDIUM 01 : SORT AN ARRAY                                  LeetCode #912
 *  https://leetcode.com/problems/sort-an-array/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java M01_SortAnArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort nums ascending WITHOUT built-in sort, in O(n log n) and as little extra
 *    space as possible. -5·10^4 <= nums[i] <= 5·10^4.
 *
 *  HOW TO THINK ABOUT IT
 *    Insertion sort: grow a sorted prefix, inserting each new element by shifting
 *    bigger ones right. Fine for small or nearly sorted inputs, O(n^2) in general.
 *
 *    Merge sort: split in half, sort each half, MERGE two sorted halves.
 *
 *          [5 2 3 1]
 *         /         \
 *      [5 2]       [3 1]          log n levels
 *      /  \        /  \
 *    [5]  [2]    [3]  [1]
 *      \  /        \  /
 *      [2 5]       [1 3]          each level merges n elements: O(n)
 *         \         /
 *          [1 2 3 5]              total O(n log n)
 *
 *    Heap sort: build a max-heap in place, repeatedly swap the root (max) to the
 *    end and sift down. O(n log n), O(1) extra space, not stable.
 *
 *    Counting sort: the value range is only 10^5 + 1, so count and rewrite:
 *    O(n + range).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Mention an O(n^2) sort to show the baseline.
 *    2. Implement merge sort (clean, stable, guaranteed O(n log n)).
 *    3. If asked for O(1) space: heap sort. If asked "faster?": counting sort,
 *       because the range is bounded.
 *    4. Mention why naive quicksort can TLE: sorted/all-equal inputs -> O(n^2)
 *       without a random pivot / 3-way partition.
 *
 *  APPROACH 1 · BRUTE FORCE — insertion sort              Time O(n^2)        Space O(1)
 *  APPROACH 2 · MERGE SORT                                Time O(n log n)    Space O(n)
 *  APPROACH 3 · HEAP SORT                                 Time O(n log n)    Space O(1)
 *  APPROACH 4 · COUNTING SORT (best for this range)       Time O(n + range)  Space O(range)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    n = 5·10^4: insertion ≈ 1.25·10^9 shifts in the worst case; merge sort
 *    ≈ 8·10^5 comparisons; counting ≈ 1.5·10^5 steps.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Insertion:"Keep a sorted prefix and insert each element into it: O(n^2) worst."
 *    Merge:   "Recursively sort both halves and merge them with two pointers. log n levels,
 *              O(n) each: O(n log n) time, O(n) buffer. Stable."
 *    Heap:    "Heapify in place in O(n), then n times move the max to the end and sift down:
 *              O(n log n), O(1) extra space."
 *    Counting:"Values lie in a range of 10^5, so I count occurrences and write them back
 *              in order: O(n + range)."
 *
 *  EDGE CASES   duplicates; negatives; already sorted; reverse sorted; length 1.
 * ============================================================================
 */

import java.util.*;

public class M01_SortAnArray {

    // APPROACH 1: insertion sort
    static int[] insertionSort(int[] nums) {
        int[] a = nums.clone();
        for (int i = 1; i < a.length; i++) {
            int x = a[i], j = i - 1;
            while (j >= 0 && a[j] > x) { a[j + 1] = a[j]; j--; }   // shift bigger ones right
            a[j + 1] = x;
        }
        return a;
    }

    // APPROACH 2: merge sort
    static int[] mergeSort(int[] nums) {
        int[] a = nums.clone(), buf = new int[a.length];
        mergeSort(a, buf, 0, a.length - 1);
        return a;
    }
    private static void mergeSort(int[] a, int[] buf, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        mergeSort(a, buf, lo, mid);
        mergeSort(a, buf, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) buf[k++] = a[i] <= a[j] ? a[i++] : a[j++];   // <= keeps it stable
        while (i <= mid) buf[k++] = a[i++];
        while (j <= hi) buf[k++] = a[j++];
        System.arraycopy(buf, lo, a, lo, hi - lo + 1);
    }

    // APPROACH 3: heap sort
    static int[] heapSort(int[] nums) {
        int[] a = nums.clone();
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);   // build max-heap
        for (int end = n - 1; end > 0; end--) {
            int t = a[0]; a[0] = a[end]; a[end] = t;               // max to the end
            siftDown(a, 0, end);
        }
        return a;
    }
    private static void siftDown(int[] a, int i, int n) {
        while (2 * i + 1 < n) {
            int c = 2 * i + 1;
            if (c + 1 < n && a[c + 1] > a[c]) c++;                 // larger child
            if (a[i] >= a[c]) return;
            int t = a[i]; a[i] = a[c]; a[c] = t;
            i = c;
        }
    }

    // APPROACH 4: counting sort over [-50000, 50000]
    static int[] sortArray(int[] nums) {
        final int OFF = 50000;
        int[] cnt = new int[2 * OFF + 1];
        for (int x : nums) cnt[x + OFF]++;
        int[] out = new int[nums.length];
        int w = 0;
        for (int v = 0; v < cnt.length; v++) while (cnt[v]-- > 0) out[w++] = v - OFF;
        return out;
    }

    public static void main(String[] args) {
        check("[5,2,3,1]", new int[]{1, 2, 3, 5}, sortArray(new int[]{5, 2, 3, 1}));
        check("[5,1,1,2,0,0]", new int[]{0, 0, 1, 1, 2, 5}, mergeSort(new int[]{5, 1, 1, 2, 0, 0}));
        check("heap [3,-1,2]", new int[]{-1, 2, 3}, heapSort(new int[]{3, -1, 2}));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(15), -50000, 50000);
            if (t % 4 == 0) a = randArray(r, 1 + r.nextInt(15), -3, 3);   // lots of duplicates
            int[] want = insertionSort(a);
            same("merge", want, mergeSort(a));
            same("heap", want, heapSort(a));
            same("counting", want, sortArray(a));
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
