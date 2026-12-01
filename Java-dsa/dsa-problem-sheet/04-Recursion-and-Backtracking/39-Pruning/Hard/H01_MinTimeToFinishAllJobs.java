/*
 * ============================================================================
 *  HARD 01 : FIND MINIMUM TIME TO FINISH ALL JOBS             LeetCode #1723
 *  https://leetcode.com/problems/find-minimum-time-to-finish-all-jobs/
 *  Stage 4 · Pattern 39 · Pruning
 *  Run:  java H01_MinTimeToFinishAllJobs.java
 * ============================================================================
 *
 *  PROBLEM
 *    Assign every job to one of k workers; a worker's time is the sum of its jobs.
 *    Minimise the maximum working time.  1 ≤ k ≤ n ≤ 12, jobs[i] ≤ 10^7.
 *      [3,2,3], k=3 -> 3          [1,2,4,7,8], k=2 -> 11  ([1,2,8] and [4,7])
 *
 *  HOW TO THINK ABOUT IT
 *    Same shape as Fair Cookies (LC 2305) but n up to 12 -> k^n = 12^12 without
 *    pruning. Two pruning strategies:
 *
 *    A) Branch-and-bound (minimise directly)
 *       - sort jobs descending,
 *       - skip a worker if its load + job >= best so far,
 *       - skip workers whose load equals one already tried (incl. "first empty only").
 *
 *    B) Binary search on the answer + feasibility backtracking (this is LC's intended
 *       "better" solution): can all jobs fit with limit T?
 *          lower bound = max(job), upper bound = sum(jobs)
 *       Feasibility check prunes even harder: capacity T is fixed, and
 *       "if placing a job into an EMPTY worker fails, no other empty worker helps"
 *       -> break, and "if a job fills a worker exactly and fails, stop" (no better fit).
 *
 *      [8,7,4,2,1], k=2, T=11:  8 -> W0 (8) ; 7 -> W1 (7) ; 4 -> W0? 12 > 11 ✗, W1 -> 11 ;
 *      2 -> W0 (10) ; 1 -> W0 (11) ✓ feasible
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. k^n brute force, too slow for 12 but the baseline.
 *    2. Branch-and-bound with sorting + symmetry.
 *    3. Binary search T + feasibility DFS with the "empty worker" break.
 *    (Also valid: subset DP O(k · 3^n), see Fair Cookies.)
 *
 *  APPROACH 1 · BRUTE FORCE — every assignment             Time O(k^n)
 *  APPROACH 2 · BRANCH-AND-BOUND + SYMMETRY                pruned exponential
 *  APPROACH 3 · BINARY SEARCH + FEASIBILITY DFS (best)     Time O(log(sum) · pruned DFS)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A fixed limit T turns "minimise" into "yes/no", which allows stronger prunes:
 *    a job that fails in an empty worker fails in every empty worker, so the whole
 *    level returns false at once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Give each job to each worker, take the min of the max load."
 *    B&B:   "Sort descending, track the best answer, never let a worker's load reach it, and
 *            skip workers with a load I've already tried for this job."
 *    BS:    "Binary search the answer between the largest job and the total. To test T, place
 *            jobs (largest first) into workers with room; if a job doesn't work even in an
 *            empty worker, give up on this branch."
 *
 *  EDGE CASES   k = n -> max job; k = 1 -> sum; many equal jobs (symmetry matters most).
 * ============================================================================
 */

import java.util.*;

public class H01_MinTimeToFinishAllJobs {

    static int brute(int[] jobs, int k) { return bruteDfs(jobs, 0, new int[k]); }
    private static int bruteDfs(int[] jobs, int i, int[] w) {
        if (i == jobs.length) { int m = 0; for (int x : w) m = Math.max(m, x); return m; }
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < w.length; j++) { w[j] += jobs[i]; best = Math.min(best, bruteDfs(jobs, i + 1, w)); w[j] -= jobs[i]; }
        return best;
    }

    static int[] desc(int[] a) { int[] c = a.clone(); Arrays.sort(c); for (int i = 0, j = c.length - 1; i < j; i++, j--) { int t = c[i]; c[i] = c[j]; c[j] = t; } return c; }

    // APPROACH 2: branch-and-bound
    static int best;
    static int branchAndBound(int[] jobs, int k) {
        int[] j = desc(jobs);
        best = Arrays.stream(j).sum();                                  // one worker does everything
        bb(j, 0, new int[k], 0);
        return best;
    }
    private static void bb(int[] jobs, int i, int[] w, int curMax) {
        if (curMax >= best) return;
        if (i == jobs.length) { best = curMax; return; }
        Set<Integer> tried = new HashSet<>();
        for (int x = 0; x < w.length; x++) {
            if (!tried.add(w[x]) || w[x] + jobs[i] >= best) continue;
            w[x] += jobs[i];
            bb(jobs, i + 1, w, Math.max(curMax, w[x]));
            w[x] -= jobs[i];
        }
    }

    // APPROACH 3: binary search on the answer + feasibility DFS
    static int minimumTimeRequired(int[] jobs, int k) {
        int[] j = desc(jobs);
        int lo = j[0], hi = Arrays.stream(j).sum();
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (fits(j, 0, new int[k], mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }
    private static boolean fits(int[] jobs, int i, int[] w, int limit) {
        if (i == jobs.length) return true;
        for (int x = 0; x < w.length; x++) {
            if (w[x] + jobs[i] <= limit) {
                w[x] += jobs[i];
                if (fits(jobs, i + 1, w, limit)) return true;
                w[x] -= jobs[i];
            }
            if (w[x] == 0) return false;                      // ✂ failed in an empty worker: all empties fail
            if (w[x] + jobs[i] == limit) return false;        // ✂ a perfect fit failed: nothing fits better
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", 3, minimumTimeRequired(new int[]{3, 2, 3}, 3));
        check("example 2", 11, minimumTimeRequired(new int[]{1, 2, 4, 7, 8}, 2));
        check("b&b example 2", 11, branchAndBound(new int[]{1, 2, 4, 7, 8}, 2));
        int[] big = {254, 256, 256, 254, 251, 256, 254, 253, 255, 251, 251, 255};   // n=12, many near-equal jobs
        check("n=12 b&b == binary search", branchAndBound(big, 10), minimumTimeRequired(big, 10));
        Random r = new Random(13);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8), k = 1 + r.nextInt(n);
            int[] jobs = randArray(r, n, 1, 20);
            int want = brute(jobs, k);
            same("b&b " + Arrays.toString(jobs) + " k=" + k, want, branchAndBound(jobs, k));
            same("binary search", want, minimumTimeRequired(jobs, k));
        }
        for (int t = 0; t < 40; t++) {                                    // full-size inputs: two fast methods agree
            int n = 12, k = 1 + r.nextInt(n);
            int[] jobs = randArray(r, n, 1, 10_000_000);
            same("n=12 #" + t, branchAndBound(jobs, k), minimumTimeRequired(jobs, k));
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
