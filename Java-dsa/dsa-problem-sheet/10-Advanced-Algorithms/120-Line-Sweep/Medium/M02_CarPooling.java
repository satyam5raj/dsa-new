/*
 * ============================================================================
 *  MEDIUM 02 : CAR POOLING  (revisited as a sorted-event sweep)   LeetCode #1094
 *  https://leetcode.com/problems/car-pooling/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java M02_CarPooling.java
 *  Full write-ups: 01-Foundations/08-Difference-Array/Medium/M02_CarPooling.java (difference array)
 *                  06-Heaps-and-Intervals/59-Meeting-Rooms/Medium/M03_CarPooling.java (heap)
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Same check as before — peak load <= capacity — but with SORTED EVENTS instead of a difference array,
 *    so it works for coordinates up to 10^9. Drop-offs before pick-ups at the same location.
 *      [[2,1,5],[3,3,7]], 4 -> false        [[2,1,5],[3,3,7]], 5 -> true
 *
 *  APPROACH 1 · SIMULATE EVERY KILOMETRE                 Time O(range · n)
 *  APPROACH 2 · SORTED EVENTS (coordinate-free)          Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Load only changes at pick-ups and drop-offs; I sort those, unloading first on ties, and check the
 *     running load against the capacity."
 * ============================================================================
 */

import java.util.*;

public class M02_CarPooling {

    static boolean brute(int[][] trips, int cap) { for (int x = 0; x <= 1000; x++) { int load = 0; for (int[] t : trips) if (t[1] <= x && x < t[2]) load += t[0]; if (load > cap) return false; } return true; }

    static boolean carPooling(int[][] trips, int capacity) {
        List<int[]> ev = new ArrayList<>();
        for (int[] t : trips) { ev.add(new int[]{t[1], t[0]}); ev.add(new int[]{t[2], -t[0]}); }
        ev.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);       // negative (drop-off) first
        int load = 0;
        for (int[] e : ev) { load += e[1]; if (load > capacity) return false; }
        return true;
    }

    public static void main(String[] args) {
        check("example 1", false, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 4));
        check("example 2", true, carPooling(new int[][]{{2, 1, 5}, {3, 3, 7}}, 5));
        Random r = new Random(637);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(8); int[][] tr = new int[n][]; for (int i = 0; i < n; i++) { int a = r.nextInt(20); tr[i] = new int[]{1 + r.nextInt(5), a, a + 1 + r.nextInt(10)}; } int cap = 1 + r.nextInt(15); same("random", brute(tr, cap), carPooling(tr, cap)); }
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
