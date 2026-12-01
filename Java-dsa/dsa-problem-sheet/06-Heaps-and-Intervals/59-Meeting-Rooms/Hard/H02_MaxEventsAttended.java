/*
 * ============================================================================
 *  HARD 02 : MAXIMUM NUMBER OF EVENTS THAT CAN BE ATTENDED    LeetCode #1353
 *  https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java H02_MaxEventsAttended.java
 * ============================================================================
 *
 *  PROBLEM
 *    Event i can be attended on ANY one day in [start, end]; at most one event per day.
 *    Maximum number of events. n, days up to 10^5.
 *      [[1,2],[2,3],[3,4]] -> 3        [[1,2],[2,3],[3,4],[1,2]] -> 4
 *
 *  HOW TO THINK ABOUT IT
 *    Day by day: among events that have STARTED and not yet ENDED, attend the one that ends
 *    SOONEST (it has the fewest remaining options — exchange argument).
 *      - sort events by start
 *      - for each day d: push end days of events starting on d into a MIN heap;
 *        discard heap tops with end < d (expired);
 *        if the heap is non-empty, attend: poll, count++.
 *    Skip empty stretches by jumping d to the next event's start when the heap is empty.
 *
 *        day 1: heap {2,2} attend one (end 2)   day 2: push 3 -> {2,3} attend end 2
 *        day 3: push 4 -> {3,4} attend 3        day 4: {4} attend -> 4 events
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Bipartite matching days <-> events (max flow) — correct, far too heavy.
 *    2. Brute force for tiny inputs: try assigning each event a day or skipping it.
 *    3. Day sweep + min heap of end days -> O((n + D) log n).
 *
 *  APPROACH 1 · TRY EVERY ASSIGNMENT (tiny inputs)       exponential
 *  APPROACH 2 · DAY SWEEP + MIN HEAP OF ENDS (best)      Time O((n + D) log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Choosing the soonest-ending available event never hurts: any schedule that uses another
 *    event that day can swap it for this one.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Assign each event to one of its days or skip it, with no day used twice; maximise."
 *    Sweep: "Walk the days. Events that have started go into a min-heap by end day; expired ones
 *            are dropped; each day attend the event that ends first."
 *
 *  EDGE CASES   many events on the same single day; long gaps between events.
 * ============================================================================
 */

import java.util.*;

public class H02_MaxEventsAttended {

    static int brute(int[][] ev) { return go(ev, 0, new HashSet<>()); }
    private static int go(int[][] ev, int i, Set<Integer> used) {
        if (i == ev.length) return 0;
        int best = go(ev, i + 1, used);                               // skip event i
        for (int d = ev[i][0]; d <= ev[i][1]; d++)
            if (used.add(d)) { best = Math.max(best, 1 + go(ev, i + 1, used)); used.remove(d); }
        return best;
    }

    static int maxEvents(int[][] events) {
        int[][] ev = events.clone();
        Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        int i = 0, n = ev.length, count = 0, day = 0;
        while (i < n || !ends.isEmpty()) {
            if (ends.isEmpty()) day = Math.max(day, ev[i][0]);         // jump over idle days
            while (i < n && ev[i][0] <= day) ends.offer(ev[i++][1]);
            while (!ends.isEmpty() && ends.peek() < day) ends.poll();  // expired
            if (!ends.isEmpty()) { ends.poll(); count++; }
            day++;
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, maxEvents(new int[][]{{1, 2}, {2, 3}, {3, 4}}));
        check("example 2", 4, maxEvents(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 2}}));
        Random r = new Random(198);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(7);
            int[][] ev = new int[n][];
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
