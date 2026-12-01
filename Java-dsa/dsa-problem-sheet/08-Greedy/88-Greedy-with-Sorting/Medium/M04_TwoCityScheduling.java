/*
 * ============================================================================
 *  MEDIUM 04 : TWO CITY SCHEDULING                            LeetCode #1029
 *  https://leetcode.com/problems/two-city-scheduling/
 *  Stage 8 · Pattern 88 · Greedy with Sorting
 *  Run:  java M04_TwoCityScheduling.java
 * ============================================================================
 *
 *  PROBLEM
 *    2n people; costs[i] = [aCost, bCost]. Exactly n go to city A and n to city B. Minimum total cost.
 *      [[10,20],[30,200],[400,50],[30,20]] -> 110
 *
 *  HOW TO THINK ABOUT IT
 *    Start by sending everyone to B (Σ bCost). Moving person i to A changes the cost by (a_i − b_i).
 *    We must move exactly n people, so move the n with the SMALLEST (a − b). Equivalently: sort by a − b,
 *    first half to A, second half to B.
 *
 *  APPROACH 1 · DP dp[i][j] = min cost with j of the first i people in A   Time O(n^2)
 *  APPROACH 2 · SORT BY a − b (best)                                       Time O(n log n)
 *  APPROACH 3 · QUICKSELECT ON a − b                                       Time O(n) average
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DP:     "For each person decide A or B, tracking how many went to A."
 *    Greedy: "Relative to sending everyone to B, sending someone to A costs a − b extra (possibly negative).
 *             I need exactly n of those, so I pick the n smallest differences."
 *
 *  EDGE CASES   all differences equal; negative differences.
 * ============================================================================
 */

import java.util.*;

public class M04_TwoCityScheduling {

    static int viaDP(int[][] c) {
        int m = c.length, n = m / 2, INF = Integer.MAX_VALUE / 2;
        int[][] dp = new int[m + 1][n + 1];
        for (int[] row : dp) Arrays.fill(row, INF);
        dp[0][0] = 0;
        for (int i = 0; i < m; i++) for (int j = 0; j <= n; j++) if (dp[i][j] < INF) {
            int b = i - j;                                                            // already in B
            if (j < n) dp[i + 1][j + 1] = Math.min(dp[i + 1][j + 1], dp[i][j] + c[i][0]);
            if (b < n) dp[i + 1][j] = Math.min(dp[i + 1][j], dp[i][j] + c[i][1]);
        }
        return dp[m][n];
    }

    static int twoCitySchedCost(int[][] costs) {
        int[][] c = costs.clone();
        Arrays.sort(c, (x, y) -> (x[0] - x[1]) - (y[0] - y[1]));
        int n = c.length / 2, sum = 0;
        for (int i = 0; i < n; i++) sum += c[i][0] + c[i + n][1];
        return sum;
    }

    public static void main(String[] args) {
        check("example 1", 110, twoCitySchedCost(new int[][]{{10, 20}, {30, 200}, {400, 50}, {30, 20}}));
        check("example 2", 1859, twoCitySchedCost(new int[][]{{259, 770}, {448, 54}, {926, 667}, {184, 139}, {840, 118}, {577, 469}}));
        Random r = new Random(401);
        for (int t = 0; t < 300; t++) {
            int m = 2 * (1 + r.nextInt(5)); int[][] c = new int[m][]; for (int i = 0; i < m; i++) c[i] = new int[]{1 + r.nextInt(50), 1 + r.nextInt(50)};
            same("random", viaDP(c), twoCitySchedCost(c));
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
