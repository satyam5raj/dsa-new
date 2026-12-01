/*
 * ============================================================================
 *  MEDIUM 01 : SORT AN ARRAY WITH QUICK SORT                  LeetCode #912
 *  https://leetcode.com/problems/sort-an-array/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java M01_QuickSort.java
 *  Merge/heap/counting versions: 24-Merge-Sort/Medium/M01_SortAnArray.java,
 *                                01-Foundations/12-Sorting-Fundamentals/Medium/M01_SortAnArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort nums ascending without built-ins. LeetCode's tests include sorted arrays
 *    and arrays of all-equal values specifically to break naive quicksort.
 *
 *  HOW TO THINK ABOUT IT
 *    quicksort(lo, hi): pick a pivot, PARTITION so smaller values are left and larger
 *    right, recurse on both sides.
 *
 *      [3 6 1 8 2 9 2]  pivot 3
 *      partition -> [2 1 2 | 3 | 8 9 6]
 *      recurse left [2 1 2] and right [8 9 6]
 *
 *    Why naive versions fail:
 *      - first element as pivot on SORTED input: one side is empty every time ->
 *        n levels -> O(n^2) and a deep recursion.
 *      - 2-way partition with ALL-EQUAL values: same problem.
 *    Fixes: RANDOM pivot (expected O(n log n) on any input) and 3-WAY partition
 *    (< pivot | == pivot | > pivot), which removes all equal values in one pass.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Write Lomuto partition with the last element as pivot; state its O(n^2) cases.
 *    2. Randomise the pivot.
 *    3. Switch to a 3-way (Dutch flag) partition for duplicates.
 *
 *  APPROACH 1 · BRUTE FORCE — fixed pivot (last element)   Time O(n log n) avg, O(n^2) worst
 *  APPROACH 2 · RANDOM PIVOT, LOMUTO                       Time O(n log n) expected; O(n^2) on all-equal
 *  APPROACH 3 · RANDOM PIVOT + 3-WAY PARTITION (best)      Time O(n log n) expected, any input
 *       Space O(log n) expected stack (recurse into the smaller side to guarantee it).
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A random pivot splits reasonably on average no matter how the input is ordered;
 *    3-way partitioning makes duplicates collapse into the middle band instead of
 *    being re-partitioned forever.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Fixed:  "Partition around the last element and recurse: fine on random data, but sorted
 *             input makes every split 0/n−1, so O(n^2)."
 *    Random: "Picking the pivot uniformly at random gives expected O(n log n) for any order."
 *    3-way:  "With many duplicates I partition into <, =, > in one pass (lt, i, gt pointers)
 *             and only recurse into < and >. Equal values are finished immediately."
 *
 *  EDGE CASES   sorted / reverse sorted; all equal; two elements.
 * ============================================================================
 */

import java.util.*;

public class M01_QuickSort {

    static final Random RND = new Random(42);

    // APPROACH 1: Lomuto with the last element as pivot
    static int[] quickFixed(int[] nums) { int[] a = nums.clone(); fixed(a, 0, a.length - 1); return a; }
    private static void fixed(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int p = lomuto(a, lo, hi);
        fixed(a, lo, p - 1);
        fixed(a, p + 1, hi);
    }
    private static int lomuto(int[] a, int lo, int hi) {
        int pivot = a[hi], w = lo;
        for (int r = lo; r < hi; r++) if (a[r] < pivot) swap(a, w++, r);
        swap(a, w, hi);                                    // pivot to its final place
        return w;
    }

    // APPROACH 2: random pivot, Lomuto
    static int[] quickRandom(int[] nums) { int[] a = nums.clone(); random(a, 0, a.length - 1); return a; }
    private static void random(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        swap(a, lo + RND.nextInt(hi - lo + 1), hi);       // random pivot moved to the end
        int p = lomuto(a, lo, hi);
        random(a, lo, p - 1);
        random(a, p + 1, hi);
    }

    // APPROACH 3: random pivot + 3-way partition
    static int[] sortArray(int[] nums) { int[] a = nums.clone(); threeWay(a, 0, a.length - 1); return a; }
    private static void threeWay(int[] a, int lo, int hi) {
        while (lo < hi) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;                  // [lo,lt) < p, [lt,i) == p, (gt,hi] > p
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (lt - lo < hi - gt) { threeWay(a, lo, lt - 1); lo = gt + 1; }   // recurse on the smaller side
            else { threeWay(a, gt + 1, hi); hi = lt - 1; }
        }
    }

    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        check("[5,2,3,1]", new int[]{1, 2, 3, 5}, sortArray(new int[]{5, 2, 3, 1}));
        check("[5,1,1,2,0,0]", new int[]{0, 0, 1, 1, 2, 5}, sortArray(new int[]{5, 1, 1, 2, 0, 0}));
        int[] equal = new int[50000];
        Arrays.fill(equal, 7);
        long t0 = System.nanoTime();
        int[] out = sortArray(equal);
        check("50,000 equal values (3-way handles it)", true, out[0] == 7 && (System.nanoTime() - t0) < 2_000_000_000L);
        int[] sorted = new int[50000];
        for (int i = 0; i < sorted.length; i++) sorted[i] = i;
        check("50,000 sorted values (random pivot)", true, Arrays.equals(sorted, quickRandom(sorted)));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -10, 10);
            int[] want = a.clone();
            Arrays.sort(want);
            same("fixed", want, quickFixed(a));
            same("random", want, quickRandom(a));
            same("3-way", want, sortArray(a));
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
