/*
 * ============================================================================
 *  MEDIUM 02 : CAR POOLING                                    LeetCode #1094
 *  https://leetcode.com/problems/car-pooling/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java M02_CarPooling.java
 * ============================================================================
 *
 *  PROBLEM
 *    The car drives east only. trips[i] = [passengers, from, to]: they get in at
 *    `from` and out at `to`. Can the car (with `capacity` seats) do all trips?
 *    Locations 0..1000.
 *      [[2,1,5],[3,3,7]], capacity 4 -> false    capacity 5 -> true
 *
 *  HOW TO THINK ABOUT IT
 *    +passengers at `from`, -passengers at `to` (they're out AT `to`, so the
 *    interval is [from, to) — `to` already acts as end+1).
 *
 *      km       1    3    5    7
 *      change  +2   +3   -2   -3
 *      in car   2    5    3    0          max 5 > 4 -> false
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each trip add passengers to every km it covers, check max.
 *    2. Difference array over 0..1000.
 *    3. If locations could be up to 10^9: sort the 2k events (or TreeMap) and sweep;
 *       at equal positions process drop-offs before pick-ups.
 *
 *  APPROACH 1 · BRUTE FORCE — fill each trip's kilometres   Time O(k · D)        Space O(D)
 *  APPROACH 2 · DIFFERENCE ARRAY (best for small D)         Time O(k + D)        Space O(D)
 *  APPROACH 3 · SORTED EVENTS / TREEMAP (any coordinates)   Time O(k log k)      Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The car load only changes at pick-up and drop-off points, so only those
 *    2k points need work.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Add each trip's passengers to every kilometre it spans, then check the
 *            maximum: O(k·D)."
 *    Diff:  "Each trip adds at from and subtracts at to, because passengers have left by
 *            then. A running sum is the load; if it ever exceeds capacity, return false.
 *            O(k + 1000)."
 *    Events:"For large coordinates, sort the events by position with drop-offs first at
 *            ties, and sweep: O(k log k)."
 *
 *  EDGE CASES   drop-off and pick-up at the same km (must not double count).
 * ============================================================================
 */

import java.util.*;

public class M02_CarPooling {

    static boolean carPoolingBrute(int[][] trips, int capacity) {
        int[] load = new int[1001];
        for (int[] t : trips) for (int km = t[1]; km < t[2]; km++) load[km] += t[0];
        for (int x : load) if (x > capacity) return false;
        return true;
    }

    static boolean carPooling(int[][] trips, int capacity) {
        int[] diff = new int[1001];
        for (int[] t : trips) { diff[t[1]] += t[0]; diff[t[2]] -= t[0]; }
        int load = 0;
        for (int d : diff) if ((load += d) > capacity) return false;
        return true;
    }

    static boolean carPoolingEvents(int[][] trips, int capacity) {
        TreeMap<Integer, Integer> change = new TreeMap<>();      // position -> net change, sorted
        for (int[] t : trips) { change.merge(t[1], t[0], Integer::sum); change.merge(t[2], -t[0], Integer::sum); }
        int load = 0;
        for (int d : change.values()) if ((load += d) > capacity) return false;   // net change handles ties
        return true;
    }

    public static void main(String[] args) {
        check("cap 4", false, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4));
        check("cap 5", true, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5));
        check("drop and pick at same km", true, carPooling(new int[][]{{2, 1, 5}, {3, 5, 7}}, 3));
        Random r = new Random(4);
        for (int t = 0; t < 400; t++) {
            int[][] trips = new int[1 + r.nextInt(6)][];
            for (int i = 0; i < trips.length; i++) { int f = r.nextInt(20); trips[i] = new int[]{1 + r.nextInt(5), f, f + 1 + r.nextInt(10)}; }
            int cap = 1 + r.nextInt(12);
            boolean want = carPoolingBrute(trips, cap);
            same("diff #" + t, want, carPooling(trips, cap));
            same("events #" + t, want, carPoolingEvents(trips, cap));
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
