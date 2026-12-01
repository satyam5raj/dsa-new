/*
 * ============================================================================
 *  HARD 03 : MAXIMUM NUMBER OF EVENTS THAT CAN BE ATTENDED II   LeetCode #1751
 *  https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended-ii/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java H03_MaxEventsII.java
 * ============================================================================
 *
 *  PROBLEM
 *    events[i] = [start, end, value] (inclusive days). Attend at most k events, whole duration, no
 *    overlap (an event ending on day d conflicts with one starting on day d). k · n ≤ 10^6.
 *    Maximum total value.
 *      [[1,2,4],[3,4,3],[2,3,1]], k 2 -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    Weighted interval scheduling with a COUNT limit -> DP with an extra dimension.
 *    Sort by start. dp[i][c] = best value from events i..n-1 attending at most c more:
 *        skip: dp[i+1][c]
 *        take: value_i + dp[next(i)][c-1],   next(i) = first event with start > end_i (binary search)
 *
 *  APPROACH 1 · ALL SUBSETS OF SIZE ≤ k (tiny)           Time O(2^n · n)
 *  APPROACH 2 · DP [i][c] + BINARY SEARCH (best)         Time O(n log n + n · k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sorted by start, from event i I either skip it or attend it and jump to the first event starting
 *     after it ends, with one fewer remaining attendance. Memoise on (event index, remaining count)."
 *
 *  EDGE CASES   k = 1 (single best event); k larger than possible.
 * ============================================================================
 */

import java.util.*;

public class H03_MaxEventsII {

    static int brute(int[][] ev, int k) {
        int n = ev.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) > k) continue;
            List<int[]> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(ev[i]);
            l.sort((a, b) -> a[0] - b[0]);
            boolean ok = true; int s = 0;
            for (int i = 0; i < l.size(); i++) { if (i > 0 && l.get(i)[0] <= l.get(i - 1)[1]) { ok = false; break; } s += l.get(i)[2]; }
            if (ok) best = Math.max(best, s);
        }
        return best;
    }

    static int maxValue(int[][] events, int k) {
        int[][] ev = events.clone(); Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        int n = ev.length;
        int[] next = new int[n];
        for (int i = 0; i < n; i++) {
            int lo = i + 1, hi = n;                                    // first index with start > end_i
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (ev[mid][0] > ev[i][1]) hi = mid; else lo = mid + 1; }
            next[i] = lo;
        }
        int[][] dp = new int[n + 1][k + 1];
        for (int i = n - 1; i >= 0; i--)
            for (int c = 1; c <= k; c++)
                dp[i][c] = Math.max(dp[i + 1][c], ev[i][2] + dp[next[i]][c - 1]);
        return dp[0][k];
    }

    public static void main(String[] args) {
        check("example 1", 7, maxValue(new int[][]{{1, 2, 4}, {3, 4, 3}, {2, 3, 1}}, 2));
        check("example 2", 10, maxValue(new int[][]{{1, 2, 4}, {3, 4, 3}, {2, 3, 10}}, 2));
        check("example 3", 9, maxValue(new int[][]{{1, 1, 1}, {2, 2, 2}, {3, 3, 3}, {4, 4, 4}}, 3));
        Random r = new Random(381);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(9), k = 1 + r.nextInt(4); int[][] ev = new int[n][];
            for (int i = 0; i < n; i++) { int a = 1 + r.nextInt(15); ev[i] = new int[]{a, a + r.nextInt(4), 1 + r.nextInt(20)}; }
            same("random", brute(ev, k), maxValue(ev, k));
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
