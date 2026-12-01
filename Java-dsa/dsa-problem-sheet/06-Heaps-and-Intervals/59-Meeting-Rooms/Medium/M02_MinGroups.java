/*
 * ============================================================================
 *  MEDIUM 02 : DIVIDE INTERVALS INTO MINIMUM NUMBER OF GROUPS   LeetCode #2406
 *  https://leetcode.com/problems/divide-intervals-into-minimum-number-of-groups/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java M02_MinGroups.java
 * ============================================================================
 *
 *  PROBLEM
 *    Split CLOSED intervals [l, r] into groups with no two intersecting intervals in a group
 *    (sharing an endpoint counts as intersecting). Minimum groups. Values ≤ 10^6, n ≤ 10^5.
 *      [[5,10],[6,8],[1,5],[2,3],[1,10]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Meeting Rooms II with CLOSED intervals: a group (room) can be reused only if its last
 *    interval ended STRICTLY before the new start (end < start).
 *    Sweep with a difference array (values are small): +1 at l, -1 at r + 1; max prefix sum.
 *
 *  APPROACH 1 · MIN HEAP OF GROUP END TIMES              Time O(n log n)
 *  APPROACH 2 · DIFFERENCE ARRAY SWEEP (best here)       Time O(n + maxValue)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Heap:  "Sorted by start, reuse the group whose last interval ended earliest if it ended before
 *            this start; else open a new group."
 *    Sweep: "Minimum groups equals the maximum number of intervals covering one point. +1 at l and
 *            −1 at r + 1 (closed intervals), prefix sums, take the max."
 *
 *  EDGE CASES   touching endpoints need different groups ([1,5] and [5,10]).
 * ============================================================================
 */

import java.util.*;

public class M02_MinGroups {

    static int brute(int[][] iv) {
        int best = 0;
        for (int[] x : iv) { int c = 0; for (int[] y : iv) if (y[0] <= x[0] && x[0] <= y[1]) c++; best = Math.max(best, c); }
        return best;
    }

    static int viaHeap(int[][] intervals) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> Integer.compare(a[0], b[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] x : iv) {
            if (!ends.isEmpty() && ends.peek() < x[0]) ends.poll();    // strictly before: closed intervals
            ends.offer(x[1]);
        }
        return ends.size();
    }

    static int minGroups(int[][] intervals) {
        int max = 0;
        for (int[] x : intervals) max = Math.max(max, x[1]);
        int[] diff = new int[max + 2];
        for (int[] x : intervals) { diff[x[0]]++; diff[x[1] + 1]--; }
        int cur = 0, best = 0;
        for (int d : diff) { cur += d; best = Math.max(best, cur); }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, minGroups(new int[][]{{5, 10}, {6, 8}, {1, 5}, {2, 3}, {1, 10}}));
        check("example 2", 1, minGroups(new int[][]{{1, 3}, {5, 6}, {8, 10}, {11, 13}}));
        Random r = new Random(195);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = 1 + r.nextInt(30); iv[i] = new int[]{a, a + r.nextInt(8)}; }
            int want = brute(iv);
            same("heap", want, viaHeap(iv));
            same("sweep", want, minGroups(iv));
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
