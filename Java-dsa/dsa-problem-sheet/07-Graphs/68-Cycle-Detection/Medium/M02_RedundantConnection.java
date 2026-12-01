/*
 * ============================================================================
 *  MEDIUM 02 : REDUNDANT CONNECTION                           LeetCode #684
 *  https://leetcode.com/problems/redundant-connection/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java M02_RedundantConnection.java
 * ============================================================================
 *
 *  PROBLEM
 *    A tree on nodes 1..n plus ONE extra edge (n edges total, undirected). Return an edge whose
 *    removal leaves a tree; if several, the one appearing LAST in the input.
 *      [[1,2],[1,3],[2,3]] -> [2,3]       [[1,2],[2,3],[3,4],[1,4],[1,5]] -> [1,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly one cycle exists. Add edges in order with union-find: the FIRST edge whose endpoints
 *    are already connected closes the cycle — and it's the last cycle edge in input order (all
 *    the other cycle edges were added before it). Return it.
 *    Brute: for each edge from the back, remove it and check the rest is connected (a tree).
 *
 *  APPROACH 1 · TRY REMOVING EACH EDGE (from the end)    Time O(n · (n + n))
 *  APPROACH 2 · DFS BEFORE EACH INSERTION                Time O(n^2)
 *  APPROACH 3 · UNION-FIND (best)                        Time O(n α(n))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Remove: "Drop edges from the back until the remaining graph is connected."
 *    DFS:    "Before adding edge (u, v), check if v is already reachable from u; if so it's redundant."
 *    UF:     "Union endpoints edge by edge; the first edge whose endpoints share a root is the answer."
 *
 *  EDGE CASES   the extra edge may be anywhere in the list.
 * ============================================================================
 */

import java.util.*;

public class M02_RedundantConnection {

    static int[] brute(int[][] edges) {
        int n = edges.length;
        for (int skip = n - 1; skip >= 0; skip--) {
            List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
            for (int i = 0; i < n; i++) if (i != skip) { a.get(edges[i][0]).add(edges[i][1]); a.get(edges[i][1]).add(edges[i][0]); }
            boolean[] seen = new boolean[n + 1]; Deque<Integer> st = new ArrayDeque<>(List.of(1)); seen[1] = true; int cnt = 1;
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; cnt++; st.push(v); }
            if (cnt == n) return edges[skip];
        }
        return null;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int[] findRedundantConnection(int[][] edges) {
        parent = new int[edges.length + 1];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        for (int[] e : edges) {
            int a = find(e[0]), b = find(e[1]);
            if (a == b) return e;                                     // already connected: closes the cycle
            parent[a] = b;
        }
        return null;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 3}, findRedundantConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}));
        check("example 2", new int[]{1, 4}, findRedundantConnection(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}}));
        Random r = new Random(272);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(8);
            List<int[]> e = new ArrayList<>();
            Set<Long> s = new HashSet<>();
            for (int v = 2; v <= n; v++) { int u = 1 + r.nextInt(v - 1); e.add(new int[]{u, v}); s.add((long) u * 100 + v); }
            int a, b; do { a = 1 + r.nextInt(n); b = 1 + r.nextInt(n); } while (a >= b || s.contains((long) a * 100 + b));
            e.add(new int[]{a, b});
            Collections.shuffle(e, r);
            int[][] edges = e.toArray(new int[0][]);
            same("random", brute(edges), findRedundantConnection(edges));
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
