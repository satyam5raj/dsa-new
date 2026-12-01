/*
 * ============================================================================
 *  HARD 01 : WIGGLE SORT II  (DNF over virtual indexes)       LeetCode #324
 *  https://leetcode.com/problems/wiggle-sort-ii/
 *  Stage 3 · Pattern 29 · Dutch National Flag
 *  Run:  java H01_WiggleSortII.java
 *  Full write-up: 25-Quick-Sort/Hard/H01_WiggleSortII.java
 * ============================================================================
 *
 *  THE FLAG VIEW
 *    After finding the median m, we want three groups: > m, == m, < m. The twist is
 *    that the groups shouldn't be contiguous in the REAL array but in a VIRTUAL order
 *    that lists odd positions first, then even ones:
 *
 *        virtual i:  0  1  2  3  4  5        (n = 6, n | 1 = 7)
 *        real idx:   1  3  5  0  2  4        idx(i) = (1 + 2i) % 7
 *
 *    Running the ordinary Dutch flag on idx(i) puts the large group on odd slots and
 *    the small group on even slots, with median copies in between.
 *
 *  APPROACH 1 · SORT + INTERLEAVE REVERSED HALVES         Time O(n log n)     Space O(n)
 *  APPROACH 2 · QUICKSELECT + DNF ON VIRTUAL INDEXES      Time O(n) expected  Space O(1)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "It's a standard three-colour partition — bigger than median, equal, smaller — performed
 *     through an index mapping so that 'the front of the array' means the odd positions."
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
        int small = (n - 1) / 2, large = n - 1;
        for (int i = 0; i < n; i++) nums[i] = (i % 2 == 0) ? s[small--] : s[large--];
    }

    static void wiggleSort(int[] nums) {
        int n = nums.length;
        int[] s = nums.clone();
        Arrays.sort(s);                                    // (quickselect in pattern 26; sort keeps this file short)
        int m = s[n / 2], low = 0, mid = 0, high = n - 1;
        while (mid <= high) {
            int vm = idx(mid, n);
            if (nums[vm] > m) swap(nums, idx(low++, n), idx(mid++, n));
            else if (nums[vm] < m) swap(nums, vm, idx(high--, n));
            else mid++;
        }
    }
    static int idx(int i, int n) { return (1 + 2 * i) % (n | 1); }
    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {1, 5, 1, 1, 6, 4};
        wiggleSort(a);
        check("[1,5,1,1,6,4]", true, isWiggle(a));
        Random r = new Random(5);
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
