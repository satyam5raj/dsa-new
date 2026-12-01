/*
 * ============================================================================
 *  EASY 01 : MERGE SORTED ARRAY                               LeetCode #88
 *  https://leetcode.com/problems/merge-sorted-array/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java E01_MergeSortedArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    nums1 has length m + n: m real values followed by n zeros (room). Merge the
 *    sorted nums2 (length n) into nums1, in place, sorted.
 *      nums1 = [1,2,3,0,0,0], m = 3, nums2 = [2,5,6], n = 3 -> [1,2,2,3,5,6]
 *
 *  HOW TO THINK ABOUT IT
 *    Merging from the FRONT would overwrite nums1 values we haven't used yet.
 *    The free space is at the BACK, so merge from the back, largest first:
 *
 *      nums1 [1 2 3 _ _ _]    nums2 [2 5 6]
 *                 i     w             j          3 vs 6 -> 6 at w
 *      [1 2 3 _ _ 6]  5 at w-1  -> [1 2 3 _ 5 6]  3 vs 2 -> 3 -> [1 2 _ 3 5 6] ...
 *
 *    When nums2 is exhausted the rest of nums1 is already in place.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: copy nums2 into the tail and Arrays.sort -> O((m+n) log(m+n)).
 *    2. Standard merge into a temporary array, copy back -> O(m+n) time, O(m+n) space.
 *    3. Merge from the back in place -> O(m+n) time, O(1) space.
 *
 *  APPROACH 1 · BRUTE FORCE — append + sort               Time O((m+n) log(m+n))  Space O(1)*
 *  APPROACH 2 · MERGE INTO A BUFFER                       Time O(m+n)             Space O(m+n)
 *  APPROACH 3 · MERGE FROM THE BACK (best)                Time O(m+n)             Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Writing the largest elements first fills only the free slots, so no element of
 *    nums1 is overwritten before it's used.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:   "Copy nums2 into the empty tail and sort: ignores that both are sorted."
 *    Buffer: "Two-pointer merge into a new array, then copy back: O(m+n) extra space."
 *    Back:   "Three pointers: end of real nums1, end of nums2, end of the buffer. Put the
 *             larger of the two at the write position and move left. Stop when nums2 is
 *             used up. O(m+n), O(1)."
 *
 *  EDGE CASES   m = 0; n = 0; all of nums2 smaller than nums1.
 * ============================================================================
 */

import java.util.*;

public class E01_MergeSortedArray {

    static void mergeSort(int[] nums1, int m, int[] nums2, int n) {
        System.arraycopy(nums2, 0, nums1, m, n);
        Arrays.sort(nums1);
    }

    static void mergeBuffer(int[] nums1, int m, int[] nums2, int n) {
        int[] out = new int[m + n];
        int i = 0, j = 0, k = 0;
        while (i < m || j < n) out[k++] = (j >= n || (i < m && nums1[i] <= nums2[j])) ? nums1[i++] : nums2[j++];
        System.arraycopy(out, 0, nums1, 0, m + n);
    }

    static void merge(int[] nums1, int m, int[] nums2, int n) {
        int i = m - 1, j = n - 1, w = m + n - 1;
        while (j >= 0) {                                   // once nums2 is used up, nums1 is in place
            if (i >= 0 && nums1[i] > nums2[j]) nums1[w--] = nums1[i--];
            else nums1[w--] = nums2[j--];
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 0, 0, 0};
        merge(a, 3, new int[]{2, 5, 6}, 3);
        check("example 1", new int[]{1, 2, 2, 3, 5, 6}, a);
        int[] b = {0};
        merge(b, 0, new int[]{1}, 1);
        check("m = 0", new int[]{1}, b);
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int m = r.nextInt(6), n = r.nextInt(6);
            int[] x = randArray(r, m, -9, 9), y = randArray(r, n, -9, 9);
            Arrays.sort(x); Arrays.sort(y);
            int[] n1 = Arrays.copyOf(x, m + n), n2 = n1.clone(), n3 = n1.clone();
            mergeSort(n1, m, y, n); mergeBuffer(n2, m, y, n); merge(n3, m, y, n);
            same("buffer", n1, n2);
            same("from back", n1, n3);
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
