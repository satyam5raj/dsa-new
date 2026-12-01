/*
 * ============================================================================
 *  HARD 01 : WIGGLE SORT II                                   LeetCode #324
 *  https://leetcode.com/problems/wiggle-sort-ii/
 *  Stage 3 · Pattern 25 · Quick Sort (Partitioning)
 *  Run:  java H01_WiggleSortII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Reorder so nums[0] < nums[1] > nums[2] < nums[3] ... (strict). A valid answer
 *    is guaranteed to exist. Follow-up: O(n) time and/or O(1) extra space.
 *      [1,5,1,1,6,4] -> e.g. [1,6,1,5,1,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Split values into a SMALL half and a LARGE half. Small values go to even
 *    indexes, large values to odd indexes. The danger is duplicates of the median
 *    ending up next to each other. Fix: place both halves in REVERSE order, so the
 *    median copies end up as far apart as possible:
 *
 *      sorted   [1 1 1 4 5 6]     small = [1 1 1], large = [4 5 6]
 *      evens get small reversed: 1 1 1     odds get large reversed: 6 5 4
 *      result   [1 6 1 5 1 4]  ✓
 *
 *    O(n) version: find the median with QUICKSELECT, then do a 3-way partition
 *    (> median | == median | < median) over a "virtual index" that visits the odd
 *    positions first, then the even ones:  virtual(i) = (1 + 2i) % (n | 1).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort + interleave reversed halves -> O(n log n), O(n) copy. (Say why plain
 *       interleaving fails on [4,5,5,6].)
 *    2. Quickselect the median (expected O(n)) + 3-way partition with index mapping
 *       -> O(n) expected time, O(1) extra space.
 *
 *  APPROACH 1 · SORT + REVERSED-HALVES INTERLEAVE         Time O(n log n)  Space O(n)
 *  APPROACH 2 · QUICKSELECT + VIRTUAL-INDEX 3-WAY (best)  Time O(n) expected  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We never need the full order, only "smaller than median / median / larger than
 *    median": that's a selection plus one partition, both linear.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort, then fill even indexes with the smaller half and odd indexes with the
 *            larger half, both from their largest element down, which keeps equal median
 *            values apart."
 *    Fast:  "I don't need the full sort. Quickselect finds the median in expected O(n). Then
 *            a Dutch-flag partition puts larger values on odd slots and smaller on even slots
 *            by iterating over a remapped index (1 + 2i) mod (n | 1)."
 *
 *  EDGE CASES   many copies of the median; odd n; two elements.
 * ============================================================================
 */

import java.util.*;

public class H01_WiggleSortII {

    static boolean isWiggle(int[] a) {
        for (int i = 1; i < a.length; i++) if (i % 2 == 1 ? a[i] <= a[i - 1] : a[i] >= a[i - 1]) return false;
        return true;
    }

    static void wiggleSortSort(int[] nums) {
        int n = nums.length;
        int[] s = nums.clone();
        Arrays.sort(s);
        int small = (n - 1) / 2, large = n - 1;            // last index of each half
        for (int i = 0; i < n; i++) nums[i] = (i % 2 == 0) ? s[small--] : s[large--];
    }

    static final Random RND = new Random(7);

    static void wiggleSort(int[] nums) {
        int n = nums.length;
        int median = quickselect(nums, 0, n - 1, n / 2);
        int i = 0, lo = 0, hi = n - 1;                     // 3-way partition on virtual indexes
        while (i <= hi) {
            int vi = idx(i, n);
            if (nums[vi] > median) swap(nums, idx(lo++, n), idx(i++, n));
            else if (nums[vi] < median) swap(nums, vi, idx(hi--, n));
            else i++;
        }
    }
    private static int idx(int i, int n) { return (1 + 2 * i) % (n | 1); }   // odd slots first, then even
    private static int quickselect(int[] a, int lo, int hi, int k) {
        while (true) {
            if (lo == hi) return a[lo];
            int pivot = a[lo + RND.nextInt(hi - lo + 1)];
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (k < lt) hi = lt - 1;
            else if (k > gt) lo = gt + 1;
            else return pivot;
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    static boolean sameMultiset(int[] a, int[] b) { int[] x = a.clone(), y = b.clone(); Arrays.sort(x); Arrays.sort(y); return Arrays.equals(x, y); }

    public static void main(String[] args) {
        int[] a = {1, 5, 1, 1, 6, 4};
        wiggleSort(a);
        check("[1,5,1,1,6,4]", true, isWiggle(a));
        int[] b = {1, 3, 2, 2, 3, 1};
        wiggleSort(b);
        check("[1,3,2,2,3,1]", true, isWiggle(b));
        int[] c = {4, 5, 5, 6};
        wiggleSort(c);
        check("[4,5,5,6] (median duplicates)", true, isWiggle(c));
        Random r = new Random(8);
        int tested = 0;
        while (tested < 400) {
            int[] x = randArray(r, 1 + r.nextInt(10), 0, 5);
            int[] s = x.clone();
            wiggleSortSort(s);
            if (!isWiggle(s)) continue;                    // only inputs that have an answer
            tested++;
            int[] f = x.clone();
            wiggleSort(f);
            same("fast wiggle " + Arrays.toString(x), true, isWiggle(f));
            same("same values", true, sameMultiset(x, f));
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
