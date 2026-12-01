/*
 * ============================================================================
 *  MEDIUM 03 : TRIANGLE                                       LeetCode #120
 *  https://leetcode.com/problems/triangle/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java M03_Triangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Minimum path sum from top to bottom of a triangle; from index c you may move to c or c+1 in the next
 *    row. Follow-up: O(rows) extra space.
 *      [[2],[3,4],[6,5,7],[4,1,8,3]] -> 11 (2+3+5+1)        [[-10]] -> -10
 *
 *  HOW TO THINK ABOUT IT
 *    Top-down: best(r, c) = tri[r][c] + min(best(r−1, c−1), best(r−1, c)) with edge cases at both ends,
 *    then take the min over the last row.
 *    Bottom-up is cleaner: start with the last row; for each row above,
 *        dp[c] = tri[r][c] + min(dp[c], dp[c+1])
 *    No edge cases, and the answer ends up in dp[0].
 *
 *  APPROACH 1 · ENUMERATE ALL 2^(rows−1) PATHS           Time exponential
 *  APPROACH 2 · TOP-DOWN TABLE                           Time O(rows^2)  Space O(rows^2)
 *  APPROACH 3 · BOTTOM-UP ONE ROW (best)                 Time O(rows^2)  Space O(rows)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "From the bottom, each cell's best is its value plus the smaller of its two children. Collapsing
 *     upward leaves the answer at the apex — no boundary checks, one array."
 *
 *  EDGE CASES   single row; negative numbers.
 * ============================================================================
 */

import java.util.*;

public class M03_Triangle {

    static int dfs(List<List<Integer>> t, int r, int c) { if (r == t.size() - 1) return t.get(r).get(c); return t.get(r).get(c) + Math.min(dfs(t, r + 1, c), dfs(t, r + 1, c + 1)); }

    static int topDown(List<List<Integer>> t) {
        int n = t.size(); int[][] dp = new int[n][];
        for (int r = 0; r < n; r++) {
            dp[r] = new int[r + 1];
            for (int c = 0; c <= r; c++) {
                if (r == 0) { dp[0][0] = t.get(0).get(0); continue; }
                int best = Integer.MAX_VALUE; if (c > 0) best = Math.min(best, dp[r - 1][c - 1]); if (c < r) best = Math.min(best, dp[r - 1][c]);
                dp[r][c] = t.get(r).get(c) + best;
            }
        }
        int ans = Integer.MAX_VALUE; for (int x : dp[n - 1]) ans = Math.min(ans, x); return ans;
    }

    static int minimumTotal(List<List<Integer>> triangle) {
        int n = triangle.size(); int[] dp = new int[n + 1];
        for (int r = n - 1; r >= 0; r--)
            for (int c = 0; c <= r; c++) dp[c] = triangle.get(r).get(c) + Math.min(dp[c], dp[c + 1]);
        return dp[0];
    }

    public static void main(String[] args) {
        check("example 1", 11, minimumTotal(List.of(List.of(2), List.of(3, 4), List.of(6, 5, 7), List.of(4, 1, 8, 3))));
        check("example 2", -10, minimumTotal(List.of(List.of(-10))));
        Random r = new Random(495);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10); List<List<Integer>> tri = new ArrayList<>();
            for (int i = 0; i < n; i++) { List<Integer> row = new ArrayList<>(); for (int x : randArray(r, i + 1, -9, 9)) row.add(x); tri.add(row); }
            int want = dfs(tri, 0, 0);
            same("top-down", want, topDown(tri)); same("bottom-up", want, minimumTotal(tri));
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
