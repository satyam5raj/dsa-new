/*
 * ============================================================================
 *  MIXED 05 : MAKE ARRAY EMPTY                                LeetCode #2659
 *  https://leetcode.com/problems/make-array-empty/
 *  Stage 10 · Mixed Test   ->  PATTERN: Fenwick tree over positions
 *  Run:  java X05_MakeArrayEmpty.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct numbers (n <= 10^5). Repeat until empty: if the first element is the minimum, remove it;
 *    otherwise move it to the end. Count operations.
 *      [3,4,-1] -> 5      [1,2,4,3] -> 5      [1,2,3] -> 3
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Elements are removed in sorted order; between removals the "cursor" rotates forward past the elements
 *    still present. Operations to reach the next minimum at position q from the cursor at p = number of
 *    PRESENT elements in the circular range (p, q] — a range count under deletions -> Fenwick tree over
 *    original positions (1 = present).
 *
 *  APPROACH 1 · SIMULATE WITH A DEQUE                    Time O(n^2)
 *  APPROACH 2 · SORTED ORDER + FENWICK COUNT OF PRESENT ELEMENTS (pattern)   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The removal order is the sorted order. To get from the last removed position to the next minimum, every
 *     element still present in between is rotated once, plus one removal. A Fenwick tree over positions
 *     counts the present ones in that (possibly wrapping) range."
 *
 *  EDGE CASES   already sorted -> n; answer up to ~n^2/2 -> long.
 * ============================================================================
 */

import java.util.*;

public class X05_MakeArrayEmpty {

    static long simulate(int[] a) {
        Deque<Integer> dq = new ArrayDeque<>(); for (int x : a) dq.add(x);
        TreeSet<Integer> rem = new TreeSet<>(); for (int x : a) rem.add(x);
        long ops = 0;
        while (!dq.isEmpty()) { ops++; int x = dq.poll(); if (x == rem.first()) rem.pollFirst(); else dq.add(x); }
        return ops;
    }

    static long countOperationsToEmptyArray(int[] nums) {
        int n = nums.length; Integer[] idx = new Integer[n]; for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, Comparator.comparingInt(i -> nums[i]));
        int[] bit = new int[n + 1];
        for (int i = 1; i <= n; i++) { bit[i]++; int j = i + (i & -i); if (j <= n) bit[j] += bit[i]; }   // all present
        long ops = 0; int cursor = 0;                                          // positions < cursor already passed this round
        for (int k = 0; k < n; k++) {
            int q = idx[k];
            if (q >= cursor) ops += count(bit, cursor, q);                   // present in [cursor, q]
            else ops += count(bit, cursor, n - 1) + count(bit, 0, q);        // wrap around
            for (int i = q + 1; i <= n; i += i & -i) bit[i]--;              // remove
            cursor = q;
        }
        return ops;
    }
    private static int prefix(int[] bit, int i) { int s = 0; for (; i > 0; i -= i & -i) s += bit[i]; return s; }
    private static int count(int[] bit, int l, int r) { return l > r ? 0 : prefix(bit, r + 1) - prefix(bit, l); }

    public static void main(String[] args) {
        check("example 1", 5L, countOperationsToEmptyArray(new int[]{3, 4, -1}));
        check("example 2", 5L, countOperationsToEmptyArray(new int[]{1, 2, 4, 3}));
        check("example 3", 3L, countOperationsToEmptyArray(new int[]{1, 2, 3}));
        Random r = new Random(679);
        for (int t = 0; t < 400; t++) { int[] a = r.ints(1 + r.nextInt(12), -20, 20).distinct().toArray(); same("random", simulate(a), countOperationsToEmptyArray(a)); }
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
