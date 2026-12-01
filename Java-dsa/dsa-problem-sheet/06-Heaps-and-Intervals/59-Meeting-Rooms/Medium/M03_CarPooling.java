/*
 * ============================================================================
 *  MEDIUM 03 : CAR POOLING  (revisited as meeting rooms)      LeetCode #1094
 *  https://leetcode.com/problems/car-pooling/
 *  Stage 6 · Pattern 59 · Meeting Rooms
 *  Run:  java M03_CarPooling.java
 *  Full write-up (difference array): 01-Foundations/08-Difference-Array/Medium/M02_CarPooling.java
 * ============================================================================
 *
 *  WHY IT'S A MEETING-ROOMS PROBLEM
 *    Trips [passengers, from, to) are meetings with a WEIGHT; seats are the "rooms". Sorted by
 *    pickup, a min heap of (dropoff, passengers) lets us release everyone dropped off by the
 *    current pickup point before adding the new group; overload means false.
 *      [[2,1,5],[3,3,7]], capacity 4 -> false     capacity 5 -> true
 *
 *  APPROACH 1 · DIFFERENCE ARRAY (full write-up)         Time O(n + maxLocation)
 *  APPROACH 2 · SORT BY PICKUP + MIN HEAP OF DROP-OFFS   Time O(n log n), any coordinate range
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Process trips by pickup location. Before boarding a group, unload every group whose drop-off
 *     is at or before this point (min-heap by drop-off). If the load exceeds capacity, fail."
 * ============================================================================
 */

import java.util.*;

public class M03_CarPooling {

    static boolean viaDiff(int[][] trips, int capacity) {
        int[] d = new int[1002];
        for (int[] t : trips) { d[t[1]] += t[0]; d[t[2]] -= t[0]; }
        int cur = 0; for (int x : d) { cur += x; if (cur > capacity) return false; }
        return true;
    }

    static boolean carPooling(int[][] trips, int capacity) {
        int[][] t = trips.clone();
        Arrays.sort(t, (a, b) -> Integer.compare(a[1], b[1]));
        PriorityQueue<int[]> onboard = new PriorityQueue<>((a, b) -> a[2] - b[2]);
        int load = 0;
        for (int[] trip : t) {
            while (!onboard.isEmpty() && onboard.peek()[2] <= trip[1]) load -= onboard.poll()[0];
            load += trip[0];
            if (load > capacity) return false;
            onboard.offer(trip);
        }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", false, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4));
        check("example 2", true, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5));
        Random r = new Random(196);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[][] trips = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(30); trips[i] = new int[]{1 + r.nextInt(5), a, a + 1 + r.nextInt(10)}; }
            int cap = 1 + r.nextInt(15);
            same("random", viaDiff(trips, cap), carPooling(trips, cap));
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
