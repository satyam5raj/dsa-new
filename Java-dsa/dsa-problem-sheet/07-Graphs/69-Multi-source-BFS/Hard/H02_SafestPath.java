/*
 * ============================================================================
 *  HARD 02 : FIND THE SAFEST PATH IN A GRID                   LeetCode #2812
 *  https://leetcode.com/problems/find-the-safest-path-in-a-grid/
 *  Stage 7 · Pattern 69 · Multi-source BFS
 *  Run:  java H02_SafestPath.java
 * ============================================================================
 *
 *  PROBLEM
 *    n x n grid, 1 = thief. The safeness of a path is the MINIMUM over its cells of the Manhattan
 *    distance to the nearest thief. Max safeness over paths from (0,0) to (n-1,n-1), 4-directional.
 *      [[1,0,0],[0,0,0],[0,0,1]] -> 0      [[0,0,1],[0,0,0],[0,0,0]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Step 1: safe[r][c] = distance to the nearest thief -> multi-source BFS from all thieves.
 *    Step 2: maximise the minimum safe[] along a path ("bottleneck path"):
 *      (a) binary search s: is there a path using only cells with safe >= s? (BFS check)
 *      (b) max-heap Dijkstra: always expand the cell with the largest current bottleneck;
 *          bottleneck(next) = min(bottleneck(cur), safe[next]).
 *
 *  APPROACH 1 · TRY ALL SIMPLE PATHS (tiny grids)        exponential
 *  APPROACH 2 · BFS DISTANCES + BINARY SEARCH + BFS      Time O(n^2 log n)
 *  APPROACH 3 · BFS DISTANCES + MAX-HEAP DIJKSTRA        Time O(n^2 log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Enumerate paths and compute each one's minimum safeness."
 *    BS:    "Distances from the nearest thief come from one multi-source BFS. Feasibility of 'safeness
 *            ≥ s' is monotone in s, so binary search s with a BFS restricted to safe cells."
 *    Heap:  "Like Dijkstra but maximising the minimum: pop the cell with the best bottleneck, push
 *            neighbours with min(bottleneck, their safeness)."
 *
 *  EDGE CASES   thief on start or end -> 0; n = 1.
 * ============================================================================
 */

import java.util.*;

public class H02_SafestPath {

    static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    static int[][] safety(List<List<Integer>> grid) {
        int n = grid.size();
        int[][] s = new int[n][n];
        for (int[] row : s) Arrays.fill(row, -1);
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (grid.get(r).get(c) == 1) { s[r][c] = 0; q.add(new int[]{r, c}); }
        while (!q.isEmpty()) {
            int[] p = q.poll();
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && s[a][b] < 0) { s[a][b] = s[p[0]][p[1]] + 1; q.add(new int[]{a, b}); } }
        }
        return s;
    }

    static int bestBrute;
    static int brute(List<List<Integer>> grid) {
        int[][] s = safety(grid); int n = s.length;
        bestBrute = -1;
        dfs(s, 0, 0, s[0][0], new boolean[n][n]);
        return bestBrute;
    }
    private static void dfs(int[][] s, int r, int c, int mn, boolean[][] seen) {
        int n = s.length;
        if (mn <= bestBrute) return;
        if (r == n - 1 && c == n - 1) { bestBrute = mn; return; }
        seen[r][c] = true;
        for (int[] d : D) { int a = r + d[0], b = c + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !seen[a][b]) dfs(s, a, b, Math.min(mn, s[a][b]), seen); }
        seen[r][c] = false;
    }

    static int viaBinarySearch(List<List<Integer>> grid) {
        int[][] s = safety(grid); int n = s.length;
        int lo = 0, hi = Math.min(s[0][0], s[n - 1][n - 1]);
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (reachable(s, mid)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }
    static boolean reachable(int[][] s, int need) {
        int n = s.length;
        if (s[0][0] < need) return false;
        boolean[][] seen = new boolean[n][n]; seen[0][0] = true;
        Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{0, 0});
        while (!q.isEmpty()) {
            int[] p = q.poll();
            if (p[0] == n - 1 && p[1] == n - 1) return true;
            for (int[] d : D) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !seen[a][b] && s[a][b] >= need) { seen[a][b] = true; q.add(new int[]{a, b}); } }
        }
        return false;
    }

    static int maximumSafenessFactor(List<List<Integer>> grid) {
        int[][] s = safety(grid); int n = s.length;
        boolean[][] done = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> b[0] - a[0]);   // {bottleneck, r, c}
        pq.offer(new int[]{s[0][0], 0, 0});
        while (!pq.isEmpty()) {
            int[] p = pq.poll();
            if (done[p[1]][p[2]]) continue;
            done[p[1]][p[2]] = true;
            if (p[1] == n - 1 && p[2] == n - 1) return p[0];
            for (int[] d : D) { int a = p[1] + d[0], b = p[2] + d[1]; if (a >= 0 && a < n && b >= 0 && b < n && !done[a][b]) pq.offer(new int[]{Math.min(p[0], s[a][b]), a, b}); }
        }
        return 0;
    }

    static List<List<Integer>> grid(int[][] g) { List<List<Integer>> l = new ArrayList<>(); for (int[] row : g) { List<Integer> x = new ArrayList<>(); for (int v : row) x.add(v); l.add(x); } return l; }

    public static void main(String[] args) {
        check("example 1", 0, maximumSafenessFactor(grid(new int[][]{{1, 0, 0}, {0, 0, 0}, {0, 0, 1}})));
        check("example 2", 2, maximumSafenessFactor(grid(new int[][]{{0, 0, 1}, {0, 0, 0}, {0, 0, 0}})));
        check("example 3", 2, maximumSafenessFactor(grid(new int[][]{{0, 0, 0, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}, {1, 0, 0, 0}})));
        Random r = new Random(284);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(4);
            int[][] g = new int[n][n];
            for (int[] row : g) for (int j = 0; j < n; j++) row[j] = r.nextInt(4) == 0 ? 1 : 0;
            g[r.nextInt(n)][r.nextInt(n)] = 1;                            // at least one thief
            List<List<Integer>> gl = grid(g);
            int want = brute(gl);
            same("binary search", want, viaBinarySearch(gl));
            same("max-heap", want, maximumSafenessFactor(gl));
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
