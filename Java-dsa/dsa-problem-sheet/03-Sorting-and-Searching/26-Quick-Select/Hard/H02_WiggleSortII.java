/*
 * ============================================================================
 *  HARD 02 : WIGGLE SORT II  (revisited: quickselect for the median)   LeetCode #324
 *  https://leetcode.com/problems/wiggle-sort-ii/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java H02_WiggleSortII.java
 *  Full write-up: 25-Quick-Sort/Hard/H01_WiggleSortII.java
 * ============================================================================
 *
 *  WHY QUICKSELECT
 *    The wiggle only needs to know, for each value, whether it is BELOW, EQUAL TO or
 *    ABOVE the median. Finding the median is a k-th smallest problem (k = n/2):
 *    quickselect in expected O(n). Then one 3-way partition on remapped indexes
 *    (odd slots first) places large values on odd positions and small ones on even.
 *
 *  APPROACH 1 · SORT + REVERSED HALVES INTERLEAVE         Time O(n log n)     Space O(n)
 *  APPROACH 2 · QUICKSELECT MEDIAN + 3-WAY PARTITION      Time O(n) expected  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Sorting gives an O(n log n) answer. But the arrangement only depends on each value's
 *     relation to the median, which quickselect finds in expected linear time; a Dutch-flag
 *     pass over the virtual index (1 + 2i) mod (n | 1) then does the placement in O(1) space."
 * ============================================================================
 */

import java.util.*;

public class H02_WiggleSortII {

    static boolean isWiggle(int[] a) {
        for (int i = 1; i < a.length; i++) if (i % 2 == 1 ? a[i] <= a[i - 1] : a[i] >= a[i - 1]) return false;
        return true;
    }

    static void wiggleSortSort(int[] nums) {
        int n = nums.length;
        int[] s = nums.clone();
        Arrays.sort(s);
        int small = (n - 1) / 2, large = n - 1;
        for (int i = 0; i < n; i++) nums[i] = (i % 2 == 0) ? s[small--] : s[large--];
    }

    static final Random RND = new Random(14);
    static void wiggleSort(int[] nums) {
        int n = nums.length, median = select(nums.clone(), n / 2);
        int i = 0, lo = 0, hi = n - 1;
        while (i <= hi) {
            int vi = (1 + 2 * i) % (n | 1);
            if (nums[vi] > median) swap(nums, (1 + 2 * lo++) % (n | 1), (1 + 2 * i++) % (n | 1));
            else if (nums[vi] < median) swap(nums, vi, (1 + 2 * hi--) % (n | 1));
            else i++;
        }
    }
    static int select(int[] a, int k) {
        int lo = 0, hi = a.length - 1;
        while (true) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)], lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (k < lt) hi = lt - 1; else if (k > gt) lo = gt + 1; else return pivot;
        }
    }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {1, 5, 1, 1, 6, 4};
        wiggleSort(a);
        check("[1,5,1,1,6,4]", true, isWiggle(a));
        Random r = new Random(15);
        int tested = 0;
        while (tested < 300) {
            int[] x = randArray(r, 1 + r.nextInt(10), 0, 5), s = x.clone();
            wiggleSortSort(s);
            if (!isWiggle(s)) continue;
            tested++;
            int[] f = x.clone();
            wiggleSort(f);
            same("wiggle " + Arrays.toString(x), true, isWiggle(f));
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
