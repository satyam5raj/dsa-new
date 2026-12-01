/*
 * ============================================================================
 *  MEDIUM 01 : REDUNDANT CONNECTION  (revisited as union-find)   LeetCode #684
 *  https://leetcode.com/problems/redundant-connection/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java M01_RedundantConnection.java
 *  Full write-up (brute removal, DFS, DSU): 07-Graphs/68-Cycle-Detection/Medium/M02_RedundantConnection.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The DSU's union() returning false ("already in the same set") is exactly "this edge closes a
 *    cycle". Make union return a boolean and the solution is one line in the loop. Here compared to a
 *    DFS-before-insert solution.
 *
 *  APPROACH 1 · DFS REACHABILITY BEFORE EACH INSERT      Time O(n^2)
 *  APPROACH 2 · DSU: FIRST FAILED UNION                  Time O(n α(n))
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Add edges one by one with union-find; the first edge whose endpoints already share a root is
 *     redundant, and it's the last of its cycle in input order."
 * ============================================================================
 */

import java.util.*;

public class M01_RedundantConnection {

    static int[] viaDFS(int[][] edges) {
        int n = edges.length;
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) {
            boolean[] seen = new boolean[n + 1]; Deque<Integer> st = new ArrayDeque<>(List.of(e[0])); seen[e[0]] = true;
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
            if (seen[e[1]]) return e;
            a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]);
        }
        return null;
    }

    static int[] parent, size;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; if (size[a] < size[b]) { int t = a; a = b; b = t; } parent[b] = a; size[a] += size[b]; return true; }
    static int[] findRedundantConnection(int[][] edges) {
        int n = edges.length; parent = new int[n + 1]; size = new int[n + 1];
        for (int i = 0; i <= n; i++) { parent[i] = i; size[i] = 1; }
        for (int[] e : edges) if (!union(e[0], e[1])) return e;
        return null;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 3}, findRedundantConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}));
        check("example 2", new int[]{1, 4}, findRedundantConnection(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}}));
        Random r = new Random(301);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(8); List<int[]> e = new ArrayList<>(); Set<Long> s = new HashSet<>();
            for (int v = 2; v <= n; v++) { int u = 1 + r.nextInt(v - 1); e.add(new int[]{u, v}); s.add((long) u * 100 + v); }
            int a, b; do { a = 1 + r.nextInt(n); b = 1 + r.nextInt(n); } while (a >= b || s.contains((long) a * 100 + b));
            e.add(new int[]{a, b}); Collections.shuffle(e, r);
            int[][] edges = e.toArray(new int[0][]);
            same("random", viaDFS(edges), findRedundantConnection(edges));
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
