/*
 * ============================================================================
 *  EASY 01 : MERGE SORTED ARRAY  (k = 2)                      LeetCode #88
 *  https://leetcode.com/problems/merge-sorted-array/
 *  Stage 3 · Pattern 31 · K-way Merge
 *  Run:  java E01_MergeSortedArray.java
 *  Full write-up: 24-Merge-Sort/Easy/E01_MergeSortedArray.java
 * ============================================================================
 *
 *  K-WAY VIEW
 *    With k = 2 sources, "the heap of heads" is just a comparison of the two heads.
 *    Here we merge from the BACK (largest first) because the free space is at the end
 *    of nums1.
 *
 *  APPROACH 1 · BRUTE FORCE — append + sort               Time O((m+n) log(m+n))
 *  APPROACH 2 · TWO-HEAD MERGE FROM THE BACK (best)       Time O(m+n)  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Two sorted sources: compare their current tails and write the larger into the last free
 *     slot, moving that pointer. It's the k = 2 case of k-way merge."
 * ============================================================================
 */

import java.util.*;

public class E01_MergeSortedArray {

    static void mergeSort(int[] nums1, int m, int[] nums2, int n) { System.arraycopy(nums2, 0, nums1, m, n); Arrays.sort(nums1); }

    static void merge(int[] nums1, int m, int[] nums2, int n) {
        int i = m - 1, j = n - 1, w = m + n - 1;
        while (j >= 0) nums1[w--] = (i >= 0 && nums1[i] > nums2[j]) ? nums1[i--] : nums2[j--];
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 0, 0, 0};
        merge(a, 3, new int[]{2, 5, 6}, 3);
        check("example", new int[]{1, 2, 2, 3, 5, 6}, a);
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int m = r.nextInt(6), n = r.nextInt(6);
            int[] x = randArray(r, m, -9, 9), y = randArray(r, n, -9, 9);
            Arrays.sort(x); Arrays.sort(y);
            int[] p = Arrays.copyOf(x, m + n), q = p.clone();
            mergeSort(p, m, y, n); merge(q, m, y, n);
            same("merge", p, q);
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
