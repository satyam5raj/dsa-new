/*
 * ============================================================================
 *  MEDIUM 02 : PARTITION ARRAY ACCORDING TO GIVEN PIVOT       LeetCode #2161
 *  https://leetcode.com/problems/partition-array-according-to-given-pivot/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java M02_PartitionArrayByPivot.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rearrange so that: values < pivot come first, then values == pivot, then
 *    values > pivot, and the RELATIVE ORDER inside the < and > groups is kept.
 *      [9,12,5,10,14,3,10], pivot 10 -> [9,5,3,10,10,12,14]
 *
 *  HOW TO THINK ABOUT IT
 *    It's quicksort's 3-way partition but STABLE. In-place quick partitions aren't
 *    stable, so use an output array filled from BOTH ends at once:
 *      - "< pivot" values are written left-to-right from the front,
 *      - "> pivot" values are written right-to-left from the back while scanning
 *        the input backwards (so their order is preserved),
 *      - whatever is left in the middle is the pivot value.
 *
 *      [9 12 5 10 14 3 10]
 *      front: 9, 5, 3          back (scanning from the end): 14, 12
 *      out:   [9 5 3 _ _ 12 14]  -> middle filled with 10s
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: three lists, concatenate -> O(n) time and space (fine, but 3 passes of copying).
 *    2. One output array, two pointers from both ends in a single loop.
 *    Note: an in-place O(1) stable version is not possible in O(n) with simple
 *    swaps — say that if asked.
 *
 *  APPROACH 1 · BRUTE FORCE — three lists                 Time O(n)  Space O(n)
 *  APPROACH 2 · FILL FROM BOTH ENDS (best)                Time O(n)  Space O(n) output only
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    No intermediate lists or boxing: each value is written exactly once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Lists: "Three lists for less, equal, greater, then concatenate."
 *    Ends:  "One output array. Index i scans forward writing smaller values from the left;
 *            index j = n−1−i scans backward writing larger values from the right; the gap in
 *            the middle gets the pivot. Both groups keep their order."
 *
 *  EDGE CASES   pivot appears many times; no smaller or no larger values.
 * ============================================================================
 */

import java.util.*;

public class M02_PartitionArrayByPivot {

    static int[] pivotLists(int[] a, int pivot) {
        List<Integer> lt = new ArrayList<>(), eq = new ArrayList<>(), gt = new ArrayList<>();
        for (int x : a) (x < pivot ? lt : x == pivot ? eq : gt).add(x);
        lt.addAll(eq); lt.addAll(gt);
        return lt.stream().mapToInt(Integer::intValue).toArray();
    }

    static int[] pivotArray(int[] a, int pivot) {
        int n = a.length;
        int[] out = new int[n];
        int L = 0, R = n - 1;
        for (int i = 0, j = n - 1; i < n; i++, j--) {
            if (a[i] < pivot) out[L++] = a[i];             // smaller: from the front, in order
            if (a[j] > pivot) out[R--] = a[j];             // larger: from the back, in order
        }
        while (L <= R) out[L++] = pivot;                   // the middle is all pivots
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{9, 5, 3, 10, 10, 12, 14}, pivotArray(new int[]{9, 12, 5, 10, 14, 3, 10}, 10));
        check("example 2", new int[]{-3, 2, 4, 3}, pivotArray(new int[]{-3, 4, 3, 2}, 2));
        Random r = new Random(5);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 0, 6);
            int pivot = a[r.nextInt(a.length)];            // pivot is an element of nums
            same(Arrays.toString(a) + " p=" + pivot, pivotLists(a, pivot), pivotArray(a, pivot));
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
