/*
 * ============================================================================
 *  MEDIUM 01 : GAS STATION                                    LeetCode #134
 *  https://leetcode.com/problems/gas-station/
 *  Stage 8 · Pattern 86 · Gas Station
 *  Run:  java M01_GasStation.java
 * ============================================================================
 *
 *  PROBLEM
 *    Circular route: station i gives gas[i]; driving to station i+1 costs cost[i]. Starting with an
 *    empty tank, return the station index from which you can complete the circle, or -1. (If a solution
 *    exists it is unique.)
 *      gas [1,2,3,4,5], cost [3,4,5,1,2] -> 3        gas [2,3,4], cost [3,4,3] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    1. If Σgas < Σcost -> impossible.
 *    2. Sweep with a tank starting at candidate s; if the tank goes negative at i, every start in
 *       [s, i] also fails (each reaches i with no more fuel), so the next candidate is i + 1.
 *    3. With Σ >= 0, the final candidate succeeds: the part after it covers the deficit before it.
 *
 *  APPROACH 1 · SIMULATE FROM EVERY START                Time O(n^2)
 *  APPROACH 2 · ONE PASS, RESET ON NEGATIVE (best)       Time O(n)  Space O(1)
 *  (Equivalent: the start is right after the index of the minimum prefix of gas − cost.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "Try every station and drive around."
 *    Greedy: "Total surplus decides feasibility. When my tank goes negative, the failing segment can't
 *             contain a valid start, so I restart after it. The candidate left at the end is the answer."
 *
 *  EDGE CASES   one station; exactly zero total surplus.
 * ============================================================================
 */

import java.util.*;

public class M01_GasStation {

    static int brute(int[] gas, int[] cost) {
        int n = gas.length;
        for (int s = 0; s < n; s++) { int tank = 0; boolean ok = true; for (int k = 0; k < n; k++) { int i = (s + k) % n; tank += gas[i] - cost[i]; if (tank < 0) { ok = false; break; } } if (ok) return s; }
        return -1;
    }

    static int canCompleteCircuit(int[] gas, int[] cost) {
        int total = 0, tank = 0, start = 0;
        for (int i = 0; i < gas.length; i++) {
            int d = gas[i] - cost[i];
            total += d; tank += d;
            if (tank < 0) { start = i + 1; tank = 0; }
        }
        return total < 0 ? -1 : start;
    }

    public static void main(String[] args) {
        check("example 1", 3, canCompleteCircuit(new int[]{1, 2, 3, 4, 5}, new int[]{3, 4, 5, 1, 2}));
        check("example 2", -1, canCompleteCircuit(new int[]{2, 3, 4}, new int[]{3, 4, 3}));
        Random r = new Random(389);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10); int[] g = randArray(r, n, 0, 6), c = randArray(r, n, 0, 6);
            int want = brute(g, c), got = canCompleteCircuit(g, c);
            same("feasible", want >= 0, got >= 0);
            if (want >= 0) same("valid start", true, brute(rotate(g, got), rotate(c, got)) == 0);
        }
        summary();
    }
    static int[] rotate(int[] a, int s) { int[] b = new int[a.length]; for (int i = 0; i < a.length; i++) b[i] = a[(s + i) % a.length]; return b; }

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
