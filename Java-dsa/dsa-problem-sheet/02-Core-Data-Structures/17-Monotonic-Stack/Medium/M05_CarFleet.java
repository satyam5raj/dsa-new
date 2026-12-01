/*
 * ============================================================================
 *  MEDIUM 05 : CAR FLEET                                      LeetCode #853
 *  https://leetcode.com/problems/car-fleet/
 *  Stage 2 · Pattern 17 · Monotonic Stack
 *  Run:  java M05_CarFleet.java
 * ============================================================================
 *
 *  PROBLEM
 *    Cars drive toward `target` on a one-lane road (distinct positions). A faster
 *    car that catches a slower one ahead joins it (moves at the slower speed). A
 *    group arriving together is a fleet. How many fleets arrive?
 *      target 12, pos [10,8,0,5,3], speed [2,4,1,1,3] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Look at cars from the one CLOSEST to the target backwards. Each car's solo
 *    arrival time is (target - pos) / speed. A car behind joins the fleet ahead if
 *    its time is <= that fleet's time (it would catch up by the target).
 *
 *      sorted by position desc:  10(t=1)  8(t=1)  5(t=7)  3(t=3)  0(t=12)
 *      fleet times stack:        [1]      join    [1,7]   join    [1,7,12]  -> 3 fleets
 *
 *    The stack of fleet times is strictly increasing from the front car backwards,
 *    so only its top matters: a running maximum is enough.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: for each car, it starts a new fleet unless some car AHEAD has an
 *       arrival time >= its own -> O(n^2) after computing times.
 *    2. Sort by position descending, compare with the slowest time seen so far -> O(n log n).
 *    3. Compare times exactly with cross-multiplication (no floating point).
 *
 *  APPROACH 1 · BRUTE FORCE — check all cars ahead        Time O(n^2)      Space O(n)
 *  APPROACH 2 · SORT + MONOTONIC STACK / RUNNING MAX      Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The fleet blocking a car is always the slowest one ahead, so we only need the
 *    maximum time so far, not every car ahead.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "A car is the front of its own fleet only if no car ahead arrives later than
 *            it would; checking all cars ahead is O(n^2)."
 *    Best:  "Sort cars by position from the target backwards and compute arrival times. A
 *            car whose time is greater than the current fleet's time can't catch it, so it
 *            starts a new fleet (push); otherwise it merges. Count the pushes. O(n log n)."
 *
 *  EDGE CASES   one car; a car exactly catching up AT the target counts as the same fleet.
 * ============================================================================
 */

import java.util.*;

public class M05_CarFleet {

    /** time(a) > time(b) using cross multiplication: (T-pa)/sa > (T-pb)/sb */
    static boolean slower(int target, int pa, int sa, int pb, int sb) {
        return (long) (target - pa) * sb > (long) (target - pb) * sa;
    }

    static int carFleetBrute(int target, int[] pos, int[] speed) {
        int n = pos.length, fleets = 0;
        for (int i = 0; i < n; i++) {
            boolean blocked = false;
            for (int j = 0; j < n && !blocked; j++)
                if (pos[j] > pos[i] && !slower(target, pos[i], speed[i], pos[j], speed[j])) blocked = true;   // j ahead and not faster to arrive
            if (!blocked) fleets++;
        }
        return fleets;
    }

    static int carFleet(int target, int[] pos, int[] speed) {
        int n = pos.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> pos[b] - pos[a]);              // closest to target first
        Deque<Integer> fleets = new ArrayDeque<>();                // index of each fleet's lead car
        for (int i : idx) {
            if (fleets.isEmpty() || slower(target, pos[i], speed[i], pos[fleets.peek()], speed[fleets.peek()]))
                fleets.push(i);                                    // can't catch the fleet ahead: new fleet
        }
        return fleets.size();
    }

    public static void main(String[] args) {
        check("example 1", 3, carFleet(12, new int[]{10, 8, 0, 5, 3}, new int[]{2, 4, 1, 1, 3}));
        check("one car", 1, carFleet(10, new int[]{3}, new int[]{3}));
        check("example 3", 1, carFleet(100, new int[]{0, 2, 4}, new int[]{4, 2, 1}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int target = 5 + r.nextInt(20), n = 1 + r.nextInt(Math.min(target, 8));
            List<Integer> ps = new ArrayList<>();
            for (int p = 0; p < target; p++) ps.add(p);
            Collections.shuffle(ps, r);
            int[] pos = new int[n], speed = new int[n];
            for (int i = 0; i < n; i++) { pos[i] = ps.get(i); speed[i] = 1 + r.nextInt(5); }
            same("random #" + t, carFleetBrute(target, pos, speed), carFleet(target, pos, speed));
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
