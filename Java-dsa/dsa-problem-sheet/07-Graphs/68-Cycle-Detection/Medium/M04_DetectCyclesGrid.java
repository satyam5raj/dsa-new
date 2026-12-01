/*
 * ============================================================================
 *  MEDIUM 04 : DETECT CYCLES IN 2D GRID                       LeetCode #1559
 *  https://leetcode.com/problems/detect-cycles-in-2d-grid/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java M04_DetectCyclesGrid.java
 * ============================================================================
 *
 *  PROBLEM
 *    Grid of letters. Is there a cycle of length >= 4 made of the SAME letter, moving 4-way, never
 *    immediately going back to the previous cell?
 *      [["a","a","a","a"],["a","b","b","a"],["a","b","b","a"],["a","a","a","a"]] -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Undirected graph: cells are nodes, edges join equal adjacent letters. In a grid any cycle
 *    automatically has length >= 4. So: "does this undirected graph contain a cycle?"
 *      - DFS with the parent cell: a visited neighbour that isn't the parent -> cycle.
 *      - Union-find: for each cell, union with its RIGHT and DOWN equal neighbours (each edge
 *        once); a union of two cells already connected -> cycle.
 *
 *  APPROACH 1 · DFS WITH PARENT CELL                     Time O(RC)  Space O(RC)
 *  APPROACH 2 · UNION-FIND ON EQUAL NEIGHBOURS (best)    Time O(RC α)  no recursion
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "Treat equal adjacent letters as edges. During DFS, reaching a visited cell other than the
 *          one I came from closes a cycle."
 *    UF:  "Add each edge once (right and down). If both cells already share a root, the edge closes a
 *          cycle."
 *
 *  EDGE CASES   a 2x2 block of equal letters is a cycle of length 4.
 * ============================================================================
 */

import java.util.*;

public class M04_DetectCyclesGrid {

    static boolean viaDFS(char[][] g) {
        int R = g.length, C = g[0].length;
        boolean[][] seen = new boolean[R][C];
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (seen[r][c]) continue;
            Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{r, c, -1, -1}); seen[r][c] = true;
            while (!st.isEmpty()) {
                int[] p = st.pop();
                for (int[] d : D) {
                    int a = p[0] + d[0], b = p[1] + d[1];
                    if (a < 0 || a >= R || b < 0 || b >= C || g[a][b] != g[p[0]][p[1]] || (a == p[2] && b == p[3])) continue;
                    if (seen[a][b]) return true;
                    seen[a][b] = true; st.push(new int[]{a, b, p[0], p[1]});
                }
            }
        }
        return false;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean containsCycle(char[][] grid) {
        int R = grid.length, C = grid[0].length;
        parent = new int[R * C];
        for (int i = 0; i < R * C; i++) parent[i] = i;
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            int[][] nb = {{r + 1, c}, {r, c + 1}};
            for (int[] x : nb) {
                if (x[0] >= R || x[1] >= C || grid[x[0]][x[1]] != grid[r][c]) continue;
                int a = find(r * C + c), b = find(x[0] * C + x[1]);
                if (a == b) return true;
                parent[a] = b;
            }
        }
        return false;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("example 1", true, containsCycle(grid("aaaa", "abba", "abba", "aaaa")));
        check("example 2", true, containsCycle(grid("ccca", "cdcc", "ccec", "fccc")));
        check("example 3", false, containsCycle(grid("abb", "bzb", "bba")));
        Random r = new Random(274);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(5), C = 1 + r.nextInt(5);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "ab");
            same("random", viaDFS(grid(rows)), containsCycle(grid(rows)));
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
