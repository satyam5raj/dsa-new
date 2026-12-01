/*
 * ============================================================================
 *  MEDIUM 03 : CREATE SORTED ARRAY THROUGH INSTRUCTIONS       LeetCode #1649
 *  https://leetcode.com/problems/create-sorted-array-through-instructions/
 *  Stage 10 · Pattern 116 · Fenwick Tree
 *  Run:  java M03_CreateSortedArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Insert instructions[i] one by one into a sorted container. Cost of an insertion = min(#elements strictly
 *    less, #elements strictly greater). Total cost mod 1e9+7. n <= 10^5, values <= 10^5.
 *      [1,5,6,2] -> 1      [1,2,3,6,5,4] -> 3      [1,3,3,3,2,4,2,1,2] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Fenwick tree of counts by value: less = prefix(v − 1), greater = inserted − prefix(v). Add the min,
 *    then add v. (Insertion into an ArrayList with binary search is O(n) per insert — O(n^2) total.)
 *
 *  APPROACH 1 · SORTED LIST + BINARY SEARCH + INSERT     Time O(n^2) (shifting)
 *  APPROACH 2 · FENWICK OVER VALUES (best)               Time O(n log V)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I only need counts below and above each new value, not the actual sorted order. A Fenwick tree over
 *     values gives 'how many inserted so far are <= x' in log time."
 *
 *  EDGE CASES   equal values count as neither less nor greater.
 * ============================================================================
 */

import java.util.*;

public class M03_CreateSortedArray {

    static final int MOD = 1_000_000_007;

    static int sortedList(int[] ins) {
        List<Integer> l = new ArrayList<>(); long cost = 0;
        for (int v : ins) {
            int lo = lower(l, v), hi = lower(l, v + 1);
            cost += Math.min(lo, l.size() - hi);
            l.add(lo, v);
        }
        return (int) (cost % MOD);
    }
    private static int lower(List<Integer> l, int v) { int lo = 0, hi = l.size(); while (lo < hi) { int m = (lo + hi) >>> 1; if (l.get(m) < v) lo = m + 1; else hi = m; } return lo; }

    static int createSortedArray(int[] instructions) {
        int max = 0; for (int v : instructions) max = Math.max(max, v);
        int[] bit = new int[max + 1]; long cost = 0;
        for (int i = 0; i < instructions.length; i++) {
            int v = instructions[i], less = 0, notGreater = 0;
            for (int j = v - 1; j > 0; j -= j & -j) less += bit[j];
            for (int j = v; j > 0; j -= j & -j) notGreater += bit[j];
            cost += Math.min(less, i - notGreater);
            for (int j = v; j <= max; j += j & -j) bit[j]++;
        }
        return (int) (cost % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 1, createSortedArray(new int[]{1, 5, 6, 2}));
        check("example 2", 3, createSortedArray(new int[]{1, 2, 3, 6, 5, 4}));
        check("example 3", 4, createSortedArray(new int[]{1, 3, 3, 3, 2, 4, 2, 1, 2}));
        Random r = new Random(612);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(30), 1, 15); same("random", sortedList(a), createSortedArray(a)); }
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
