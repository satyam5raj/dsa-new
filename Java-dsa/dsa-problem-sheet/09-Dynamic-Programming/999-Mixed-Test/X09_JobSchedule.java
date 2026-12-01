/*
 * ============================================================================
 *  MIXED 09 : MINIMUM DIFFICULTY OF A JOB SCHEDULE            LeetCode #1335
 *  https://leetcode.com/problems/minimum-difficulty-of-a-job-schedule/
 *  Stage 9 · Mixed Test   ->  PATTERN: partition DP into exactly d pieces
 *  Run:  java X09_JobSchedule.java
 * ============================================================================
 *
 *  PROBLEM
 *    Jobs in order with difficulties (n <= 300); schedule them over exactly d days (d <= 10), at least one
 *    job per day, in order. A day's difficulty = max job difficulty that day; minimise the sum. -1 if n < d.
 *      [6,5,4,3,2,1], d 2 -> 7      [9,9,9], d 4 -> -1      [1,1,1], d 3 -> 3
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Split a sequence into EXACTLY d contiguous groups, cost per group" -> dp[day][i]:
 *        dp[day][i] = min over j < i of dp[day−1][j] + max(jobs[j .. i−1])    (day's jobs are j..i−1)
 *        dp[0][0] = 0
 *    Growing the last day's block leftward keeps its max in O(1).
 *
 *  APPROACH 1 · RECURSION OVER WHERE EACH DAY ENDS       Time exponential
 *  APPROACH 2 · dp[day][i] (pattern)                     Time O(d · n^2)  Space O(n) rolling
 *  (A monotonic stack brings it to O(d · n); not needed at n = 300.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The last day takes some suffix of the first i jobs; everything before is the same problem with one
 *     fewer day. I try every start for the last day, tracking the max as I extend it."
 *
 *  EDGE CASES   n < d -> -1; d = 1 -> max of all; d = n -> sum.
 * ============================================================================
 */

import java.util.*;

public class X09_JobSchedule {

    static int plain(int[] a, int i, int d) {
        if (d == 0) return i == a.length ? 0 : Integer.MAX_VALUE / 2;
        int best = Integer.MAX_VALUE / 2, mx = 0;
        for (int j = i; j <= a.length - d; j++) { mx = Math.max(mx, a[j]); best = Math.min(best, mx + plain(a, j + 1, d - 1)); }
        return best;
    }
    static int brute(int[] a, int d) { return a.length < d ? -1 : plain(a, 0, d); }

    static int minDifficulty(int[] jobDifficulty, int d) {
        int n = jobDifficulty.length, INF = Integer.MAX_VALUE / 2;
        if (n < d) return -1;
        int[] prev = new int[n + 1]; Arrays.fill(prev, INF); prev[0] = 0;
        for (int day = 1; day <= d; day++) {
            int[] cur = new int[n + 1]; Arrays.fill(cur, INF);
            for (int i = day; i <= n; i++) {
                int mx = 0;
                for (int j = i - 1; j >= day - 1; j--) {                  // today = jobs j..i−1
                    mx = Math.max(mx, jobDifficulty[j]);
                    if (prev[j] < INF) cur[i] = Math.min(cur[i], prev[j] + mx);
                }
            }
            prev = cur;
        }
        return prev[n];
    }

    public static void main(String[] args) {
        check("example 1", 7, minDifficulty(new int[]{6, 5, 4, 3, 2, 1}, 2));
        check("example 2", -1, minDifficulty(new int[]{9, 9, 9}, 4));
        check("example 3", 3, minDifficulty(new int[]{1, 1, 1}, 3));
        Random r = new Random(555);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(10), 0, 20); int d = 1 + r.nextInt(5); same("random", brute(a, d), minDifficulty(a, d)); }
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
