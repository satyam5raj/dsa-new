/*
 * ============================================================================
 *  HARD 01 : MEETING ROOMS III                                LeetCode #2402
 *  https://leetcode.com/problems/meeting-rooms-iii/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java H01_MeetingRoomsIII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Rooms 0..n-1. Meetings [start, end) with unique starts, processed by start time:
 *      - use the free room with the LOWEST number;
 *      - if none is free, delay the meeting until the earliest room frees (same duration);
 *        if several free at that moment, the lowest number.
 *    Return the room that held the most meetings (lowest number on ties).
 *      n 2, [[0,10],[1,5],[2,7],[3,4]] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Two heaps, like Process Tasks Using Servers:
 *      free = min heap of room numbers
 *      busy = min heap of (freeTime, room)
 *    For meeting [s, e):
 *      release every busy room with freeTime <= s into free;
 *      if free non-empty -> room = free.poll(), busy (e, room)
 *      else -> (t, room) = busy.poll(); delayed meeting ends at t + (e - s); busy (that, room)
 *    Times can exceed int when delays accumulate -> long.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. For each meeting scan all rooms for the lowest free one / the earliest finishing one ->
 *       O(m · n).
 *    2. Two heaps -> O(m log n).
 *
 *  APPROACH 1 · SCAN ALL ROOMS PER MEETING               Time O(m · n)
 *  APPROACH 2 · FREE-ROOM HEAP + BUSY HEAP (best)        Time O(m log n + m log m)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "For every meeting, check each room's free time; choose the lowest free room, or the room
 *           that frees first (lowest number on ties) and delay."
 *    Heaps:"Free rooms by number; busy rooms by (end time, number). Release finished rooms first,
 *           then either take the lowest free room or the earliest-finishing busy room with a delay."
 *
 *  EDGE CASES   several rooms freeing at the same time (number order); long overflow of times.
 * ============================================================================
 */

import java.util.*;

public class H01_MeetingRoomsIII {

    static int viaScan(int n, int[][] meetings) {
        int[][] m = meetings.clone();
        Arrays.sort(m, (a, b) -> a[0] - b[0]);
        long[] freeAt = new long[n];
        int[] count = new int[n];
        for (int[] x : m) {
            int room = -1;
            for (int i = 0; i < n; i++) if (freeAt[i] <= x[0]) { room = i; break; }
            if (room >= 0) freeAt[room] = x[1];
            else {
                room = 0;
                for (int i = 1; i < n; i++) if (freeAt[i] < freeAt[room]) room = i;
                freeAt[room] += x[1] - x[0];
            }
            count[room]++;
        }
        int best = 0;
        for (int i = 1; i < n; i++) if (count[i] > count[best]) best = i;
        return best;
    }

    static int mostBooked(int n, int[][] meetings) {
        int[][] m = meetings.clone();
        Arrays.sort(m, (a, b) -> a[0] - b[0]);
        PriorityQueue<Integer> free = new PriorityQueue<>();
        for (int i = 0; i < n; i++) free.offer(i);
        PriorityQueue<long[]> busy = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
        int[] count = new int[n];
        for (int[] x : m) {
            while (!busy.isEmpty() && busy.peek()[0] <= x[0]) free.offer((int) busy.poll()[1]);
            if (!free.isEmpty()) {
                int room = free.poll();
                busy.offer(new long[]{x[1], room});
                count[room]++;
            } else {
                long[] b = busy.poll();                                   // earliest to free (lowest number on ties)
                busy.offer(new long[]{b[0] + (x[1] - x[0]), b[1]});
                count[(int) b[1]]++;
            }
        }
        int best = 0;
        for (int i = 1; i < n; i++) if (count[i] > count[best]) best = i;
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 0, mostBooked(2, new int[][]{{0, 10}, {1, 5}, {2, 7}, {3, 4}}));
        check("example 2", 1, mostBooked(3, new int[][]{{1, 20}, {2, 10}, {3, 5}, {4, 9}, {6, 8}}));
        Random r = new Random(197);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(4), k = 1 + r.nextInt(12);
            int[] starts = r.ints(k, 0, 40).distinct().toArray();
            int[][] m = new int[starts.length][];
            for (int i = 0; i < starts.length; i++) m[i] = new int[]{starts[i], starts[i] + 1 + r.nextInt(10)};
            same("random", viaScan(n, m), mostBooked(n, m));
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
