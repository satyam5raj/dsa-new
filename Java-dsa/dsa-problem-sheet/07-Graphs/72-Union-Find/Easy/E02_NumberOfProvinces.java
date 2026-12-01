/*
 * ============================================================================
 *  EASY 02 : NUMBER OF PROVINCES  (revisited as union-find)   LeetCode #547
 *  https://leetcode.com/problems/number-of-provinces/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java E02_NumberOfProvinces.java
 *  Full write-up (DFS vs DSU): 07-Graphs/67-Connected-Components/Easy/E01_NumberOfProvinces.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Component counting with a DSU: start with n sets; each SUCCESSFUL union (two different roots)
 *    merges two sets, so components = n - successful unions. No traversal, no recursion.
 *
 *  APPROACH 1 · DFS (full write-up)                      Time O(n^2)
 *  APPROACH 2 · DSU WITH A RUNNING SET COUNT             Time O(n^2 α(n))
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Every connection that joins two different sets reduces the count by one; at the end the count
 *     is the number of provinces."
 * ============================================================================
 */

import java.util.*;

public class E02_NumberOfProvinces {

    static int viaDFS(int[][] m) {
        int n = m.length, c = 0; boolean[] seen = new boolean[n];
        for (int s = 0; s < n; s++) { if (seen[s]) continue; c++; Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true; while (!st.isEmpty()) { int u = st.pop(); for (int v = 0; v < n; v++) if (m[u][v] == 1 && !seen[v]) { seen[v] = true; st.push(v); } } }
        return c;
    }

    static int[] parent, size;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; if (size[a] < size[b]) { int t = a; a = b; b = t; } parent[b] = a; size[a] += size[b]; return true; }

    static int findCircleNum(int[][] isConnected) {
        int n = isConnected.length, sets = n;
        parent = new int[n]; size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (isConnected[i][j] == 1 && union(i, j)) sets--;
        return sets;
    }

    public static void main(String[] args) {
        check("example 1", 2, findCircleNum(new int[][]{{1, 1, 0}, {1, 1, 0}, {0, 0, 1}}));
        check("example 2", 3, findCircleNum(new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}));
        Random r = new Random(300);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[][] m = new int[n][n];
            for (int i = 0; i < n; i++) { m[i][i] = 1; for (int j = i + 1; j < n; j++) if (r.nextInt(5) == 0) m[i][j] = m[j][i] = 1; }
            same("random", viaDFS(m), findCircleNum(m));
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
