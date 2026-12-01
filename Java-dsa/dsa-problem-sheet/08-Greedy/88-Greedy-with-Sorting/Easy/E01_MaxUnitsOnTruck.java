/*
 * ============================================================================
 *  EASY 01 : MAXIMUM UNITS ON A TRUCK                         LeetCode #1710
 *  https://leetcode.com/problems/maximum-units-on-a-truck/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java E01_MaxUnitsOnTruck.java
 * ============================================================================
 *
 *  PROBLEM
 *    boxTypes[i] = [numberOfBoxes, unitsPerBox]. The truck holds at most truckSize boxes. Max total units.
 *      [[1,3],[2,2],[3,1]], 4 -> 8          [[5,10],[2,5],[4,7],[3,9]], 10 -> 91
 *
 *  HOW TO THINK ABOUT IT
 *    Every box takes exactly one slot, so a slot should hold the box with the most units. Sort types by
 *    units descending and take as many as fit. (Fractional knapsack with equal weights.)
 *
 *  APPROACH 1 · BOUNDED KNAPSACK DP OVER SLOTS           Time O(types · truckSize · count)
 *  APPROACH 2 · SORT BY UNITS DESC (best for interviews) Time O(t log t)
 *  APPROACH 3 · COUNTING SORT (units <= 1000)            Time O(t + 1000)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "All boxes cost the same one slot, so the exchange argument is trivial: swapping a box for one with
 *     more units never hurts. Sort by units descending and fill greedily."
 *
 *  EDGE CASES   truck bigger than all boxes; equal units.
 * ============================================================================
 */

import java.util.*;

public class E01_MaxUnitsOnTruck {

    static int viaDP(int[][] types, int cap) {
        int[] dp = new int[cap + 1];
        for (int[] t : types) for (int c = 0; c < t[0]; c++) for (int s = cap; s >= 1; s--) dp[s] = Math.max(dp[s], dp[s - 1] + t[1]);
        return dp[cap];
    }

    static int maximumUnits(int[][] boxTypes, int truckSize) {
        int[][] b = boxTypes.clone();
        Arrays.sort(b, (x, y) -> y[1] - x[1]);
        int units = 0;
        for (int[] t : b) {
            int take = Math.min(t[0], truckSize);
            units += take * t[1]; truckSize -= take;
            if (truckSize == 0) break;
        }
        return units;
    }

    static int counting(int[][] types, int cap) {
        int[] boxesWith = new int[1001];
        for (int[] t : types) boxesWith[t[1]] += t[0];
        int units = 0;
        for (int u = 1000; u >= 1 && cap > 0; u--) { int take = Math.min(boxesWith[u], cap); units += take * u; cap -= take; }
        return units;
    }

    public static void main(String[] args) {
        check("example 1", 8, maximumUnits(new int[][]{{1, 3}, {2, 2}, {3, 1}}, 4));
        check("example 2", 91, maximumUnits(new int[][]{{5, 10}, {2, 5}, {4, 7}, {3, 9}}, 10));
        Random r = new Random(396);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5); int[][] b = new int[n][]; for (int i = 0; i < n; i++) b[i] = new int[]{1 + r.nextInt(5), 1 + r.nextInt(10)};
            int cap = 1 + r.nextInt(15);
            int want = viaDP(b, cap);
            same("sort", want, maximumUnits(b, cap));
            same("counting", want, counting(b, cap));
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
