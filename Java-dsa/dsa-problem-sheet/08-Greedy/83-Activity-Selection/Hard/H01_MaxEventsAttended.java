/*
 * ============================================================================
 *  HARD 01 : MAXIMUM NUMBER OF EVENTS THAT CAN BE ATTENDED  (revisited)   LeetCode #1353
 *  https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/
 *  Stage 8 · Pattern 83 · Activity Selection
 *  Run:  java H01_MaxEventsAttended.java
 *  Full write-up (brute + day sweep): 06-Heaps-and-Intervals/59-Meeting-Rooms/Hard/H02_MaxEventsAttended.java
 * ============================================================================
 *
 *  WHY IT'S THE "HARD / RECOGNISE IT" ONE
 *    It LOOKS like activity selection, but attending an event takes ONE DAY inside [start, end], not the
 *    whole interval. Plain "sort by end, take if no overlap" undercounts: [[1,2],[1,2]] -> activity
 *    selection keeps 1, but you can attend both (day 1 and day 2).
 *    The right greedy keeps the activity-selection spirit ("earliest deadline first") at the level of
 *    DAYS: each day, attend the available event ending soonest (min-heap of end days).
 *
 *  APPROACH 1 · ACTIVITY SELECTION ON INTERVALS (wrong here, shown)
 *  APPROACH 2 · DAY SWEEP + MIN-HEAP OF END DAYS          Time O((n + D) log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each event only needs one day, so instead of choosing non-overlapping intervals I assign days:
 *     every day attend the open event with the earliest deadline."
 * ============================================================================
 */

import java.util.*;

public class H01_MaxEventsAttended {

    static int wrongActivitySelection(int[][] ev) {
        int[][] a = ev.clone(); Arrays.sort(a, (x, y) -> x[1] - y[1]);
        int c = 0; long end = Long.MIN_VALUE; for (int[] x : a) if (x[0] > end) { c++; end = x[1]; } return c;
    }

    static int brute(int[][] ev) { return go(ev, 0, new HashSet<>()); }
    private static int go(int[][] ev, int i, Set<Integer> used) {
        if (i == ev.length) return 0;
        int best = go(ev, i + 1, used);
        for (int d = ev[i][0]; d <= ev[i][1]; d++) if (used.add(d)) { best = Math.max(best, 1 + go(ev, i + 1, used)); used.remove(d); }
        return best;
    }

    static int maxEvents(int[][] events) {
        int[][] ev = events.clone(); Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        int i = 0, n = ev.length, count = 0, day = 0;
        while (i < n || !ends.isEmpty()) {
            if (ends.isEmpty()) day = Math.max(day, ev[i][0]);
            while (i < n && ev[i][0] <= day) ends.offer(ev[i++][1]);
            while (!ends.isEmpty() && ends.peek() < day) ends.poll();
            if (!ends.isEmpty()) { ends.poll(); count++; }
            day++;
        }
        return count;
    }

    public static void main(String[] args) {
        int[][] trap = {{1, 2}, {1, 2}};
        check("activity selection undercounts", 1, wrongActivitySelection(trap));
        check("day sweep", 2, maxEvents(trap));
        check("example 1", 3, maxEvents(new int[][]{{1, 2}, {2, 3}, {3, 4}}));
        Random r = new Random(374);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7); int[][] ev = new int[n][];
            for (int i = 0; i < n; i++) { int a = 1 + r.nextInt(8); ev[i] = new int[]{a, a + r.nextInt(3)}; }
            same("random", brute(ev), maxEvents(ev));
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
