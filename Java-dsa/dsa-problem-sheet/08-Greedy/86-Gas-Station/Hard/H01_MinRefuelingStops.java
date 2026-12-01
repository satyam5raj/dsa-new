/*
 * ============================================================================
 *  HARD 01 : MINIMUM NUMBER OF REFUELING STOPS  (revisited)   LeetCode #871
 *  https://leetcode.com/problems/minimum-number-of-refueling-stops/
 *  Stage 8 · Pattern 86 · Gas Station
 *  Run:  java H01_MinRefuelingStops.java
 *  Full write-up (subsets, DP, heap): 06-Heaps-and-Intervals/52-Min-Heap-and-Max-Heap/Hard/H01_MinRefuelingStops.java
 * ============================================================================
 *
 *  WHY IT'S THE HARD ONE OF THIS PATTERN
 *    Still a running fuel balance, but now refuelling is OPTIONAL and you want the FEWEST stops. The
 *    plain reset rule doesn't apply; instead, when the balance would go negative, retroactively "take"
 *    the biggest station you already passed (max-heap). Shown here with the DP for comparison:
 *        dp[s] = farthest distance with s stops (update s from high to low per station).
 *
 *  APPROACH 1 · DP farthest[stops]                       Time O(n^2)
 *  APPROACH 2 · RUNNING FUEL + RETROACTIVE MAX-HEAP      Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Drive as far as the fuel allows; every station passed is a candidate. When stuck, pretend I stopped
 *     at the passed station with the most fuel. Fewest stops, because each stop gives the most fuel."
 * ============================================================================
 */

import java.util.*;

public class H01_MinRefuelingStops {

    static int viaDP(int target, int startFuel, int[][] st) {
        long[] dp = new long[st.length + 1]; dp[0] = startFuel;
        for (int i = 0; i < st.length; i++) for (int s = i; s >= 0; s--) if (dp[s] >= st[i][0]) dp[s + 1] = Math.max(dp[s + 1], dp[s] + st[i][1]);
        for (int s = 0; s <= st.length; s++) if (dp[s] >= target) return s;
        return -1;
    }

    static int minRefuelStops(int target, int startFuel, int[][] stations) {
        PriorityQueue<Integer> passed = new PriorityQueue<>(Collections.reverseOrder());
        long reach = startFuel; int stops = 0, i = 0;
        while (reach < target) {
            while (i < stations.length && stations[i][0] <= reach) passed.offer(stations[i++][1]);
            if (passed.isEmpty()) return -1;
            reach += passed.poll(); stops++;
        }
        return stops;
    }

    public static void main(String[] args) {
        check("example 3", 2, minRefuelStops(100, 10, new int[][]{{10, 60}, {20, 30}, {30, 30}, {60, 40}}));
        Random r = new Random(391);
        for (int t = 0; t < 300; t++) {
            int target = 10 + r.nextInt(100);
            int[] pos = r.ints(r.nextInt(10), 1, target).distinct().sorted().toArray();
            int[][] st = new int[pos.length][]; for (int i = 0; i < pos.length; i++) st[i] = new int[]{pos[i], 1 + r.nextInt(40)};
            int f = 1 + r.nextInt(40);
            same("random", viaDP(target, f, st), minRefuelStops(target, f, st));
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
