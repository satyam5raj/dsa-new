/*
 * ============================================================================
 *  HARD 02 : MEDIAN OF TWO SORTED ARRAYS  (revisited as binary search)   LC #4
 *  https://leetcode.com/problems/median-of-two-sorted-arrays/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java H02_MedianTwoSortedArrays.java
 *  Full write-up with the merge approaches:
 *    01-Foundations/01-Time-and-Space-Complexity/Hard/H01_MedianOfTwoSortedArrays.java
 * ============================================================================
 *
 *  WHY IT'S A BINARY SEARCH PROBLEM
 *    Binary search doesn't need a sorted array; it needs a MONOTONE YES/NO question.
 *    Take i elements from A (the smaller array) and j = half - i from B. Ask:
 *        "Did I take too many from A?"  i.e.  A[i-1] > B[j]
 *    For small i the answer is NO, for large i it's YES: NO NO NO YES YES.
 *    The correct partition is the last NO, where also B[j-1] <= A[i].
 *
 *          A:  1   3 │ 8   9
 *          B:  2   4   5 │ 7  10        valid: 3 <= 7 and 5 <= 8
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Merge (O(m+n)) as the baseline.
 *    2. Reframe "median" as "a split with half the elements on the left".
 *    3. Binary search the split in the smaller array: O(log min(m, n)).
 *
 *  APPROACH 1 · BRUTE FORCE — merge, read the middle         Time O(m+n)            Space O(m+n)
 *  APPROACH 2 · BINARY SEARCH ON THE PARTITION (best)        Time O(log min(m,n))   Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Merge:     "Two-pointer merge, then take the middle element(s)."
 *    Partition: "I binary search how many elements the left half takes from the smaller array.
 *                If A's left max exceeds B's right min I took too many from A; if B's left max
 *                exceeds A's right min I took too few. When neither happens, the median comes
 *                from the four boundary values. Infinity sentinels handle empty sides."
 *
 *  EDGE CASES   one array empty; all of A < all of B; total odd vs even.
 * ============================================================================
 */

import java.util.*;

public class H02_MedianTwoSortedArrays {

    static double medianMerge(int[] A, int[] B) {
        int[] m = new int[A.length + B.length];
        int i = 0, j = 0, k = 0;
        while (i < A.length || j < B.length) m[k++] = (j >= B.length || (i < A.length && A[i] <= B[j])) ? A[i++] : B[j++];
        int n = m.length;
        return n % 2 == 1 ? m[n / 2] : (m[n / 2 - 1] + m[n / 2]) / 2.0;
    }

    static double findMedianSortedArrays(int[] A, int[] B) {
        if (A.length > B.length) return findMedianSortedArrays(B, A);
        int m = A.length, n = B.length, half = (m + n + 1) / 2, lo = 0, hi = m;
        while (lo <= hi) {
            int i = (lo + hi) >>> 1, j = half - i;
            int aL = i > 0 ? A[i - 1] : Integer.MIN_VALUE, aR = i < m ? A[i] : Integer.MAX_VALUE;
            int bL = j > 0 ? B[j - 1] : Integer.MIN_VALUE, bR = j < n ? B[j] : Integer.MAX_VALUE;
            if (aL > bR) hi = i - 1;                 // too many from A
            else if (bL > aR) lo = i + 1;            // too few from A
            else {
                int leftMax = Math.max(aL, bL);
                return (m + n) % 2 == 1 ? leftMax : (leftMax + (double) Math.min(aR, bR)) / 2.0;
            }
        }
        throw new IllegalArgumentException();
    }

    public static void main(String[] args) {
        check("[1,3]+[2]", 2.0, findMedianSortedArrays(new int[]{1, 3}, new int[]{2}));
        check("[1,2]+[3,4]", 2.5, findMedianSortedArrays(new int[]{1, 2}, new int[]{3, 4}));
        Random r = new Random(11);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, r.nextInt(7), -9, 9), b = randArray(r, r.nextInt(7) + (a.length == 0 ? 1 : 0), -9, 9);
            Arrays.sort(a); Arrays.sort(b);
            same(Arrays.toString(a) + Arrays.toString(b), medianMerge(a, b), findMedianSortedArrays(a, b));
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
