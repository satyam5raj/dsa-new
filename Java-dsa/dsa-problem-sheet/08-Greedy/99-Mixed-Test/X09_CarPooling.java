/*
 * ============================================================================
 *  MIXED 09 : CAR POOLING  (revisited)                        LeetCode #1094
 *  https://leetcode.com/problems/car-pooling/
 *  Stage 8 · Mixed Test   ->  PATTERN: difference array / line sweep (looks greedy)
 *  Run:  java X09_CarPooling.java
 *  Full write-ups: 01-Foundations/08-Difference-Array/Medium/M02_CarPooling.java
 *                  06-Heaps-and-Intervals/59-Meeting-Rooms/Medium/M03_CarPooling.java
 * ============================================================================
 *
 *  PROBLEM
 *    trips[i] = [passengers, from, to]; the car drives east only, capacity fixed. Can it do all trips?
 *    Passengers leave at "to" (before new ones board there).
 *      [[2,1,5],[3,3,7]], 4 -> false        [[2,1,5],[3,3,7]], 5 -> true
 *
 *  SIGNAL YOU SHOULD SPOT
 *    There's nothing to CHOOSE — every trip must be served — so it isn't greedy. The question is the
 *    peak load over time: +p at from, −p at to, prefix sum <= capacity. Locations <= 1000 -> difference
 *    array; otherwise sort events (line sweep) or a min-heap by drop-off (Meeting Rooms style).
 *
 *  APPROACH 1 · SIMULATE EVERY KILOMETRE PER TRIP        Time O(n · maxLocation)
 *  APPROACH 2 · DIFFERENCE ARRAY + PREFIX SUM (pattern)  Time O(n + maxLocation)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each trip adds p passengers on [from, to). I record +p and −p at the ends and take the running sum;
 *     if it ever exceeds capacity, it's impossible."
 * ============================================================================
 */

import java.util.*;

public class X09_CarPooling {

    static boolean simulate(int[][] trips, int cap) {
        int[] load = new int[1001];
        for (int[] t : trips) for (int x = t[1]; x < t[2]; x++) load[x] += t[0];
        for (int l : load) if (l > cap) return false;
        return true;
    }

    static boolean carPooling(int[][] trips, int capacity) {
        int[] diff = new int[1002];
        for (int[] t : trips) { diff[t[1]] += t[0]; diff[t[2]] -= t[0]; }
        int load = 0;
        for (int d : diff) { load += d; if (load > capacity) return false; }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", false, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4));
        check("example 2", true, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5));
        Random r = new Random(421);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); int[][] tr = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(20), b = a + 1 + r.nextInt(10); tr[i] = new int[]{1 + r.nextInt(5), a, b}; }
            int cap = 1 + r.nextInt(15);
            same("random", simulate(tr, cap), carPooling(tr, cap));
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
