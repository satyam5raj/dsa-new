/*
 * ============================================================================
 *  HARD 02 : MAXIMUM NUMBER OF ACHIEVABLE TRANSFER REQUESTS   LeetCode #1601
 *  https://leetcode.com/problems/maximum-number-of-achievable-transfer-requests/
 *  Stage 4 · Pattern 33 · Subsets
 *  Run:  java H02_MaxTransferRequests.java
 * ============================================================================
 *
 *  PROBLEM
 *    n buildings, requests[i] = [from, to] (an employee moves from -> to). Choose a
 *    subset of requests such that every building's net change is 0. Maximise the
 *    number of chosen requests.  requests.length <= 16.
 *      n=5, [[0,1],[1,0],[0,1],[1,2],[2,0],[3,4]] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    m <= 16 requests -> 2^16 = 65536 subsets: enumerating subsets is feasible.
 *    A subset is valid if, after applying all its requests, every building's
 *    balance (in - out) is 0.
 *
 *    Backtracking: walk requests in order, take/skip, maintaining balance[] in place
 *    (apply on take, undo on return). Prune: if taken + remaining <= best, stop.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every bitmask, rebuild balances, check -> O(2^m · (m + n)).
 *    2. Backtracking with incremental balances -> O(2^m · n) at the leaves.
 *    3. Prune with an upper bound (taken + remaining <= best) — big speed-up in practice.
 *    (Bonus: iterate masks by DECREASING popcount and stop at the first valid one.)
 *
 *  APPROACH 1 · BRUTE FORCE — every bitmask               Time O(2^m · (m + n))
 *  APPROACH 2 · BACKTRACKING + BOUND PRUNING (best)       Time O(2^m · n) worst, far less in practice
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Balances are updated incrementally (O(1) per step instead of rebuilding), and the
 *    bound cuts every branch that can't beat the best answer found so far.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each subset of requests, compute every building's net change and keep the
 *            largest balanced subset."
 *    Back:  "Recurse over requests: taking one decrements balance[from] and increments
 *            balance[to], undone on the way back. At the end I check all balances are zero.
 *            If even taking every remaining request can't beat the best, I return early."
 *
 *  EDGE CASES   self-requests [i,i] (always safe to take); no balanced subset except empty -> 0.
 * ============================================================================
 */

import java.util.*;

public class H02_MaxTransferRequests {

    static int maximumRequestsBrute(int n, int[][] req) {
        int m = req.length, best = 0;
        for (int mask = 0; mask < (1 << m); mask++) {
            int[] bal = new int[n];
            for (int i = 0; i < m; i++) if ((mask >> i & 1) == 1) { bal[req[i][0]]--; bal[req[i][1]]++; }
            boolean ok = true;
            for (int b : bal) if (b != 0) { ok = false; break; }
            if (ok) best = Math.max(best, Integer.bitCount(mask));
        }
        return best;
    }

    static int best;
    static int maximumRequests(int n, int[][] req) {
        best = 0;
        dfs(req, 0, 0, new int[n]);
        return best;
    }
    private static void dfs(int[][] req, int i, int taken, int[] bal) {
        if (taken + (req.length - i) <= best) return;          // bound: can't beat best
        if (i == req.length) {
            for (int b : bal) if (b != 0) return;
            best = taken;
            return;
        }
        bal[req[i][0]]--; bal[req[i][1]]++;                     // take
        dfs(req, i + 1, taken + 1, bal);
        bal[req[i][0]]++; bal[req[i][1]]--;                     // undo
        dfs(req, i + 1, taken, bal);                            // skip
    }

    public static void main(String[] args) {
        check("example 1", 5, maximumRequests(5, new int[][]{{0, 1}, {1, 0}, {0, 1}, {1, 2}, {2, 0}, {3, 4}}));
        check("example 2", 3, maximumRequests(3, new int[][]{{0, 0}, {1, 2}, {2, 1}}));
        check("example 3", 4, maximumRequests(4, new int[][]{{0, 3}, {3, 1}, {1, 2}, {2, 0}}));
        Random r = new Random(7);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(5), m = 1 + r.nextInt(12);
            int[][] req = new int[m][];
            for (int i = 0; i < m; i++) req[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            same("random #" + t, maximumRequestsBrute(n, req), maximumRequests(n, req));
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
