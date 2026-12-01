/*
 * ============================================================================
 *  HARD 01 : SHORTEST BRIDGE                                  LeetCode #934
 *  https://leetcode.com/problems/shortest-bridge/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java H01_ShortestBridge.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid with EXACTLY two islands (4-connected 1s). Minimum number of 0s to flip to connect
 *    them.
 *      [[0,1],[1,0]] -> 1       [[0,1,0],[0,0,0],[0,0,1]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Flood island A with DFS and put ALL its cells in the queue at distance 0 (multi-source).
 *    BFS outward over water; the level at which island B is first touched is the number of zeros
 *    to flip.
 *    Brute: for every cell of A and every cell of B, Manhattan distance - 1 (water flips needed
 *    along a straight-ish path — valid because flipping is allowed on any cell, and every cell in
 *    between can be flipped) -> min over pairs. O(|A| · |B|).
 *
 *  APPROACH 1 · MIN MANHATTAN OVER ALL CELL PAIRS        Time O(|A| · |B|) up to O(n^4)
 *  APPROACH 2 · DFS ISLAND A + MULTI-SOURCE BFS (best)   Time O(n^2)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Any cell path can be built by flipping water, so the cost between two land cells is
 *            their Manhattan distance minus one; take the minimum over pairs."
 *    BFS:   "Mark the first island and seed a BFS with all of its cells. Expand ring by ring through
 *            water; the ring that first hits the other island equals the bridge length."
 *
 *  EDGE CASES   islands touching diagonally -> 1.
 * ============================================================================
 */

import java.util.*;

public class H01_ShortestBridge {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static List<int[]> island(int[][] g, int r, int c, boolean[][] seen) {
        List<int[]> cells = new ArrayList<>();
        Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c}); seen[r][c] = true;
        while (!st.isEmpty()) {
            int[] p = st.pop(); cells.add(p);
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < g.length && b >= 0 && b < g.length && g[a][b] == 1 && !seen[a][b]) { seen[a][b] = true; st.push(new int[]{a, b}); } }
        }
        return cells;
    }

    static int brute(int[][] g) {
        int n = g.length; boolean[][] seen = new boolean[n][n]; List<List<int[]>> isl = new ArrayList<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g[r][c] == 1 && !seen[r][c]) isl.add(island(g, r, c, seen));
        int best = Integer.MAX_VALUE;
        for (int[] a : isl.get(0)) for (int[] b : isl.get(1)) best = Math.min(best, Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) - 1);
        return best;
    }

    static int shortestBridge(int[][] grid) {
        int n = grid.length;
        boolean[][] seen = new boolean[n][n];
        Deque<int[]> q = new ArrayDeque<>();
        outer:
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (grid[r][c] == 1) { q.addAll(island(grid, r, c, seen)); break outer; }
        for (int dist = 0; !q.isEmpty(); dist++)
            for (int k = q.size(); k > 0; k--) {
                int[] p = q.poll();
                for (int[] d : D) {
                    int a = p[0] + d[0], b = p[1] + d[1];
                    if (a < 0 || a >= n || b < 0 || b >= n || seen[a][b]) continue;
                    if (grid[a][b] == 1) return dist;                     // touched the second island
                    seen[a][b] = true; q.add(new int[]{a, b});
                }
            }
        return -1;
    }

    public static void main(String[] args) {
        check("example 1", 1, shortestBridge(new int[][]{{0, 1}, {1, 0}}));
        check("example 2", 2, shortestBridge(new int[][]{{0, 1, 0}, {0, 0, 0}, {0, 0, 1}}));
        check("example 3", 1, shortestBridge(new int[][]{{1, 1, 1, 1, 1}, {1, 0, 0, 0, 1}, {1, 0, 1, 0, 1}, {1, 0, 0, 0, 1}, {1, 1, 1, 1, 1}}));
        Random r = new Random(283);
        int done = 0;
        while (done < 300) {
            int n = 2 + r.nextInt(6);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(3) == 0 ? 1 : 0;
            boolean[][] seen = new boolean[n][n]; int islands = 0;
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (g[i][j] == 1 && !seen[i][j]) { islands++; island(g, i, j, seen); }
            if (islands != 2) continue;                                  // LC guarantees exactly two islands
            same("random", brute(g), shortestBridge(g));
            done++;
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
