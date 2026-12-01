/*
 * ============================================================================
 *  MEDIUM 04 : PACIFIC ATLANTIC WATER FLOW                    LeetCode #417
 *  https://leetcode.com/problems/pacific-atlantic-water-flow/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java M04_PacificAtlantic.java
 * ============================================================================
 *
 *  PROBLEM
 *    Heights grid; Pacific touches the top and left edges, Atlantic the bottom and right.
 *    Water flows to a neighbour with height <= current. Return cells that can reach BOTH oceans.
 *
 *  HOW TO THINK ABOUT IT
 *    Brute: DFS downhill from every cell -> O((RC)^2).
 *    Reverse: start from each ocean's border cells and climb UPHILL (to neighbours with height
 *    >= current). Everything reached can flow down to that ocean. Do it for both oceans;
 *    answer = intersection. Two traversals, O(RC).
 *
 *  APPROACH 1 · DFS FROM EVERY CELL                      Time O((RC)^2)
 *  APPROACH 2 · REVERSE DFS FROM BOTH OCEANS (best)      Time O(RC)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each cell, follow downhill moves and see which ocean borders I can touch."
 *    Rev:   "Flip the direction: from the Pacific border, walk to neighbours that are at least as high
 *            — those cells drain into the Pacific. Same for the Atlantic. Return cells marked by both."
 *
 *  EDGE CASES   single row/column (every cell touches both); flat grid.
 * ============================================================================
 */

import java.util.*;

public class M04_PacificAtlantic {

    static List<List<Integer>> brute(int[][] h) {
        int R = h.length, C = h[0].length;
        List<List<Integer>> res = new ArrayList<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            boolean[][] seen = new boolean[R][C]; boolean pac = false, atl = false;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c}); seen[r][c] = true;
            while (!st.isEmpty()) {
                int[] p = st.pop();
                if (p[0] == 0 || p[1] == 0) pac = true;
                if (p[0] == R - 1 || p[1] == C - 1) atl = true;
                int[][] nb = {{p[0] + 1, p[1]}, {p[0] - 1, p[1]}, {p[0], p[1] + 1}, {p[0], p[1] - 1}};
                for (int[] x : nb) if (x[0] >= 0 && x[0] < R && x[1] >= 0 && x[1] < C && !seen[x[0]][x[1]] && h[x[0]][x[1]] <= h[p[0]][p[1]]) { seen[x[0]][x[1]] = true; st.push(x); }
            }
            if (pac && atl) res.add(List.of(r, c));
        }
        return res;
    }

    static List<List<Integer>> pacificAtlantic(int[][] heights) {
        int R = heights.length, C = heights[0].length;
        boolean[][] pac = new boolean[R][C], atl = new boolean[R][C];
        for (int r = 0; r < R; r++) { climb(heights, r, 0, pac); climb(heights, r, C - 1, atl); }
        for (int c = 0; c < C; c++) { climb(heights, 0, c, pac); climb(heights, R - 1, c, atl); }
        List<List<Integer>> res = new ArrayList<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (pac[r][c] && atl[r][c]) res.add(List.of(r, c));
        return res;
    }
    private static void climb(int[][] h, int r, int c, boolean[][] seen) {
        if (seen[r][c]) return;
        seen[r][c] = true;
        int[][] nb = {{r + 1, c}, {r - 1, c}, {r, c + 1}, {r, c - 1}};
        for (int[] x : nb)
            if (x[0] >= 0 && x[0] < h.length && x[1] >= 0 && x[1] < h[0].length && h[x[0]][x[1]] >= h[r][c]) climb(h, x[0], x[1], seen);
    }

    public static void main(String[] args) {
        int[][] ex = {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}};
        check("example 1", List.of(List.of(0, 4), List.of(1, 3), List.of(1, 4), List.of(2, 2), List.of(3, 0), List.of(3, 1), List.of(4, 0)), pacificAtlantic(ex));
        check("example 2", List.of(List.of(0, 0)), pacificAtlantic(new int[][]{{1}}));
        Random r = new Random(247);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(6), C = 1 + r.nextInt(6);
            int[][] h = new int[R][C];
            for (int[] row : h) for (int j = 0; j < C; j++) row[j] = r.nextInt(5);
            same("random", brute(h), pacificAtlantic(h));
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
