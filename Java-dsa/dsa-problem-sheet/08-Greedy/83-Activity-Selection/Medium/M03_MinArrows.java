/*
 * ============================================================================
 *  MEDIUM 03 : MINIMUM NUMBER OF ARROWS TO BURST BALLOONS  (revisited)   LeetCode #452
 *  https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java M03_MinArrows.java
 *  Full write-up (endpoint subsets vs greedy): 06-Heaps-and-Intervals/58-Overlapping-Intervals/Medium/M02_MinArrows.java
 * ============================================================================
 *
 *  WHY IT'S ACTIVITY SELECTION (the duality)
 *    Minimum number of POINTS piercing all intervals = maximum number of pairwise DISJOINT intervals.
 *    The greedy that shoots at each uncovered balloon's end picks exactly the activity-selection set
 *    (closed intervals): one arrow per selected balloon, and no two selected balloons can share an
 *    arrow. This file computes both quantities and checks they match.
 *
 *  APPROACH 1 · MAX DISJOINT (activity selection, strict)    Time O(n log n)
 *  APPROACH 2 · SHOOT AT EACH UNCOVERED END                  Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Disjoint balloons need different arrows, so arrows ≥ max disjoint set; shooting at the end of each
 *     greedy-chosen balloon achieves exactly that many, so they're equal."
 * ============================================================================
 */

import java.util.*;

public class M03_MinArrows {

    static int maxDisjoint(int[][] p) {
        int[][] a = p.clone(); Arrays.sort(a, (x, y) -> Integer.compare(x[1], y[1]));
        int c = 0; long end = Long.MIN_VALUE;
        for (int[] x : a) if (x[0] > end) { c++; end = x[1]; }
        return c;
    }

    static int findMinArrowShots(int[][] points) {
        int[][] p = points.clone(); Arrays.sort(p, (a, b) -> Integer.compare(a[1], b[1]));
        int arrows = 0; long x = Long.MIN_VALUE;
        for (int[] b : p) if (b[0] > x) { arrows++; x = b[1]; }
        return arrows;
    }

    public static void main(String[] args) {
        check("example 1", 2, findMinArrowShots(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}));
        check("example 2", 4, findMinArrowShots(new int[][]{{1, 2}, {3, 4}, {5, 6}, {7, 8}}));
        Random r = new Random(373);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(25); p[i] = new int[]{a, a + r.nextInt(6)}; }
            same("arrows == max disjoint", maxDisjoint(p), findMinArrowShots(p));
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
