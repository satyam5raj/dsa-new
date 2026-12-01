/*
 * ============================================================================
 *  HARD 02 : REVERSE PAIRS                                    LeetCode #493
 *  https://leetcode.com/problems/reverse-pairs/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java H02_ReversePairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count pairs i < j with nums[i] > 2 · nums[j]. Values are full 32-bit ints.
 *      [1,3,2,3,1] -> 2      [2,4,3,5,1] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Like inversions, but the condition differs from the merge order, so count in a
 *    SEPARATE pass before merging. Both halves are sorted, so for each left element
 *    a pointer into the right half only moves forward:
 *
 *      left [2 4]   right [1 3 5]       (some level of the recursion)
 *      i=2: j moves while 2 > 2·right[j]:  2 > 2? no -> 0 pairs
 *      i=4: 4 > 2·1 ✓ (j=1), 4 > 2·3? no -> 1 pair
 *
 *    2·nums[j] overflows int -> compare in long.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all pairs -> O(n^2).
 *    2. Merge sort; before each merge, two-pointer count across the halves -> O(n log n).
 *    3. Alternatives: Fenwick tree on compressed values (pattern 116).
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)      Space O(1)
 *  APPROACH 2 · MERGE SORT + TWO-POINTER COUNT (best)     Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    With both halves sorted, the set of right elements satisfying the condition
 *    for left[i] is a prefix that only grows as i grows: one sweep counts them all.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every pair with long arithmetic: O(n^2)."
 *    Merge: "Merge sort. After the two halves are sorted and before merging, walk the left
 *            half with i and the right half with j, advancing j while left[i] > 2·right[j];
 *            add (j − mid − 1) for each i. Then merge normally. O(n log n)."
 *
 *  EDGE CASES   overflow with values near Integer.MAX_VALUE; negatives; duplicates.
 * ============================================================================
 */

import java.util.*;

public class H02_ReversePairs {

    static int reversePairsBrute(int[] a) {
        int c = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if ((long) a[i] > 2L * a[j]) c++;
        return c;
    }

    static int reversePairs(int[] nums) {
        int[] a = nums.clone();
        return (int) sortCount(a, new int[a.length], 0, a.length - 1);
    }
    private static long sortCount(int[] a, int[] buf, int lo, int hi) {
        if (lo >= hi) return 0;
        int mid = (lo + hi) >>> 1;
        long cnt = sortCount(a, buf, lo, mid) + sortCount(a, buf, mid + 1, hi);
        for (int i = lo, j = mid + 1; i <= mid; i++) {            // count cross pairs
            while (j <= hi && (long) a[i] > 2L * a[j]) j++;
            cnt += j - (mid + 1);
        }
        System.arraycopy(a, lo, buf, lo, hi - lo + 1);             // then merge
        int i = lo, j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) a[k] = buf[j++];
            else if (j > hi) a[k] = buf[i++];
            else a[k] = buf[i] <= buf[j] ? buf[i++] : buf[j++];
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("[1,3,2,3,1]", 2, reversePairs(new int[]{1, 3, 2, 3, 1}));
        check("[2,4,3,5,1]", 3, reversePairs(new int[]{2, 4, 3, 5, 1}));
        check("overflow trap", 0, reversePairs(new int[]{2147483647, 2147483647, 2147483647}));
        check("negatives", 1, reversePairs(new int[]{-5, -5}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -10, 10);
            if (t % 10 == 0) for (int i = 0; i < a.length; i++) a[i] = r.nextBoolean() ? Integer.MAX_VALUE - r.nextInt(3) : Integer.MIN_VALUE + r.nextInt(3);
            same(Arrays.toString(a), reversePairsBrute(a), reversePairs(a));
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
