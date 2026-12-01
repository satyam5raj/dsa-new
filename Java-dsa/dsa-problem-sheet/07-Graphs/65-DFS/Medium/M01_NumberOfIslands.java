/*
 * ============================================================================
 *  MEDIUM 01 : NUMBER OF ISLANDS                              LeetCode #200
 *  https://leetcode.com/problems/number-of-islands/
 *  Stage 7 · Pattern 65 · DFS
 *  Run:  java M01_NumberOfIslands.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count islands ('1' regions, 4-connected) in a grid of '1'/'0'.
 *      ["11000","11000","00100","00011"] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Scan cells; each unvisited land cell starts a NEW island: count++ and DFS-sink the whole
 *    island so it isn't counted again.
 *    Union-find view: union adjacent land cells; islands = number of distinct roots among land.
 *
 *  APPROACH 1 · DFS SINK PER UNVISITED LAND (pattern)    Time O(RC)  Space O(RC) stack
 *  APPROACH 2 · BFS FLOOD PER ISLAND                     Time O(RC)  Space O(min(R,C)) queue-ish
 *  APPROACH 3 · UNION-FIND OVER LAND CELLS               Time O(RC α)  Space O(RC)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    DFS: "When I find land that hasn't been visited, that's a new island; DFS marks all of it."
 *    BFS: "Same, flooding with a queue instead of recursion."
 *    UF:  "Start with every land cell as its own set and decrease the count on each successful union
 *          of neighbouring land cells."
 *
 *  EDGE CASES   all water -> 0; diagonal land does NOT connect.
 * ============================================================================
 */

import java.util.*;

public class M01_NumberOfIslands {

    static char[][] copy(char[][] g) { char[][] c = new char[g.length][]; for (int i = 0; i < g.length; i++) c[i] = g[i].clone(); return c; }

    static int numIslands(char[][] grid) {
        char[][] g = copy(grid);
        int count = 0;
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g[0].length; c++) if (g[r][c] == '1') { count++; sink(g, r, c); }
        return count;
    }
    private static void sink(char[][] g, int r, int c) {
        if (r < 0 || r >= g.length || c < 0 || c >= g[0].length || g[r][c] != '1') return;
        g[r][c] = '0';
        sink(g, r + 1, c); sink(g, r - 1, c); sink(g, r, c + 1); sink(g, r, c - 1);
    }

    static int viaBFS(char[][] grid) {
        char[][] g = copy(grid); int count = 0, R = g.length, C = g[0].length;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (g[r][c] != '1') continue;
            count++; g[r][c] = '0';
            Deque<int[]> q = new ArrayDeque<>(); q.add(new int[]{r, c});
            while (!q.isEmpty()) { int[] p = q.poll(); for (int[] d : dirs) { int a = p[0] + d[0], b = p[1] + d[1]; if (a >= 0 && a < R && b >= 0 && b < C && g[a][b] == '1') { g[a][b] = '0'; q.add(new int[]{a, b}); } } }
        }
        return count;
    }

    static int[] parent; static int sets;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static void union(int a, int b) { int ra = find(a), rb = find(b); if (ra != rb) { parent[ra] = rb; sets--; } }
    static int viaUF(char[][] g) {
        int R = g.length, C = g[0].length;
        parent = new int[R * C]; sets = 0;
        for (int i = 0; i < R * C; i++) { parent[i] = i; if (g[i / C][i % C] == '1') sets++; }
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) {
            if (g[r][c] != '1') continue;
            if (r + 1 < R && g[r + 1][c] == '1') union(r * C + c, (r + 1) * C + c);
            if (c + 1 < C && g[r][c + 1] == '1') union(r * C + c, r * C + c + 1);
        }
        return sets;
    }

    static char[][] grid(String... rows) { char[][] g = new char[rows.length][]; for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray(); return g; }

    public static void main(String[] args) {
        check("example 1", 1, numIslands(grid("11110", "11010", "11000", "00000")));
        check("example 2", 3, numIslands(grid("11000", "11000", "00100", "00011")));
        Random r = new Random(244);
        for (int t = 0; t < 300; t++) {
            int R = 1 + r.nextInt(8), C = 1 + r.nextInt(8);
            String[] rows = new String[R];
            for (int i = 0; i < R; i++) rows[i] = randString(r, C, "01");
            int want = numIslands(grid(rows));
            same("bfs", want, viaBFS(grid(rows)));
            same("uf", want, viaUF(grid(rows)));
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
