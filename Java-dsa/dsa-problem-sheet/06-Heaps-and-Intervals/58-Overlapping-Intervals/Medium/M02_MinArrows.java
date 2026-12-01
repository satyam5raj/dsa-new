/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM NUMBER OF ARROWS TO BURST BALLOONS     LeetCode #452
 *  https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java M02_MinArrows.java
 * ============================================================================
 *
 *  PROBLEM
 *    Balloons are closed intervals [xstart, xend] on the x-axis. A vertical arrow at x bursts
 *    every balloon containing x. Minimum arrows to burst all. Coordinates are full ints.
 *      [[10,16],[2,8],[1,6],[7,12]] -> 2   (arrows at 6 and 11)
 *
 *  HOW TO THINK ABOUT IT
 *    Sort by END. The balloon that ends first must be hit by some arrow at or before its end;
 *    shooting exactly AT its end hits it and as many later balloons as possible. Every
 *    balloon starting <= that x is burst too; the first one starting after x needs a new
 *    arrow at its own end.
 *        by end: [1,6] [2,8] [7,12] [10,16]: arrow at 6 bursts [1,6],[2,8]; [7,12] starts 7 > 6
 *        -> arrow at 12 bursts [7,12],[10,16] -> 2
 *    (Same as LC 435 with CLOSED intervals: touching balloons share an arrow.)
 *    Compare with Integer.compare — a[1] - b[1] overflows for ±2^31 values.
 *
 *  APPROACH 1 · TRY ARROWS ONLY AT BALLOON ENDS, GREEDY-FREE SEARCH (tiny n)   exponential
 *  APPROACH 2 · SORT BY END, SHOOT AT EACH UNCOVERED END (best)                 Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Some optimal solution uses only balloon endpoints as arrow positions; try subsets of
 *             endpoints and keep the smallest that hits everything."
 *    Greedy: "Sort by end; shoot at the first balloon's end; skip all balloons that start at or
 *             before that point; repeat from the next one."
 *
 *  EDGE CASES   one balloon; full int range (overflow in comparators); identical balloons.
 * ============================================================================
 */

import java.util.*;

public class M02_MinArrows {

    static int brute(int[][] p) {
        TreeSet<Integer> ends = new TreeSet<>(); for (int[] b : p) ends.add(b[1]);
        Integer[] xs = ends.toArray(new Integer[0]);
        int m = xs.length, best = Integer.MAX_VALUE;
        for (int mask = 1; mask < (1 << m); mask++) {
            if (Integer.bitCount(mask) >= best) continue;
            boolean all = true;
            for (int[] b : p) {
                boolean hit = false;
                for (int i = 0; i < m && !hit; i++) if ((mask >> i & 1) == 1 && b[0] <= xs[i] && xs[i] <= b[1]) hit = true;
                if (!hit) { all = false; break; }
            }
            if (all) best = Integer.bitCount(mask);
        }
        return best;
    }

    static int findMinArrowShots(int[][] points) {
        int[][] p = points.clone();
        Arrays.sort(p, (a, b) -> Integer.compare(a[1], b[1]));
        int arrows = 1;
        long x = p[0][1];
        for (int[] b : p) if (b[0] > x) { arrows++; x = b[1]; }
        return arrows;
    }

    public static void main(String[] args) {
        check("example 1", 2, findMinArrowShots(new int[][]{{10, 16}, {2, 8}, {1, 6}, {7, 12}}));
        check("example 2", 4, findMinArrowShots(new int[][]{{1, 2}, {3, 4}, {5, 6}, {7, 8}}));
        check("example 3", 2, findMinArrowShots(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}}));
        check("overflow", 2, findMinArrowShots(new int[][]{{-2147483646, -2147483645}, {2147483646, 2147483647}}));
        Random r = new Random(186);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9);
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(20); p[i] = new int[]{a, a + r.nextInt(6)}; }
            same("random", brute(p), findMinArrowShots(p));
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
