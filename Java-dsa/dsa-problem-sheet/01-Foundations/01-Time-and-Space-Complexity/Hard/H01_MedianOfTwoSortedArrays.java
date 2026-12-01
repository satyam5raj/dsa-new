/*
 * ============================================================================
 *  HARD 01 : MEDIAN OF TWO SORTED ARRAYS                      LeetCode #4
 *  https://leetcode.com/problems/median-of-two-sorted-arrays/
 *  Stage 1 · Pattern 01 · Time and Space Complexity
 *  Run:  java H01_MedianOfTwoSortedArrays.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted arrays A (size m) and B (size n). Return the median of all m+n
 *    values in O(log(m+n)).
 *      A = [1,3], B = [2]   -> 2.0        A = [1,2], B = [3,4] -> 2.5
 *
 *  HOW TO THINK ABOUT IT
 *    The median splits the merged array into a LEFT half and a RIGHT half.
 *    We don't need the merged ORDER, just a valid SPLIT. Cut A after i
 *    elements and B after j elements, with i + j = half:
 *
 *          A:  1   3 │ 8   9               i = 2 from A on the left
 *          B:  2   4   5 │ 7  10           j = 3 from B on the left
 *              LEFT HALF │ RIGHT HALF
 *
 *    The cut is valid when everything on the left <= everything on the right:
 *        A[i-1] <= B[j]   and   B[j-1] <= A[i]         (3 <= 7 ✓, 5 <= 8 ✓)
 *    Then the median is max(left)  (odd total), or (max(left)+min(right))/2.
 *    Choosing i fixes j, so it's a 1-D search: binary search i in the SMALLER
 *    array. If A[i-1] > B[j] we took too many from A -> go left, else go right.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: merge (two pointers), read the middle. O(m+n) time and space.
 *    2. Improve space: walk the merge only to the middle, keep two values.
 *    3. For log time: "median = partition", define i and j = half - i.
 *    4. State the validity condition and which way to move.
 *    5. Use -inf / +inf sentinels for empty sides; search the smaller array.
 *
 *  APPROACH 1 · BRUTE FORCE — full merge               Time O(m+n)  Space O(m+n)
 *  APPROACH 2 · MERGE ONLY TO THE MIDDLE               Time O(m+n)  Space O(1)
 *  APPROACH 3 · BINARY SEARCH THE PARTITION (best)     Time O(log min(m,n))  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Merging touches every element. The partition search only tries
 *    log2(min(m,n)) cut positions, because "took too many from A" is monotone
 *    in i: once a cut is too far right, every cut further right is too.
 *
 *  DRY RUN   A = [1,3,8,9], B = [2,4,5,7,10]   total 9, half = 5
 *    lo=0 hi=4  i=2 j=3  aL=3 aR=8 bL=5 bR=7   3<=7 ✓  5<=8 ✓  -> odd -> max(3,5) = 5
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Merge:     "Two-pointer merge like merge sort, then read the middle:
 *                O(m+n) time and space."
 *    Half-merge:"I only need the middle, so I merge up to index (m+n)/2 keeping
 *                the last two values: O(m+n) time, O(1) space."
 *    Partition: "I pick i elements from A and half-i from B for the left half.
 *                The split is valid when A's left max <= B's right min and B's
 *                left max <= A's right min. If A's left max is too big I move
 *                i left, otherwise right, so I binary search i over the smaller
 *                array: O(log min(m,n))."
 *
 *  EDGE CASES   one array empty; all of A smaller than B; duplicates; total odd/even.
 * ============================================================================
 */

import java.util.*;

public class H01_MedianOfTwoSortedArrays {

    // APPROACH 1: full merge — O(m+n) time and space
    static double medianBrute(int[] A, int[] B) {
        int[] m = new int[A.length + B.length];
        int i = 0, j = 0, k = 0;
        while (i < A.length || j < B.length)
            m[k++] = (j >= B.length || (i < A.length && A[i] <= B[j])) ? A[i++] : B[j++];
        int n = m.length;
        return n % 2 == 1 ? m[n / 2] : (m[n / 2 - 1] + m[n / 2]) / 2.0;
    }

    // APPROACH 2: merge only up to the middle — O(m+n) time, O(1) space
    static double medianHalfMerge(int[] A, int[] B) {
        int total = A.length + B.length, i = 0, j = 0, prev = 0, cur = 0;
        for (int step = 0; step <= total / 2; step++) {
            prev = cur;
            cur = (j >= B.length || (i < A.length && A[i] <= B[j])) ? A[i++] : B[j++];
        }
        return total % 2 == 1 ? cur : (prev + cur) / 2.0;
    }

    // APPROACH 3: binary search the partition — O(log min(m,n))
    static double findMedianSortedArrays(int[] A, int[] B) {
        if (A.length > B.length) return findMedianSortedArrays(B, A);   // search the smaller array
        int m = A.length, n = B.length, half = (m + n + 1) / 2;
        int lo = 0, hi = m;
        while (lo <= hi) {
            int i = (lo + hi) >>> 1;          // taken from A
            int j = half - i;                 // taken from B
            int aLeft  = i > 0 ? A[i - 1] : Integer.MIN_VALUE, aRight = i < m ? A[i] : Integer.MAX_VALUE;
            int bLeft  = j > 0 ? B[j - 1] : Integer.MIN_VALUE, bRight = j < n ? B[j] : Integer.MAX_VALUE;
            if (aLeft <= bRight && bLeft <= aRight) {
                int leftMax = Math.max(aLeft, bLeft);
                if ((m + n) % 2 == 1) return leftMax;
                return (leftMax + (double) Math.min(aRight, bRight)) / 2.0;
            }
            if (aLeft > bRight) hi = i - 1;   // too many from A
            else lo = i + 1;                  // too few from A
        }
        throw new IllegalArgumentException("arrays are not sorted");
    }

    public static void main(String[] args) {
        check("[1,3] + [2]", 2.0, findMedianSortedArrays(new int[]{1, 3}, new int[]{2}));
        check("[1,2] + [3,4]", 2.5, findMedianSortedArrays(new int[]{1, 2}, new int[]{3, 4}));
        check("[] + [1]", 1.0, findMedianSortedArrays(new int[]{}, new int[]{1}));
        check("[1,3,8,9] + [2,4,5,7,10]", 5.0, findMedianSortedArrays(new int[]{1, 3, 8, 9}, new int[]{2, 4, 5, 7, 10}));
        check("half-merge [1,2] + [3,4]", 2.5, medianHalfMerge(new int[]{1, 2}, new int[]{3, 4}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, r.nextInt(8), -20, 20), b = randArray(r, r.nextInt(8) + (a.length == 0 ? 1 : 0), -20, 20);
            Arrays.sort(a); Arrays.sort(b);
            double want = medianBrute(a, b);
            same("partition " + Arrays.toString(a) + Arrays.toString(b), want, findMedianSortedArrays(a, b));
            same("half-merge " + Arrays.toString(a) + Arrays.toString(b), want, medianHalfMerge(a, b));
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

    static void summary() {
        System.out.println("   " + passed + "/" + total + " checks passed");
        if (passed != total) System.exit(1);
    }
}
