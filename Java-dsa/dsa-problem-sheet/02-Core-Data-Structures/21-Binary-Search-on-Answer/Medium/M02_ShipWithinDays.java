/*
 * ============================================================================
 *  MEDIUM 02 : CAPACITY TO SHIP PACKAGES WITHIN D DAYS        LeetCode #1011
 *  https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/
 *  Stage 2 · Pattern 21 · Binary Search on Answer
 *  Run:  java M02_ShipWithinDays.java
 * ============================================================================
 *
 *  PROBLEM
 *    Packages must ship IN ORDER; each day the ship takes a prefix of what's left
 *    without exceeding its capacity. Minimum capacity to ship everything in `days`.
 *      [1,2,3,4,5,6,7,8,9,10], days 5 -> 15
 *
 *  HOW TO THINK ABOUT IT
 *    feasible(cap): greedily load each day until the next package would overflow,
 *    count days. More capacity never needs more days -> monotone.
 *    Range: [max(weight), sum(weight)] — below max one package can't fit; at sum
 *    everything fits in one day.
 *
 *      cap 15:  [1..5]=15 | [6,7]=13 | [8]=8 | [9]=9 | [10]=10   -> 5 days ✓
 *      cap 14:  [1..4]=10 | [5,6]=11 | [7]=7 | [8]=8 | [9]=9 | [10]  -> 6 days ✗
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: capacities from max upward until feasible -> O(sum · n).
 *    2. Binary search capacity in [max, sum] -> O(n log sum).
 *    (Same problem as LC 410 "Split Array Largest Sum".)
 *
 *  APPROACH 1 · BRUTE FORCE — try every capacity          Time O(sum · n)     Space O(1)
 *  APPROACH 2 · BINARY SEARCH ON CAPACITY (best)          Time O(n log sum)   Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The greedy check is O(n) and exact; binary search calls it log(sum) times
 *    instead of up to sum times.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Start at the heaviest package and increase capacity until the greedy loading
 *             fits in the given days."
 *    Binary: "Days needed decrease as capacity grows, so I binary search capacity between
 *             the heaviest package and the total weight. Feasibility is a greedy pass that
 *             starts a new day whenever the next package doesn't fit. O(n log sum)."
 *
 *  EDGE CASES   days = 1 (sum); days = n (max); a single heavy package.
 * ============================================================================
 */

import java.util.*;

public class M02_ShipWithinDays {

    static int daysNeeded(int[] w, int cap) {
        int days = 1, load = 0;
        for (int x : w) {
            if (load + x > cap) { days++; load = 0; }      // start a new day
            load += x;
        }
        return days;
    }

    static int shipWithinDaysBrute(int[] w, int days) {
        for (int cap = Arrays.stream(w).max().getAsInt(); ; cap++) if (daysNeeded(w, cap) <= days) return cap;
    }

    static int shipWithinDays(int[] w, int days) {
        int lo = Arrays.stream(w).max().getAsInt(), hi = Arrays.stream(w).sum();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (daysNeeded(w, mid) <= days) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    public static void main(String[] args) {
        check("1..10 days=5", 15, shipWithinDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5));
        check("[3,2,2,4,1,4] days=3", 6, shipWithinDays(new int[]{3, 2, 2, 4, 1, 4}, 3));
        check("[1,2,3,1,1] days=4", 3, shipWithinDays(new int[]{1, 2, 3, 1, 1}, 4));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] w = randArray(r, 1 + r.nextInt(9), 1, 10);
            int days = 1 + r.nextInt(w.length);
            same(Arrays.toString(w) + " days=" + days, shipWithinDaysBrute(w, days), shipWithinDays(w, days));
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
