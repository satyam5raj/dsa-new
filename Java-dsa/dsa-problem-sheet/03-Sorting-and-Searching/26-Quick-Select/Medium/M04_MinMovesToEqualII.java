/*
 * ============================================================================
 *  MEDIUM 04 : MINIMUM MOVES TO EQUAL ARRAY ELEMENTS II       LeetCode #462
 *  https://leetcode.com/problems/minimum-moves-to-equal-array-elements-ii/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java M04_MinMovesToEqualII.java
 * ============================================================================
 *
 *  PROBLEM
 *    One move = +1 or -1 to one element. Minimum moves to make all elements equal.
 *      [1,2,3] -> 2   (all to 2)       [1,10,2,9] -> 16
 *
 *  HOW TO THINK ABOUT IT
 *    Cost(t) = Σ |a[i] - t|. The MEDIAN minimises a sum of absolute distances:
 *    moving t one step toward the side with more points always reduces the cost,
 *    until both sides balance — at the median.
 *
 *         1  2  3                 t = 2: |1-2| + 0 + |3-2| = 2
 *         ●──●──●                 t = 1: 0 + 1 + 2 = 3
 *            ↑ median
 *
 *    With sorted values, cost = Σ (a[n-1-i] - a[i]) for i < n/2 (pair outer elements).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: try every element as the target -> O(n^2).
 *    2. Sort, target = median -> O(n log n).
 *    3. Quickselect the median -> O(n) expected. Use long for the cost.
 *
 *  APPROACH 1 · BRUTE FORCE — every candidate target      Time O(n^2)          Space O(1)
 *  APPROACH 2 · SORT + MEDIAN                             Time O(n log n)      Space O(1)*
 *  APPROACH 3 · QUICKSELECT MEDIAN (best)                 Time O(n) expected   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Knowing the answer is the median turns an optimisation into a selection, and
 *    selection doesn't need a full sort.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try each value as the target and sum the distances: O(n^2)."
 *    Sort:  "The median minimises the total absolute distance, so sort and take a[n/2]."
 *    Select:"Find the median with quickselect in expected O(n) and sum |a[i] − median| in long."
 *
 *  EDGE CASES   even n (any value between the two middles works); overflow (long).
 * ============================================================================
 */

import java.util.*;

public class M04_MinMovesToEqualII {

    static long cost(int[] a, long t) { long s = 0; for (int x : a) s += Math.abs(x - t); return s; }

    static long minMovesBrute(int[] a) {
        long best = Long.MAX_VALUE;
        for (int x : a) best = Math.min(best, cost(a, x));
        return best;
    }

    static long minMovesSort(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        long s = 0;
        for (int i = 0, j = a.length - 1; i < j; i++, j--) s += a[j] - a[i];   // pair outer elements
        return s;
    }

    static final Random RND = new Random(10);
    static long minMoves2(int[] nums) {
        int[] a = nums.clone();
        int k = a.length / 2, lo = 0, hi = a.length - 1, median;
        while (true) {
            int pivot = a[lo + RND.nextInt(hi - lo + 1)], lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                if (a[i] < pivot) { int t = a[lt]; a[lt++] = a[i]; a[i++] = t; }
                else if (a[i] > pivot) { int t = a[gt]; a[gt--] = a[i]; a[i] = t; }
                else i++;
            }
            if (k < lt) hi = lt - 1; else if (k > gt) lo = gt + 1; else { median = pivot; break; }
        }
        return cost(nums, median);
    }

    public static void main(String[] args) {
        check("[1,2,3]", 2L, minMoves2(new int[]{1, 2, 3}));
        check("[1,10,2,9]", 16L, minMoves2(new int[]{1, 10, 2, 9}));
        check("overflow", 4000000000L, minMoves2(new int[]{-1000000000, 1000000000, 1000000000, -1000000000}));
        Random r = new Random(11);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -20, 20);
            long want = minMovesBrute(a);
            same("sort", want, minMovesSort(a));
            same("select " + Arrays.toString(a), want, minMoves2(a));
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
