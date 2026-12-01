/*
 * ============================================================================
 *  MEDIUM 01 : NON-OVERLAPPING INTERVALS  (revisited as activity selection)   LeetCode #435
 *  https://leetcode.com/problems/non-overlapping-intervals/
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java M01_NonOverlappingIntervals.java
 *  Full write-up (subsets, DP, greedy): 06-Heaps-and-Intervals/58-Overlapping-Intervals/Medium/M01_NonOverlappingIntervals.java
 * ============================================================================
 *
 *  WHY IT'S ACTIVITY SELECTION
 *    Minimum removals = n - (maximum non-overlapping set). Half-open: [1,2] and [2,3] are fine.
 *    A common WRONG greedy is "sort by start, keep the first": it can keep a long interval that blocks
 *    many short ones. This file shows the sort-by-start counterexample and the correct sort-by-end.
 *
 *  APPROACH 1 · SORT BY START (wrong greedy, shown)       fails on [[1,10],[2,3],[4,5]]
 *  APPROACH 2 · SORT BY END (correct)                     Time O(n log n)
 *  (Sort by start can be repaired: on overlap keep the interval with the SMALLER end — equivalent.)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Keep the maximum compatible set via earliest end; the answer is n minus that."
 * ============================================================================
 */

import java.util.*;

public class M01_NonOverlappingIntervals {

    static int wrongByStart(int[][] iv) {
        int[][] a = iv.clone(); Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        int kept = 0; long end = Long.MIN_VALUE;
        for (int[] x : a) if (x[0] >= end) { kept++; end = x[1]; }
        return iv.length - kept;
    }

    static int repairedByStart(int[][] iv) {
        int[][] a = iv.clone(); Arrays.sort(a, (x, y) -> Integer.compare(x[0], y[0]));
        int removed = 0; long end = Long.MIN_VALUE;
        for (int[] x : a) { if (x[0] >= end) end = x[1]; else { removed++; end = Math.min(end, x[1]); } }
        return removed;
    }

    static int eraseOverlapIntervals(int[][] intervals) {
        int[][] a = intervals.clone(); Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));
        int kept = 0; long end = Long.MIN_VALUE;
        for (int[] x : a) if (x[0] >= end) { kept++; end = x[1]; }
        return a.length - kept;
    }

    public static void main(String[] args) {
        check("example 1", 1, eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}));
        int[][] trap = {{1, 10}, {2, 3}, {4, 5}};
        check("by-end on trap", 1, eraseOverlapIntervals(trap));
        check("by-start (wrong) on trap", 2, wrongByStart(trap));
        Random r = new Random(371);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(20) - 5; iv[i] = new int[]{a, a + 1 + r.nextInt(6)}; }
            same("repaired by-start", eraseOverlapIntervals(iv), repairedByStart(iv));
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
