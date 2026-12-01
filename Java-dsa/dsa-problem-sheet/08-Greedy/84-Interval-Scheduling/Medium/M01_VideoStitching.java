/*
 * ============================================================================
 *  MEDIUM 01 : VIDEO STITCHING                                LeetCode #1024
 *  https://leetcode.com/problems/video-stitching/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java M01_VideoStitching.java
 * ============================================================================
 *
 *  PROBLEM
 *    clips[i] = [start, end] (may overlap; can be cut). Minimum clips to cover [0, time], or -1.
 *      [[0,2],[4,6],[8,10],[1,9],[1,5],[5,9]], time 10 -> 3     [[0,1],[1,2]], time 5 -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Jump-Game-II on intervals: best[s] = farthest end of any clip starting at s. Walk positions; keep
 *    `curEnd` (covered so far with `count` clips) and `farthest` (reachable with one more clip). When
 *    the walk reaches curEnd and we still need more, take one more clip: curEnd = farthest. If
 *    farthest doesn't move past the current position -> gap -> -1.
 *    DP: dp[t] = min clips covering [0, t]; dp[t] = min over clips with start < t <= end of dp[start]+1.
 *
 *  APPROACH 1 · DP OVER TIME                             Time O(time · n)
 *  APPROACH 2 · FARTHEST-REACH GREEDY (best)             Time O(n + time)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "Minimum clips to cover up to t, built from any clip that ends at or after t."
 *    Greedy: "Among clips starting inside what I've covered, the one reaching farthest is always the best
 *             next pick; count picks until I reach time."
 *
 *  EDGE CASES   no clip starting at 0 -> -1; gaps; clips extending beyond time.
 * ============================================================================
 */

import java.util.*;

public class M01_VideoStitching {

    static int viaDP(int[][] clips, int time) {
        int INF = 1_000_000; int[] dp = new int[time + 1]; Arrays.fill(dp, INF); dp[0] = 0;
        for (int t = 1; t <= time; t++) for (int[] c : clips) if (c[0] < t && t <= c[1] && dp[c[0]] + 1 < dp[t]) dp[t] = dp[c[0]] + 1;
        return dp[time] >= INF ? -1 : dp[time];
    }

    static int videoStitching(int[][] clips, int time) {
        int[] best = new int[time + 1];
        for (int[] c : clips) if (c[0] <= time) best[c[0]] = Math.max(best[c[0]], c[1]);
        int count = 0, curEnd = 0, farthest = 0;
        for (int s = 0; s < time; s++) {
            farthest = Math.max(farthest, best[s]);
            if (s == curEnd) {                                         // must take another clip here
                if (farthest <= s) return -1;                          // nothing extends past s: gap
                count++; curEnd = farthest;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 3, videoStitching(new int[][]{{0, 2}, {4, 6}, {8, 10}, {1, 9}, {1, 5}, {5, 9}}, 10));
        check("example 2", -1, videoStitching(new int[][]{{0, 1}, {1, 2}}, 5));
        check("example 3", 3, videoStitching(new int[][]{{0, 1}, {6, 8}, {0, 2}, {5, 6}, {0, 4}, {0, 3}, {6, 7}, {1, 3}, {4, 7}, {1, 4}, {2, 5}, {2, 6}, {3, 4}, {4, 5}, {5, 7}, {6, 9}}, 9));
        Random r = new Random(376);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), time = 1 + r.nextInt(15); int[][] c = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(15); c[i] = new int[]{a, a + r.nextInt(8)}; }
            same("random", viaDP(c, time), videoStitching(c, time));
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
