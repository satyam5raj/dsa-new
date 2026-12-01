/*
 * ============================================================================
 *  HARD 01 : MINIMUM NUMBER OF REFUELING STOPS                LeetCode #871
 *  https://leetcode.com/problems/minimum-number-of-refueling-stops/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java H01_MinRefuelingStops.java
 * ============================================================================
 *
 *  PROBLEM
 *    Drive from 0 to target, 1 mile per litre, tank unlimited, startFuel litres at the
 *    start. stations[i] = [position, fuel] sorted by position. Fewest stops to reach
 *    target, or -1.
 *      target 100, startFuel 10, stations [[10,60],[20,30],[30,30],[60,40]] -> 2
 *        (stop at 10 -> 60 fuel ... reach 60, take 40 -> reach 100)
 *
 *  HOW TO THINK ABOUT IT
 *    "Lazy decision" greedy: drive as far as possible. Every station you PASS goes into a
 *    max heap (you could have stopped there). When you can't reach the next point, you
 *    must have stopped somewhere earlier — retroactively choose the passed station with
 *    the MOST fuel (heap top). Repeat until you reach it; if the heap is empty, -1.
 *
 *      fuel 10: reach 10, push 60. Next 20 unreachable -> take 60 (stops 1), reach 70.
 *      push 30, 30, 40 on the way. 100 unreachable -> take 40 (stops 2) -> 110 ✓
 *
 *    Why greedy is right: if k stops are needed to pass some point, taking the k largest
 *    fuels among reachable stations maximises the reach for that k.
 *
 *    DP alternative: dp[s] = farthest distance reachable with s stops; for each station
 *    (in order) update s from high to low: if dp[s] >= pos, dp[s+1] = max(dp[s+1], dp[s] + fuel).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Try subsets of stations (exponential).
 *    2. DP over (stations, stops) -> O(n^2).
 *    3. Max heap greedy -> O(n log n).
 *
 *  APPROACH 1 · ALL SUBSETS (tiny n)                      Time O(2^n · n)
 *  APPROACH 2 · DP farthest[stops]                        Time O(n^2)   Space O(n)
 *  APPROACH 3 · MAX HEAP OF PASSED STATIONS (best)        Time O(n log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:   "dp[s] = farthest reach with s refuels; process stations left to right, updating s from
 *           high to low like a 0/1 knapsack; answer is the smallest s with dp[s] ≥ target."
 *    Heap: "Drive until the fuel runs out; every station passed goes into a max heap. When stuck,
 *           pretend I stopped at the best passed station: add its fuel and count a stop."
 *
 *  EDGE CASES   startFuel >= target -> 0; no stations; a gap that can't be crossed -> -1.
 * ============================================================================
 */

import java.util.*;

public class H01_MinRefuelingStops {

    static int brute(int target, int startFuel, int[][] st) {
        int n = st.length, best = Integer.MAX_VALUE;
        for (int mask = 0; mask < (1 << n); mask++) {
            long reach = startFuel; boolean ok = true;
            for (int i = 0; i < n && ok; i++) {
                if (st[i][0] > reach) { ok = reach >= target; break; }
                if ((mask >> i & 1) == 1) reach += st[i][1];
            }
            if (ok && reach >= target) best = Math.min(best, Integer.bitCount(mask));
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    static int viaDP(int target, int startFuel, int[][] st) {
        long[] dp = new long[st.length + 1];
        dp[0] = startFuel;
        for (int i = 0; i < st.length; i++)
            for (int s = i; s >= 0; s--)
                if (dp[s] >= st[i][0]) dp[s + 1] = Math.max(dp[s + 1], dp[s] + st[i][1]);
        for (int s = 0; s <= st.length; s++) if (dp[s] >= target) return s;
        return -1;
    }

    static int minRefuelStops(int target, int startFuel, int[][] stations) {
        PriorityQueue<Integer> passed = new PriorityQueue<>(Collections.reverseOrder());
        long reach = startFuel;
        int stops = 0, i = 0;
        while (reach < target) {
            while (i < stations.length && stations[i][0] <= reach) passed.offer(stations[i++][1]);
            if (passed.isEmpty()) return -1;                         // stuck
            reach += passed.poll();                                   // retroactively stop at the best one
            stops++;
        }
        return stops;
    }

    public static void main(String[] args) {
        check("example 1", 0, minRefuelStops(1, 1, new int[][]{}));
        check("example 2", -1, minRefuelStops(100, 1, new int[][]{{10, 100}}));
        check("example 3", 2, minRefuelStops(100, 10, new int[][]{{10, 60}, {20, 30}, {30, 30}, {60, 40}}));
        Random r = new Random(146);
        for (int t = 0; t < 300; t++) {
            int n = r.nextInt(10), target = 10 + r.nextInt(100);
            int[] pos = r.ints(n, 1, target).distinct().sorted().toArray();
            int[][] st = new int[pos.length][];
            for (int i = 0; i < pos.length; i++) st[i] = new int[]{pos[i], 1 + r.nextInt(40)};
            int start = 1 + r.nextInt(40);
            int want = brute(target, start, st);
            same("dp", want, viaDP(target, start, st));
            same("heap", want, minRefuelStops(target, start, st));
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
