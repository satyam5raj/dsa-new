/*
 * ============================================================================
 *  EASY 01 : MIN COST CLIMBING STAIRS                         LeetCode #746
 *  https://leetcode.com/problems/min-cost-climbing-stairs/
 *  Stage 9 · Pattern 91 · Memoization to Tabulation
 *  Run:  java E01_MinCostClimbingStairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    cost[i] = price of stepping on stair i; after paying you climb 1 or 2. You may start on stair 0 or 1.
 *    Minimum cost to reach the top (index n, past the last stair).
 *      [10,15,20] -> 15        [1,100,1,1,1,100,1,1,100,1] -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    reach(i) = min cost to stand on i (not yet paid for i). You arrived from i−1 (paying cost[i−1]) or
 *    from i−2 (paying cost[i−2]). reach(0) = reach(1) = 0. Answer reach(n).
 *        Memo: reach(i) recurses down to 0/1.
 *        Table: the same values filled for i = 2, 3, ..., n — each needs only i−1 and i−2, already done.
 *
 *  APPROACH 1 · PLAIN RECURSION                          Time O(φ^n)
 *  APPROACH 2 · MEMO (top-down)                          Time O(n)  Space O(n) + stack
 *  APPROACH 3 · TABLE (bottom-up)                        Time O(n)  Space O(n)
 *  APPROACH 4 · TWO VARIABLES                            Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "reach(i) = min(reach(i−1) + cost[i−1], reach(i−2) + cost[i−2]). As a memo it recurses down; as a
 *     table I just loop i upward because each entry depends on the two before it."
 *
 *  EDGE CASES   n = 2 -> min(cost[0], cost[1]).
 * ============================================================================
 */

import java.util.*;

public class E01_MinCostClimbingStairs {

    static int plain(int[] c, int i) { return i <= 1 ? 0 : Math.min(plain(c, i - 1) + c[i - 1], plain(c, i - 2) + c[i - 2]); }

    static int memo(int[] c) { Integer[] m = new Integer[c.length + 1]; return go(c, c.length, m); }
    private static int go(int[] c, int i, Integer[] m) {
        if (i <= 1) return 0;
        if (m[i] != null) return m[i];
        return m[i] = Math.min(go(c, i - 1, m) + c[i - 1], go(c, i - 2, m) + c[i - 2]);
    }

    static int minCostClimbingStairs(int[] cost) {
        int n = cost.length; int[] dp = new int[n + 1];                 // dp[0] = dp[1] = 0
        for (int i = 2; i <= n; i++) dp[i] = Math.min(dp[i - 1] + cost[i - 1], dp[i - 2] + cost[i - 2]);
        return dp[n];
    }

    static int twoVars(int[] c) { int a = 0, b = 0; for (int i = 2; i <= c.length; i++) { int x = Math.min(b + c[i - 1], a + c[i - 2]); a = b; b = x; } return b; }

    public static void main(String[] args) {
        check("example 1", 15, minCostClimbingStairs(new int[]{10, 15, 20}));
        check("example 2", 6, minCostClimbingStairs(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}));
        Random r = new Random(426);
        for (int t = 0; t < 400; t++) {
            int[] c = randArray(r, 2 + r.nextInt(15), 0, 30); int want = plain(c, c.length);
            same("memo", want, memo(c)); same("table", want, minCostClimbingStairs(c)); same("two vars", want, twoVars(c));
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
