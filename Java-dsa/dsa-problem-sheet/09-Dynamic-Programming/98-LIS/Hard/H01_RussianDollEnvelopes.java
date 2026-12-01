/*
 * ============================================================================
 *  HARD 01 : RUSSIAN DOLL ENVELOPES  (revisited as 2-D LIS)   LeetCode #354
 *  https://leetcode.com/problems/russian-doll-envelopes/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java H01_RussianDollEnvelopes.java
 *  Full write-up (DFS, O(n^2), sort + patience): 08-Greedy/88-Greedy-with-Sorting/Hard/H02_RussianDollEnvelopes.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Two-dimensional LIS: sort by width ASCENDING so chains go left to right, and by height DESCENDING
 *    among equal widths so two envelopes with the same width can't both appear in a strictly increasing
 *    run of heights. Then plain LIS on heights (patience, lower bound).
 *      [[5,4],[6,4],[6,7],[2,3]] -> 3      [[1,1],[1,1],[1,1]] -> 1
 *    What goes wrong with height ASCENDING ties: [[1,1],[1,2]] would give 2, but equal widths don't nest.
 *
 *  APPROACH 1 · SORT + O(n^2) DP                         Time O(n^2)
 *  APPROACH 2 · SORT (w asc, h desc) + PATIENCE LIS      Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Sorting by width reduces it to LIS on heights; the descending tie-break stops same-width envelopes
 *     from chaining."
 * ============================================================================
 */

import java.util.*;

public class H01_RussianDollEnvelopes {

    static int quadratic(int[][] env) {
        int[][] e = env.clone(); Arrays.sort(e, (a, b) -> a[0] - b[0]); int n = e.length, best = 0; int[] dp = new int[n];
        for (int i = 0; i < n; i++) { dp[i] = 1; for (int j = 0; j < i; j++) if (e[j][0] < e[i][0] && e[j][1] < e[i][1]) dp[i] = Math.max(dp[i], dp[j] + 1); best = Math.max(best, dp[i]); }
        return best;
    }

    static int lis(int[][] env, boolean heightDescOnTies) {
        int[][] e = env.clone();
        Arrays.sort(e, (a, b) -> a[0] != b[0] ? a[0] - b[0] : (heightDescOnTies ? b[1] - a[1] : a[1] - b[1]));
        int[] tails = new int[e.length]; int len = 0;
        for (int[] x : e) { int lo = 0, hi = len; while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] < x[1]) lo = mid + 1; else hi = mid; } tails[lo] = x[1]; if (lo == len) len++; }
        return len;
    }
    static int maxEnvelopes(int[][] envelopes) { return lis(envelopes, true); }

    public static void main(String[] args) {
        check("example 1", 3, maxEnvelopes(new int[][]{{5, 4}, {6, 4}, {6, 7}, {2, 3}}));
        check("example 2", 1, maxEnvelopes(new int[][]{{1, 1}, {1, 1}, {1, 1}}));
        check("ascending ties overcount", 2, lis(new int[][]{{1, 1}, {1, 2}}, false));
        Random r = new Random(475);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(10); int[][] e = new int[n][]; for (int i = 0; i < n; i++) e[i] = new int[]{1 + r.nextInt(5), 1 + r.nextInt(5)}; same("random", quadratic(e), maxEnvelopes(e)); }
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
