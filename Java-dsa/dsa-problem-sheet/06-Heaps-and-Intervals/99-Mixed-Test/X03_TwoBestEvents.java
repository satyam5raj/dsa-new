/*
 * ============================================================================
 *  MIXED 03 : TWO BEST NON-OVERLAPPING EVENTS                 LeetCode #2054
 *  https://leetcode.com/problems/two-best-non-overlapping-events/
 *  Stage 6 · Mixed Test   ->  PATTERN: Sort intervals + suffix max (or heap of ended events)
 *  Run:  java X03_TwoBestEvents.java
 * ============================================================================
 *
 *  PROBLEM
 *    events[i] = [start, end, value] (inclusive). Choose at most TWO non-overlapping events
 *    (the second must start strictly after the first ends) to maximise the total value.
 *      [[1,3,2],[4,5,2],[2,4,3]] -> 4
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Pairs of intervals + "non-overlapping" -> sort, and for each event combine it with the
 *    best event that's compatible (before or after) — a prefix/suffix maximum, or a heap of
 *    events that have already ended.
 *
 *  HOW TO THINK ABOUT IT
 *    Sort by start. suffixMax[i] = best value among events i..n-1. For event e, binary search
 *    the first event starting after e.end -> candidate = e.value + suffixMax[j].
 *    Heap variant: sort by start; a min heap of (end, value) for events seen; before using
 *    event e, pop all events with end < e.start, tracking bestEnded = max value popped;
 *    candidate = e.value + bestEnded.
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n^2)
 *  APPROACH 2 · SORT + SUFFIX MAX + BINARY SEARCH        Time O(n log n)
 *  APPROACH 3 · SORT + HEAP OF ENDED EVENTS (pattern)    Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs:  "Check every pair for overlap, keep the best sum (and best single)."
 *    Suffix: "Sorted by start, the best partner after event e is the max value among events starting
 *             after e ends: suffix max + binary search."
 *    Heap:   "Sweep by start; events whose end is before the current start can pair with it, so I pop
 *             them from an end-time heap into a running best; best answer = value + that best."
 *
 *  EDGE CASES   choosing one event only; touching endpoints overlap (inclusive).
 * ============================================================================
 */

import java.util.*;

public class X03_TwoBestEvents {

    static int brute(int[][] ev) {
        int best = 0;
        for (int i = 0; i < ev.length; i++) {
            best = Math.max(best, ev[i][2]);
            for (int j = 0; j < ev.length; j++) if (ev[i][1] < ev[j][0]) best = Math.max(best, ev[i][2] + ev[j][2]);
        }
        return best;
    }

    static int viaSuffix(int[][] events) {
        int[][] ev = events.clone();
        Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        int n = ev.length;
        int[] suf = new int[n + 1];
        for (int i = n - 1; i >= 0; i--) suf[i] = Math.max(suf[i + 1], ev[i][2]);
        int best = 0;
        for (int[] e : ev) {
            int lo = 0, hi = n;                                        // first start > e.end
            while (lo < hi) { int m = (lo + hi) >>> 1; if (ev[m][0] <= e[1]) lo = m + 1; else hi = m; }
            best = Math.max(best, e[2] + suf[lo]);
        }
        return best;
    }

    static int maxTwoEvents(int[][] events) {
        int[][] ev = events.clone();
        Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        PriorityQueue<int[]> ends = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {end, value}
        int bestEnded = 0, best = 0;
        for (int[] e : ev) {
            while (!ends.isEmpty() && ends.peek()[0] < e[0]) bestEnded = Math.max(bestEnded, ends.poll()[1]);
            best = Math.max(best, e[2] + bestEnded);
            ends.offer(new int[]{e[1], e[2]});
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 4, maxTwoEvents(new int[][]{{1, 3, 2}, {4, 5, 2}, {2, 4, 3}}));
        check("example 2", 5, maxTwoEvents(new int[][]{{1, 3, 2}, {4, 5, 2}, {1, 5, 5}}));
        check("example 3", 8, maxTwoEvents(new int[][]{{1, 5, 3}, {1, 5, 1}, {6, 6, 5}}));
        Random r = new Random(227);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(10);
            int[][] ev = new int[n][];
            for (int i = 0; i < n; i++) { int a = 1 + r.nextInt(20); ev[i] = new int[]{a, a + r.nextInt(6), 1 + r.nextInt(10)}; }
            int want = brute(ev);
            same("suffix", want, viaSuffix(ev));
            same("heap", want, maxTwoEvents(ev));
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
