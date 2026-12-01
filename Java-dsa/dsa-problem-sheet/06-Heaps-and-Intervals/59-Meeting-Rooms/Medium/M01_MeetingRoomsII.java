/*
 * ============================================================================
 *  MEDIUM 01 : MEETING ROOMS II                               LeetCode #253 (premium)
 *  https://leetcode.com/problems/meeting-rooms-ii/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java M01_MeetingRoomsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum number of rooms so all meetings [start, end) can happen.
 *      [[0,30],[5,10],[15,20]] -> 2        [[7,10],[2,4]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Rooms needed = maximum number of meetings running at the same moment.
 *    Heap: sort by start; a min heap holds the end times of rooms in use. For each meeting,
 *    if the earliest-ending room is free (end <= start), reuse it (poll); push this end.
 *    Two arrays: sort starts and ends separately; walk starts; each start before the current
 *    end needs a new room, otherwise one room was released (advance the end pointer).
 *
 *        starts 0 5 15, ends 10 20 30
 *        0 < 10 rooms 1; 5 < 10 rooms 2; 15 >= 10 -> reuse (end ptr -> 20) rooms stay 2
 *
 *  APPROACH 1 · COUNT MEETINGS ACTIVE AT EACH START       Time O(n^2)
 *  APPROACH 2 · SORT + MIN HEAP OF END TIMES (pattern)    Time O(n log n)  Space O(n)
 *  APPROACH 3 · SORTED STARTS / ENDS TWO POINTERS         Time O(n log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Count: "The peak occurs at some start; count meetings covering each start."
 *    Heap:  "Process by start time; the heap's top is the room that frees first; reuse it if it's
 *            free, otherwise open a room. The heap size is the answer."
 *    Ptrs:  "Sweep starts and ends in sorted order; a start before the next end opens a room,
 *            otherwise a room is freed first."
 *
 *  EDGE CASES   back-to-back meetings share a room (end == start).
 * ============================================================================
 */

import java.util.*;

public class M01_MeetingRoomsII {

    static int countAtStarts(int[][] m) {
        int best = 0;
        for (int[] x : m) { int c = 0; for (int[] y : m) if (y[0] <= x[0] && x[0] < y[1]) c++; best = Math.max(best, c); }
        return best;
    }

    static int minMeetingRooms(int[][] intervals) {
        int[][] m = intervals.clone();
        Arrays.sort(m, (a, b) -> Integer.compare(a[0], b[0]));
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] x : m) {
            if (!ends.isEmpty() && ends.peek() <= x[0]) ends.poll();
            ends.offer(x[1]);
        }
        return ends.size();
    }

    static int twoPointers(int[][] m) {
        int n = m.length;
        int[] s = new int[n], e = new int[n];
        for (int i = 0; i < n; i++) { s[i] = m[i][0]; e[i] = m[i][1]; }
        Arrays.sort(s); Arrays.sort(e);
        int rooms = 0, best = 0;
        for (int i = 0, j = 0; i < n; i++) {
            if (s[i] < e[j]) rooms++; else j++;                        // reuse: one meeting ended
            best = Math.max(best, rooms);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 2, minMeetingRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}));
        check("example 2", 1, minMeetingRooms(new int[][]{{7, 10}, {2, 4}}));
        Random r = new Random(194);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(15);
            int[][] m = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(30); m[i] = new int[]{a, a + 1 + r.nextInt(8)}; }
            int want = countAtStarts(m);
            same("heap", want, minMeetingRooms(m));
            same("two pointers", want, twoPointers(m));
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
