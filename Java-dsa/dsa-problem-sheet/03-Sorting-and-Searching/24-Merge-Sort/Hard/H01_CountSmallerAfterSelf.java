/*
 * ============================================================================
 *  HARD 01 : COUNT OF SMALLER NUMBERS AFTER SELF              LeetCode #315
 *  https://leetcode.com/problems/count-of-smaller-numbers-after-self/
 *  Stage 3 · Pattern 24 · Merge Sort
 *  Run:  java H01_CountSmallerAfterSelf.java
 * ============================================================================
 *
 *  PROBLEM
 *    counts[i] = number of elements to the RIGHT of i that are smaller than nums[i].
 *      [5,2,6,1] -> [2,1,1,0]
 *
 *  HOW TO THINK ABOUT IT
 *    It's an inversion count, but per element. Merge sort INDEXES by value. When
 *    an element from the LEFT half is placed during a merge, every right-half element
 *    already placed is smaller and was originally to its right:
 *
 *      left (sorted) [2 5]   right (sorted) [1 6]
 *      place 1 (right) -> rightTaken = 1
 *      place 2 (left)  -> counts[2's index] += 1
 *      place 5 (left)  -> counts[5's index] += 1
 *      place 6 (right) -> rightTaken = 2
 *    Repeated at every level, each element collects all smaller elements to its right.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each i scan the right side -> O(n^2).
 *    2. Merge sort on indexes, counting right elements placed before each left element.
 *    3. Mention alternatives: Fenwick tree over compressed values scanning from the
 *       right (pattern 116), or a BST with subtree sizes.
 *
 *  APPROACH 1 · BRUTE FORCE — scan right of each element   Time O(n^2)      Space O(1)
 *  APPROACH 2 · MERGE SORT ON INDEXES (best)               Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorted halves let us credit "how many smaller on the right" to a whole run of
 *    left elements with one counter, instead of comparing pairs.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each position count smaller values after it: O(n^2)."
 *    Merge: "I merge sort an array of indexes by value. While merging, I count how many
 *            right-half elements have been placed; when I place a left-half element, all of
 *            them are smaller and were to its right, so I add that count to its answer.
 *            Ties go left first so equal values aren't counted. O(n log n)."
 *
 *  EDGE CASES   duplicates (strictly smaller only); negatives; one element.
 * ============================================================================
 */

import java.util.*;

public class H01_CountSmallerAfterSelf {

    static List<Integer> countSmallerBrute(int[] a) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length; i++) { int c = 0; for (int j = i + 1; j < a.length; j++) if (a[j] < a[i]) c++; out.add(c); }
        return out;
    }

    static int[] vals, counts, idx, buf;

    static List<Integer> countSmaller(int[] nums) {
        int n = nums.length;
        vals = nums; counts = new int[n]; idx = new int[n]; buf = new int[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        sort(0, n - 1);
        List<Integer> out = new ArrayList<>();
        for (int c : counts) out.add(c);
        return out;
    }
    private static void sort(int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        sort(lo, mid);
        sort(mid + 1, hi);
        System.arraycopy(idx, lo, buf, lo, hi - lo + 1);
        int i = lo, j = mid + 1, rightTaken = 0;
        for (int k = lo; k <= hi; k++) {
            if (j > hi || (i <= mid && vals[buf[i]] <= vals[buf[j]])) {   // left first on ties
                counts[buf[i]] += rightTaken;                              // smaller right elements already placed
                idx[k] = buf[i++];
            } else { rightTaken++; idx[k] = buf[j++]; }
        }
    }

    public static void main(String[] args) {
        check("[5,2,6,1]", List.of(2, 1, 1, 0), countSmaller(new int[]{5, 2, 6, 1}));
        check("[-1]", List.of(0), countSmaller(new int[]{-1}));
        check("[-1,-1]", List.of(0, 0), countSmaller(new int[]{-1, -1}));
        Random r = new Random(6);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -5, 5);
            same(Arrays.toString(a), countSmallerBrute(a), countSmaller(a));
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
