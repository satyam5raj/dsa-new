/*
 * ============================================================================
 *  MEDIUM 01 : NON-OVERLAPPING INTERVALS                      LeetCode #435
 *  https://leetcode.com/problems/non-overlapping-intervals/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java M01_NonOverlappingIntervals.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum number of intervals to remove so the rest don't overlap (touching at a point is
 *    fine: [1,2],[2,3] don't overlap).
 *      [[1,2],[2,3],[3,4],[1,3]] -> 1        [[1,2],[1,2],[1,2]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Minimum removals = n - (maximum number we can KEEP). Activity selection: sort by END,
 *    keep an interval if it starts at or after the last kept end.
 *    Exchange argument: the optimal solution's first interval can be replaced by the one
 *    with the earliest end without breaking anything — that one ends no later.
 *
 *        by end: [1,2] [2,3] [1,3] [3,4] -> keep [1,2],[2,3]; [1,3] starts 1 < 3 drop; keep [3,4]
 *        kept 3 -> remove 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every subset, check it's non-overlapping, keep the largest -> O(2^n · n log n).
 *    2. DP like LIS after sorting by start: dp[i] = 1 + max dp[j] with end[j] <= start[i] -> O(n^2).
 *    3. Greedy by end -> O(n log n).
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n · n)
 *  APPROACH 2 · LIS-STYLE DP                             Time O(n^2)
 *  APPROACH 3 · GREEDY BY EARLIEST END (best)            Time O(n log n)  Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The earliest-finishing interval is always safe to keep, so no choice ever needs to be
 *    revisited.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every subset to keep."
 *    DP:    "Sort by start; the longest chain ending at i extends the best compatible j."
 *    Greedy:"Sort by end and keep greedily; the answer is n minus the number kept."
 *
 *  EDGE CASES   duplicates; touching endpoints; very negative values (start lastEnd at MIN).
 * ============================================================================
 */

import java.util.*;

public class M01_NonOverlappingIntervals {

    static int brute(int[][] iv) {
        int n = iv.length, bestKeep = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<int[]> l = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(iv[i]);
            l.sort((a, b) -> a[0] - b[0]);
            boolean ok = true;
            for (int i = 1; i < l.size() && ok; i++) ok = l.get(i)[0] >= l.get(i - 1)[1];
            if (ok) bestKeep = Math.max(bestKeep, l.size());
        }
        return n - bestKeep;
    }

    static int viaDP(int[][] intervals) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> a[0] - b[0]);
        int n = iv.length, best = 0;
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (iv[j][1] <= iv[i][0]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return n - best;
    }

    static int eraseOverlapIntervals(int[][] intervals) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> Integer.compare(a[1], b[1]));
        int kept = 0;
        long lastEnd = Long.MIN_VALUE;
        for (int[] x : iv) if (x[0] >= lastEnd) { kept++; lastEnd = x[1]; }
        return iv.length - kept;
    }

    public static void main(String[] args) {
        check("example 1", 1, eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}}));
        check("example 2", 2, eraseOverlapIntervals(new int[][]{{1, 2}, {1, 2}, {1, 2}}));
        check("example 3", 0, eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}}));
        Random r = new Random(185);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(20) - 5; iv[i] = new int[]{a, a + 1 + r.nextInt(6)}; }
            int want = brute(iv);
            same("dp", want, viaDP(iv));
            same("greedy", want, eraseOverlapIntervals(iv));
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
