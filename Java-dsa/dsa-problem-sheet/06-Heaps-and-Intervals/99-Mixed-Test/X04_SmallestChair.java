/*
 * ============================================================================
 *  MIXED 04 : THE NUMBER OF THE SMALLEST UNOCCUPIED CHAIR     LeetCode #1942
 *  https://leetcode.com/problems/the-number-of-the-smallest-unoccupied-chair/
 *  Stage 6 · Mixed Test   ->  PATTERN: Meeting-rooms style heaps (free chairs + busy chairs)
 *  Run:  java X04_SmallestChair.java
 * ============================================================================
 *
 *  PROBLEM
 *    times[i] = [arrival, leaving] of friend i (distinct arrivals). Each arriving friend takes
 *    the smallest-numbered free chair; a chair freed at time t is usable by someone arriving
 *    at t. Which chair does friend targetFriend get?
 *      [[1,4],[2,3],[4,6]], target 1 -> 1
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Smallest free resource" + "resources released at times" = Meeting Rooms III: a min heap of
 *    free chair numbers and a min heap of (leaveTime, chair).
 *
 *  HOW TO THINK ABOUT IT
 *    Process friends by arrival. Before seating friend i, release every chair whose leave time
 *    <= arrival into the free heap. Seat: free heap non-empty ? poll : next new chair number.
 *    Stop when the target is seated.
 *
 *  APPROACH 1 · ARRAY OF CHAIR FREE-TIMES, SCAN FOR THE FIRST FREE   Time O(n^2)
 *  APPROACH 2 · FREE HEAP + BUSY HEAP (pattern)                       Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Keep when each chair becomes free; for each arrival take the lowest chair already free."
 *    Heaps: "Sort arrivals. Busy chairs sit in a heap by leave time; release those leaving by now
 *            into a heap of free chair numbers; take its smallest, or open a new chair."
 *
 *  EDGE CASES   leaving at exactly the next arrival frees the chair; target arrives first -> 0.
 * ============================================================================
 */

import java.util.*;

public class X04_SmallestChair {

    static int brute(int[][] times, int target) {
        Integer[] order = new Integer[times.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> times[a][0] - times[b][0]);
        int[] freeAt = new int[times.length];
        for (int f : order) {
            int c = 0; while (freeAt[c] > times[f][0]) c++;
            freeAt[c] = times[f][1];
            if (f == target) return c;
        }
        return -1;
    }

    static int smallestChair(int[][] times, int targetFriend) {
        Integer[] order = new Integer[times.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> times[a][0] - times[b][0]);
        PriorityQueue<Integer> free = new PriorityQueue<>();
        PriorityQueue<int[]> busy = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {leave, chair}
        int next = 0;
        for (int f : order) {
            while (!busy.isEmpty() && busy.peek()[0] <= times[f][0]) free.offer(busy.poll()[1]);
            int chair = free.isEmpty() ? next++ : free.poll();
            if (f == targetFriend) return chair;
            busy.offer(new int[]{times[f][1], chair});
        }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 1, smallestChair(new int[][]{{1, 4}, {2, 3}, {4, 6}}, 1));
        check("example 2", 2, smallestChair(new int[][]{{3, 10}, {1, 5}, {2, 6}}, 0));
        Random r = new Random(228);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12);
            int[] arr = r.ints(n * 3, 1, 50).distinct().limit(n).toArray();
            int[][] times = new int[arr.length][];
            for (int i = 0; i < arr.length; i++) times[i] = new int[]{arr[i], arr[i] + 1 + r.nextInt(15)};
            int target = r.nextInt(arr.length);
            same("random", brute(times, target), smallestChair(times, target));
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
