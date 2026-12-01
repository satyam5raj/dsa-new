/*
 * ============================================================================
 *  HARD 02 : CHERRY PICKUP                                    LeetCode #741
 *  https://leetcode.com/problems/cherry-pickup/
 *  Stage 9 · Pattern 101 · Grid DP
 *  Run:  java H02_CherryPickup.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid (n <= 50): 0 empty, 1 cherry, −1 thorn. Go from (0,0) to (n−1,n−1) moving right/down, then
 *    back moving left/up, collecting cherries (a picked cell becomes empty). Max cherries, 0 if no path.
 *      [[0,1,-1],[1,0,-1],[1,1,1]] -> 5        [[1,1,-1],[1,-1,1],[-1,1,1]] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Greedy "best first trip, then best second trip" is WRONG (main() shows a case). The return trip is
 *    just another forward trip reversed -> TWO walkers going forward TOGETHER, one step each per time
 *    k = r + c. State (k, r1, r2) gives c1 = k − r1, c2 = k − r2. If both stand on the same cell, count
 *    the cherry once.
 *        dp[k][r1][r2] = cherries(r1,c1) + cherries(r2,c2) (once if same cell)
 *                        + max over the 4 combos of previous (r1 or r1−1, r2 or r2−1)
 *
 *  APPROACH 1 · ALL PAIRS OF PATHS                       Time O(paths^2)  (tiny grids)
 *  APPROACH 2 · GREEDY TWO SEPARATE TRIPS                WRONG
 *  APPROACH 3 · TWO WALKERS dp[k][r1][r2] (best)         Time O(n^3)  Space O(n^2) rolling over k
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Optimising the trips one at a time can strand cherries, so I move two people from the start at the
 *     same pace. After k steps both are on the anti-diagonal r + c = k, so (k, r1, r2) is the state; a
 *     shared cell counts once. Each step has four combinations of who moved down vs right."
 *
 *  EDGE CASES   start/end blocked; no path -> 0.
 * ============================================================================
 */

import java.util.*;

public class H02_CherryPickup {

    static void paths(int[][] g, int r, int c, List<int[]> cur, List<List<int[]>> out) {
        int n = g.length; if (r >= n || c >= n || g[r][c] == -1) return;
        cur.add(new int[]{r, c});
        if (r == n - 1 && c == n - 1) out.add(new ArrayList<>(cur)); else { paths(g, r + 1, c, cur, out); paths(g, r, c + 1, cur, out); }
        cur.remove(cur.size() - 1);
    }
    static int brute(int[][] g) {
        List<List<int[]>> ps = new ArrayList<>(); paths(g, 0, 0, new ArrayList<>(), ps);
        int best = 0;
        for (List<int[]> a : ps) for (List<int[]> b : ps) { Set<Integer> cells = new HashSet<>(); int s = 0; for (List<int[]> p : List.of(a, b)) for (int[] x : p) if (cells.add(x[0] * 100 + x[1])) s += g[x[0]][x[1]]; best = Math.max(best, s); }
        return best;
    }

    static int greedyTwoTrips(int[][] grid) {
        int n = grid.length; int[][] g = new int[n][]; for (int i = 0; i < n; i++) g[i] = grid[i].clone();
        int total = 0;
        for (int trip = 0; trip < 2; trip++) {
            int[][] dp = new int[n][n]; for (int[] row : dp) Arrays.fill(row, -1);
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) {
                if (g[r][c] == -1) continue;
                int prev = r == 0 && c == 0 ? 0 : Math.max(r > 0 ? dp[r - 1][c] : -1, c > 0 ? dp[r][c - 1] : -1);
                if (prev >= 0) dp[r][c] = prev + g[r][c];
            }
            if (dp[n - 1][n - 1] < 0) return 0;
            total += dp[n - 1][n - 1];
            for (int r = n - 1, c = n - 1; ; ) { g[r][c] = 0; if (r == 0 && c == 0) break; if (c == 0 || (r > 0 && dp[r - 1][c] >= dp[r][c - 1])) r--; else c--; }
        }
        return total;
    }

    static int cherryPickup(int[][] grid) {
        int n = grid.length, NEG = Integer.MIN_VALUE / 2;
        int[][] dp = new int[n][n]; for (int[] row : dp) Arrays.fill(row, NEG);
        dp[0][0] = grid[0][0];
        for (int k = 1; k <= 2 * n - 2; k++) {
            int[][] nd = new int[n][n]; for (int[] row : nd) Arrays.fill(row, NEG);
            for (int r1 = Math.max(0, k - n + 1); r1 <= Math.min(n - 1, k); r1++)
                for (int r2 = Math.max(0, k - n + 1); r2 <= Math.min(n - 1, k); r2++) {
                    int c1 = k - r1, c2 = k - r2;
                    if (grid[r1][c1] == -1 || grid[r2][c2] == -1) continue;
                    int best = dp[r1][r2];                                              // both moved right
                    if (r1 > 0) best = Math.max(best, dp[r1 - 1][r2]);                  // walker 1 moved down
                    if (r2 > 0) best = Math.max(best, dp[r1][r2 - 1]);
                    if (r1 > 0 && r2 > 0) best = Math.max(best, dp[r1 - 1][r2 - 1]);
                    if (best == NEG) continue;
                    nd[r1][r2] = best + grid[r1][c1] + (r1 == r2 ? 0 : grid[r2][c2]);
                }
            dp = nd;
        }
        return Math.max(0, dp[n - 1][n - 1]);
    }

    public static void main(String[] args) {
        check("example 1", 5, cherryPickup(new int[][]{{0, 1, -1}, {1, 0, -1}, {1, 1, 1}}));
        check("example 2", 0, cherryPickup(new int[][]{{1, 1, -1}, {1, -1, 1}, {-1, 1, 1}}));
        Random r = new Random(499);
        boolean greedyFailed = false;
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(4); int[][] g = new int[n][n];
            for (int[] row : g) for (int c = 0; c < n; c++) { int x = r.nextInt(6); row[c] = x == 0 ? -1 : x <= 2 ? 1 : 0; }
            g[0][0] = Math.max(0, g[0][0]); g[n - 1][n - 1] = Math.max(0, g[n - 1][n - 1]);
            int want = brute(g);
            same("two walkers", want, cherryPickup(g));
            if (greedyTwoTrips(g) != want) greedyFailed = true;
        }
        int[][] trap = {{1, 1, 1, 0, 0}, {0, 0, 1, 0, 1}, {1, 0, 1, 0, 0}, {0, 0, 1, 0, 0}, {0, 0, 1, 1, 1}};
        check("greedy trips fail somewhere", true, greedyFailed || greedyTwoTrips(trap) != cherryPickup(trap));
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
