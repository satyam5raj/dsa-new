/*
 * ============================================================================
 *  HARD 02 : RUSSIAN DOLL ENVELOPES                           LeetCode #354
 *  https://leetcode.com/problems/russian-doll-envelopes/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java H02_RussianDollEnvelopes.java
 * ============================================================================
 *
 *  PROBLEM
 *    envelopes[i] = [w, h]. One fits in another iff BOTH w and h are strictly smaller. Max number of
 *    nested envelopes. n up to 10^5.
 *      [[5,4],[6,4],[6,7],[2,3]] -> 3   ([2,3] -> [5,4] -> [6,7])      [[1,1],[1,1],[1,1]] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Sort by width ascending; now any chain goes left to right, and we need strictly increasing heights:
 *    Longest Increasing Subsequence on h. The catch: equal widths must NOT chain. Sort equal widths by
 *    height DESCENDING — then within one width the heights decrease, so a strictly increasing
 *    subsequence can pick at most one of them.
 *    LIS in O(n log n): tails[len] = smallest possible tail of an increasing subsequence of length len+1;
 *    each h replaces the first tail >= h (lower bound).
 *
 *  APPROACH 1 · DFS OVER CHAINS                          exponential
 *  APPROACH 2 · SORT + O(n^2) LIS DP                     Time O(n^2)   (TLE at 10^5)
 *  APPROACH 3 · SORT (w asc, h desc) + PATIENCE LIS (best) Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "After sorting by width the problem is LIS on heights. The trick is the tie-break: equal widths
 *     sorted by height descending, so two envelopes of the same width can never both be in an increasing
 *     run. Then the standard binary-search LIS."
 *
 *  EDGE CASES   all identical -> 1; same width different heights; same height different widths.
 * ============================================================================
 */

import java.util.*;

public class H02_RussianDollEnvelopes {

    static int dfs(int[][] e, int last) {
        int best = 0;
        for (int i = 0; i < e.length; i++) if (last < 0 || (e[i][0] > e[last][0] && e[i][1] > e[last][1])) best = Math.max(best, 1 + dfs(e, i));
        return best;
    }

    static int quadratic(int[][] env) {
        int[][] e = env.clone(); Arrays.sort(e, (a, b) -> a[0] - b[0]);
        int n = e.length, best = 0; int[] dp = new int[n];
        for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (e[j][0] < e[i][0] && e[j][1] < e[i][1]) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
        return best;
    }

    static int maxEnvelopes(int[][] envelopes) {
        int[][] e = envelopes.clone();
        Arrays.sort(e, (a, b) -> a[0] != b[0] ? a[0] - b[0] : b[1] - a[1]);
        int[] tails = new int[e.length]; int len = 0;
        for (int[] x : e) {
            int lo = 0, hi = len;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] < x[1]) lo = mid + 1; else hi = mid; }
            tails[lo] = x[1];
            if (lo == len) len++;
        }
        return len;
    }

    public static void main(String[] args) {
        check("example 1", 3, maxEnvelopes(new int[][]{{5, 4}, {6, 4}, {6, 7}, {2, 3}}));
        check("example 2", 1, maxEnvelopes(new int[][]{{1, 1}, {1, 1}, {1, 1}}));
        Random r = new Random(403);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(8); int[][] e = new int[n][]; for (int i = 0; i < n; i++) e[i] = new int[]{1 + r.nextInt(5), 1 + r.nextInt(5)};
            int want = dfs(e, -1);
            same("n^2", want, quadratic(e));
            same("lis", want, maxEnvelopes(e));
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
