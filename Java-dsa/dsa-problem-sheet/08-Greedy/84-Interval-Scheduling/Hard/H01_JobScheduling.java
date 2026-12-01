/*
 * ============================================================================
 *  HARD 01 : MAXIMUM PROFIT IN JOB SCHEDULING                 LeetCode #1235
 *  https://leetcode.com/problems/maximum-profit-in-job-scheduling/
 *  Stage 8 · Pattern 84 · Interval Scheduling
 *  Run:  java H01_JobScheduling.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 5·10^4 jobs [start, end) with profit; times up to 10^9. Max total profit of non-overlapping
 *    jobs (a job may start exactly when another ends).
 *      start [1,2,3,3], end [3,4,5,6], profit [50,10,40,70] -> 120
 *
 *  HOW TO THINK ABOUT IT
 *    Weighted interval scheduling. Sort jobs by END. dp[i] = best profit using the first i jobs:
 *        dp[i] = max(dp[i-1],                       // skip job i
 *                    profit_i + dp[j])              // take it; j = number of jobs with end <= start_i
 *    j comes from binary search on the sorted end times. Times are large, so no array over time.
 *    Greedy (earliest end, or highest profit) fails: weights matter.
 *
 *  APPROACH 1 · ALL SUBSETS (tiny)                       Time O(2^n · n)
 *  APPROACH 2 · SORT BY END + DP + LINEAR SCAN FOR j     Time O(n^2)
 *  APPROACH 3 · SORT BY END + DP + BINARY SEARCH (best)  Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sort by end time. For each job decide: skip it (keep the previous best) or take it and add the best
 *     profit of jobs that end by its start, found with binary search on end times. dp is monotone, so
 *     the last compatible prefix is the best."
 *
 *  EDGE CASES   identical intervals; touching endpoints allowed.
 * ============================================================================
 */

import java.util.*;

public class H01_JobScheduling {

    static int brute(int[] s, int[] e, int[] p) {
        int n = s.length, best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> l = new ArrayList<>(); for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) l.add(i);
            l.sort((a, b) -> s[a] - s[b]);
            boolean ok = true; int sum = 0;
            for (int k = 0; k < l.size(); k++) { if (k > 0 && s[l.get(k)] < e[l.get(k - 1)]) { ok = false; break; } sum += p[l.get(k)]; }
            if (ok) best = Math.max(best, sum);
        }
        return best;
    }

    static int[][] sortedJobs(int[] s, int[] e, int[] p) { int n = s.length; int[][] j = new int[n][]; for (int i = 0; i < n; i++) j[i] = new int[]{s[i], e[i], p[i]}; Arrays.sort(j, (a, b) -> a[1] - b[1]); return j; }

    static int quadratic(int[] s, int[] e, int[] p) {
        int[][] j = sortedJobs(s, e, p); int n = j.length; int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) { int k = 0; for (int q = 0; q < i - 1; q++) if (j[q][1] <= j[i - 1][0]) k = q + 1; dp[i] = Math.max(dp[i - 1], j[i - 1][2] + dp[k]); }
        return dp[n];
    }

    static int jobScheduling(int[] startTime, int[] endTime, int[] profit) {
        int[][] j = sortedJobs(startTime, endTime, profit);
        int n = j.length;
        int[] ends = new int[n]; for (int i = 0; i < n; i++) ends[i] = j[i][1];
        int[] dp = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int start = j[i - 1][0];
            int lo = 0, hi = i - 1;                                    // count of jobs (among first i-1) with end <= start
            while (lo < hi) { int mid = (lo + hi + 1) >>> 1; if (ends[mid - 1] <= start) lo = mid; else hi = mid - 1; }
            dp[i] = Math.max(dp[i - 1], j[i - 1][2] + dp[lo]);
        }
        return dp[n];
    }

    public static void main(String[] args) {
        check("example 1", 120, jobScheduling(new int[]{1, 2, 3, 3}, new int[]{3, 4, 5, 6}, new int[]{50, 10, 40, 70}));
        check("example 2", 150, jobScheduling(new int[]{1, 2, 3, 4, 6}, new int[]{3, 5, 10, 6, 9}, new int[]{20, 20, 100, 70, 60}));
        check("example 3", 6, jobScheduling(new int[]{1, 1, 1}, new int[]{2, 3, 4}, new int[]{5, 6, 4}));
        Random r = new Random(379);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); int[] s = new int[n], e = new int[n], p = randArray(r, n, 1, 50);
            for (int i = 0; i < n; i++) { s[i] = r.nextInt(15); e[i] = s[i] + 1 + r.nextInt(6); }
            int want = brute(s, e, p);
            same("quadratic", want, quadratic(s, e, p));
            same("binary search", want, jobScheduling(s, e, p));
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
