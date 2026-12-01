/*
 * ============================================================================
 *  EASY 01 : MINIMUM SIDEWAY JUMPS                            LeetCode #1824
 *  https://leetcode.com/problems/minimum-sideway-jumps/
 *  Stage 7 · Pattern 78 · 0-1 BFS
 *  Run:  java E01_MinSidewayJumps.java
 * ============================================================================
 *
 *  PROBLEM
 *    3 lanes, points 0..n. obstacles[i] = lane (1..3) blocked at point i, or 0. The frog starts at
 *    point 0 in lane 2 and moves forward along a lane for free when the next point isn't blocked in
 *    that lane; at any point it may JUMP sideways to another lane (cost 1) if that lane isn't
 *    blocked at the current point. Minimum jumps to reach point n.
 *      [0,1,2,3,0] -> 2      [0,1,1,3,3,0] -> 0      [0,2,1,0,3,0] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    State (point, lane). Moves: forward in the same lane (cost 0), switch lane at the same point
 *    (cost 1) -> 0-1 BFS over 3(n+1) states.
 *    DP view (all forward moves are free): dp[lane] = min jumps to be at the current point in that
 *    lane; at each point blocked lanes become INF, then each lane may take min(other lanes) + 1.
 *
 *  APPROACH 1 · DIJKSTRA ON (point, lane)                Time O(n log n)
 *  APPROACH 2 · 0-1 BFS ON (point, lane) (pattern)       Time O(n)
 *  APPROACH 3 · DP ACROSS POINTS                         Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    0-1:  "Moving forward costs 0, switching lanes costs 1; a deque gives shortest jumps."
 *    DP:   "Carry the best jump count per lane point by point; blocked lanes become infinite, and a
 *           lane can be reached from another lane at this point with one more jump."
 *
 *  EDGE CASES   no obstacles -> 0; obstacles at 0 and n are always 0 per LC.
 * ============================================================================
 */

import java.util.*;

public class E01_MinSidewayJumps {

    static final int INF = Integer.MAX_VALUE / 2;

    static int dijkstra(int[] ob) {
        int n = ob.length - 1;
        int[][] d = new int[n + 1][4]; for (int[] row : d) Arrays.fill(row, INF); d[0][2] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]); pq.add(new int[]{0, 0, 2});
        while (!pq.isEmpty()) {
            int[] t = pq.poll(); int p = t[1], l = t[2];
            if (t[0] > d[p][l]) continue;
            if (p < n && ob[p + 1] != l && d[p][l] < d[p + 1][l]) { d[p + 1][l] = d[p][l]; pq.add(new int[]{d[p][l], p + 1, l}); }
            for (int o = 1; o <= 3; o++) if (o != l && ob[p] != o && d[p][l] + 1 < d[p][o]) { d[p][o] = d[p][l] + 1; pq.add(new int[]{d[p][o], p, o}); }
        }
        return Math.min(d[n][1], Math.min(d[n][2], d[n][3]));
    }

    static int minSideJumps(int[] obstacles) {
        int n = obstacles.length - 1;
        int[][] d = new int[n + 1][4];
        for (int[] row : d) Arrays.fill(row, INF);
        d[0][2] = 0;
        Deque<int[]> dq = new ArrayDeque<>(); dq.add(new int[]{0, 2});
        while (!dq.isEmpty()) {
            int[] s = dq.pollFirst(); int p = s[0], l = s[1];
            if (p == n) return d[p][l];                               // first time a final state is popped
            if (obstacles[p + 1] != l && d[p][l] < d[p + 1][l]) { d[p + 1][l] = d[p][l]; dq.addFirst(new int[]{p + 1, l}); }   // free
            for (int o = 1; o <= 3; o++)
                if (o != l && obstacles[p] != o && d[p][l] + 1 < d[p][o]) { d[p][o] = d[p][l] + 1; dq.addLast(new int[]{p, o}); }   // cost 1
        }
        return -1;
    }

    static int viaDP(int[] ob) {
        int[] dp = {INF, 1, 0, 1};                                   // at point 0 (lanes 1 and 3 need a jump)
        for (int p = 1; p < ob.length; p++) {
            if (ob[p] != 0) dp[ob[p]] = INF;                         // can't be in a blocked lane
            int best = Math.min(dp[1], Math.min(dp[2], dp[3]));
            for (int l = 1; l <= 3; l++) if (ob[p] != l) dp[l] = Math.min(dp[l], best + 1);
        }
        return Math.min(dp[1], Math.min(dp[2], dp[3]));
    }

    public static void main(String[] args) {
        check("example 1", 2, minSideJumps(new int[]{0, 1, 2, 3, 0}));
        check("example 2", 0, minSideJumps(new int[]{0, 1, 1, 3, 3, 0}));
        check("example 3", 2, minSideJumps(new int[]{0, 2, 1, 0, 3, 0}));
        Random r = new Random(334);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(20);
            int[] ob = new int[n + 1]; for (int i = 1; i < n; i++) ob[i] = r.nextInt(4);
            int want = dijkstra(ob);
            same("0-1 bfs", want, minSideJumps(ob));
            same("dp", want, viaDP(ob));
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
