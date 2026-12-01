/*
 * ============================================================================
 *  EASY 02 : SEARCH INSERT POSITION                           LeetCode #35
 *  https://leetcode.com/problems/search-insert-position/
 *  Stage 2 · Pattern 20 · Binary Search
 *  Run:  java E02_SearchInsertPosition.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted distinct nums. Return target's index if present, else where it would
 *    be inserted to keep the order.
 *      [1,3,5,6], 5 -> 2      2 -> 1      7 -> 4      0 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Both cases are the same question: the FIRST index i with nums[i] >= target
 *    (the "lower bound"). Mark each index good/bad:
 *
 *      nums       1  3  5  6      target 2
 *      >= 2?      F  T  T  T      first T = index 1
 *
 *    The answer can be n (target bigger than everything), so search in [0, n].
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Linear: first index with nums[i] >= target -> O(n).
 *    2. Lower-bound binary search with hi = n -> O(log n).
 *
 *  APPROACH 1 · BRUTE FORCE — linear scan                 Time O(n)      Space O(1)
 *  APPROACH 2 · LOWER BOUND (best)                        Time O(log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The predicate nums[i] >= target is false…false true…true, so the first true is
 *    found by halving.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Linear: "Walk until the first element >= target; that index is the answer."
 *    Binary: "That's the lower bound. With lo = 0, hi = n: if nums[mid] >= target the answer
 *             is mid or to its left, so hi = mid; otherwise lo = mid + 1. When they meet, lo
 *             is the insert position. O(log n)."
 *
 *  EDGE CASES   insert at 0; insert at n; exact match.
 * ============================================================================
 */

import java.util.*;

public class E02_SearchInsertPosition {

    static int searchInsertLinear(int[] a, int t) {
        int i = 0;
        while (i < a.length && a[i] < t) i++;
        return i;
    }

    static int searchInsert(int[] a, int t) {
        int lo = 0, hi = a.length;                     // answer in [0, n]
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= t) hi = mid;                  // mid could be the answer
            else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("5", 2, searchInsert(new int[]{1, 3, 5, 6}, 5));
        check("2", 1, searchInsert(new int[]{1, 3, 5, 6}, 2));
        check("7", 4, searchInsert(new int[]{1, 3, 5, 6}, 7));
        check("0", 0, searchInsert(new int[]{1, 3, 5, 6}, 0));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = new TreeSet<>(Arrays.stream(randArray(r, 1 + r.nextInt(12), -20, 20)).boxed().toList()).stream().mapToInt(Integer::intValue).toArray();
            int target = r.nextInt(45) - 22;
            same(Arrays.toString(a) + " t=" + target, searchInsertLinear(a, target), searchInsert(a, target));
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
