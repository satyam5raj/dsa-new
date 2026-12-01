/*
 * ============================================================================
 *  MEDIUM 01 : NUMBER OF OPERATIONS TO MAKE NETWORK CONNECTED   LeetCode #1319
 *  https://leetcode.com/problems/number-of-operations-to-make-network-connected/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java M01_MakeConnected.java
 * ============================================================================
 *
 *  PROBLEM
 *    n computers, cable connections. One operation moves an existing cable to connect any two
 *    computers. Minimum operations to connect everything, or -1.
 *      n 4, [[0,1],[0,2],[1,2]] -> 1        n 6, [[0,1],[0,2],[0,3],[1,2]] -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Connecting n nodes needs at least n - 1 cables: fewer -> -1.
 *    Otherwise there are enough spare (redundant) cables, and each operation can join two
 *    components: answer = components - 1.
 *    (Why are there enough spares? cables >= n - 1 and a forest on c components uses n - c
 *     cables, so spares = cables - (n - c) >= c - 1.)
 *
 *  APPROACH 1 · DFS COMPONENT COUNT                      Time O(n + E)
 *  APPROACH 2 · UNION-FIND COUNT (best for edge lists)   Time O(E α(n))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If there are fewer than n − 1 cables it's impossible. Otherwise every extra cable can bridge two
 *     components, so I need components − 1 moves. Count components with DFS or union-find."
 *
 *  EDGE CASES   already connected -> 0; isolated computers.
 * ============================================================================
 */

import java.util.*;

public class M01_MakeConnected {

    static int viaDFS(int n, int[][] connections) {
        if (connections.length < n - 1) return -1;
        List<List<Integer>> a = new ArrayList<>();
        for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : connections) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        boolean[] seen = new boolean[n]; int comps = 0;
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            comps++;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
        }
        return comps - 1;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int makeConnected(int n, int[][] connections) {
        if (connections.length < n - 1) return -1;
        parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        int comps = n;
        for (int[] e : connections) { int a = find(e[0]), b = find(e[1]); if (a != b) { parent[a] = b; comps--; } }
        return comps - 1;
    }

    public static void main(String[] args) {
        check("example 1", 1, makeConnected(4, new int[][]{{0, 1}, {0, 2}, {1, 2}}));
        check("example 2", 2, makeConnected(6, new int[][]{{0, 1}, {0, 2}, {0, 3}, {1, 2}, {1, 3}}));
        check("example 3", -1, makeConnected(6, new int[][]{{0, 1}, {0, 2}, {0, 3}, {1, 2}}));
        Random r = new Random(263);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10), m = r.nextInt(2 * n);
            Set<List<Integer>> s = new HashSet<>();
            for (int i = 0; i < m; i++) { int a = r.nextInt(n), b = r.nextInt(n); if (a != b) s.add(List.of(Math.min(a, b), Math.max(a, b))); }
            int[][] c = s.stream().map(x -> new int[]{x.get(0), x.get(1)}).toArray(int[][]::new);
            same("random", viaDFS(n, c), makeConnected(n, c));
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
