/*
 * ============================================================================
 *  MEDIUM 01 : MEETING ROOMS II  (revisited as a sweep)       LeetCode #253 (premium)
 *  https://leetcode.com/problems/meeting-rooms-ii/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java M01_MeetingRoomsII.java
 *  Full write-up (min-heap of end times, two sorted arrays): 06-Heaps-and-Intervals/59-Meeting-Rooms/Medium/M01_MeetingRoomsII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Minimum rooms = maximum number of meetings in progress at once = peak of the sweep counter.
 *    Meetings [s, e) are half-open: a meeting ending at 10 frees its room for one starting at 10, so on
 *    ties process END (−1) before START (+1).
 *      [[0,30],[5,10],[15,20]] -> 2        [[7,10],[2,4]] -> 1
 *
 *  APPROACH 1 · COUNT OVERLAPS AT EVERY START TIME       Time O(n^2)
 *  APPROACH 2 · SORTED EVENTS, ENDS FIRST ON TIES        Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The rooms needed is the peak concurrency. I sweep +1 at starts, −1 at ends, with ends first when times
 *     coincide, and track the maximum."
 * ============================================================================
 */

import java.util.*;

public class M01_MeetingRoomsII {

    static int brute(int[][] m) { int best = 0; for (int[] a : m) { int c = 0; for (int[] b : m) if (b[0] <= a[0] && a[0] < b[1]) c++; best = Math.max(best, c); } return best; }

    static int minMeetingRooms(int[][] intervals) {
        List<int[]> ev = new ArrayList<>();
        for (int[] in : intervals) { ev.add(new int[]{in[0], 1}); ev.add(new int[]{in[1], -1}); }
        ev.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        int cur = 0, best = 0;
        for (int[] e : ev) { cur += e[1]; best = Math.max(best, cur); }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 2, minMeetingRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}));
        check("example 2", 1, minMeetingRooms(new int[][]{{7, 10}, {2, 4}}));
        check("touching", 1, minMeetingRooms(new int[][]{{1, 5}, {5, 10}}));
        Random r = new Random(636);
        for (int t = 0; t < 400; t++) { int n = 1 + r.nextInt(10); int[][] m = new int[n][]; for (int i = 0; i < n; i++) { int s = r.nextInt(30); m[i] = new int[]{s, s + 1 + r.nextInt(10)}; } same("random", brute(m), minMeetingRooms(m)); }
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
