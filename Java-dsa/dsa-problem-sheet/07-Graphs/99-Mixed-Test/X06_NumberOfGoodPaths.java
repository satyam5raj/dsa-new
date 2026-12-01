/*
 * ============================================================================
 *  MIXED 06 : NUMBER OF GOOD PATHS                            LeetCode #2421
 *  https://leetcode.com/problems/number-of-good-paths/
 *  Stage 7 · Mixed Test   ->  PATTERN: Union-Find over nodes sorted by value
 *  Run:  java X06_NumberOfGoodPaths.java
 * ============================================================================
 *
 *  PROBLEM
 *    Tree with n ≤ 3·10^4 nodes and values. A good path starts and ends at nodes with the SAME value
 *    and every node on it has value <= that value. Count good paths (single nodes count; a path and
 *    its reverse count once).
 *      vals [1,3,2,1,3], edges [[0,1],[0,2],[2,3],[2,4]] -> 6
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Max on the path is at its endpoints" -> activate nodes in INCREASING value; when processing value
 *    v, only nodes <= v are active, so any path inside an active component has max <= v. Union-find
 *    merges components; inside each component count nodes with value v: c nodes give c·(c-1)/2 paths.
 *
 *  HOW TO THINK ABOUT IT
 *    Sort edges by max(val[a], val[b]). For each distinct value v (ascending): union all edges whose
 *    max endpoint value is v; then group the nodes with value v by their root and add C(c, 2).
 *    Plus n single-node paths.
 *
 *  APPROACH 1 · DFS FROM EVERY NODE, COUNT VALID ENDPOINTS  Time O(n^2)
 *  APPROACH 2 · SORTED VALUES + UNION-FIND (best)           Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "From each node walk only through values ≤ its own and count same-valued nodes reached."
 *    DSU:   "Add nodes in increasing value. When it's value v's turn, every node already in a component
 *            is ≤ v, so any two value-v nodes in the same component form a good path. Count pairs per
 *            component, plus n single nodes."
 *
 *  EDGE CASES   all equal values -> n(n+1)/2; strictly increasing chain -> n.
 * ============================================================================
 */

import java.util.*;

public class X06_NumberOfGoodPaths {

    static long brute(int[] vals, int[][] edges) {
        int n = vals.length;
        List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>());
        for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); }
        long count = n;
        for (int s = 0; s < n; s++) {
            boolean[] seen = new boolean[n]; seen[s] = true; Deque<Integer> st = new ArrayDeque<>(List.of(s));
            while (!st.isEmpty()) { int u = st.pop(); for (int v : a.get(u)) if (!seen[v] && vals[v] <= vals[s]) { seen[v] = true; st.push(v); if (vals[v] == vals[s] && v > s) count++; } }
        }
        return count;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static long numberOfGoodPaths(int[] vals, int[][] edges) {
        int n = vals.length;
        parent = new int[n]; for (int i = 0; i < n; i++) parent[i] = i;
        int[][] e = edges.clone();
        Arrays.sort(e, Comparator.comparingInt(x -> Math.max(vals[x[0]], vals[x[1]])));
        Integer[] nodes = new Integer[n]; for (int i = 0; i < n; i++) nodes[i] = i;
        Arrays.sort(nodes, Comparator.comparingInt(i -> vals[i]));
        long good = n;
        int ei = 0;
        for (int i = 0; i < n; ) {
            int v = vals[nodes[i]], j = i;
            while (j < n && vals[nodes[j]] == v) j++;                   // nodes[i..j) have value v
            while (ei < e.length && Math.max(vals[e[ei][0]], vals[e[ei][1]]) <= v) { parent[find(e[ei][0])] = find(e[ei][1]); ei++; }
            Map<Integer, Integer> perRoot = new HashMap<>();
            for (int k = i; k < j; k++) perRoot.merge(find(nodes[k]), 1, Integer::sum);
            for (int c : perRoot.values()) good += (long) c * (c - 1) / 2;
            i = j;
        }
        return good;
    }

    public static void main(String[] args) {
        check("example 1", 6L, numberOfGoodPaths(new int[]{1, 3, 2, 1, 3}, new int[][]{{0, 1}, {0, 2}, {2, 3}, {2, 4}}));
        check("example 2", 7L, numberOfGoodPaths(new int[]{1, 1, 2, 2, 3}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {2, 4}}));
        check("example 3", 1L, numberOfGoodPaths(new int[]{1}, new int[][]{}));
        Random r = new Random(356);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12);
            int[] vals = randArray(r, n, 1, 4);
            int[][] e = new int[n - 1][]; for (int v = 1; v < n; v++) e[v - 1] = new int[]{r.nextInt(v), v};
            same("random", brute(vals, e), numberOfGoodPaths(vals, e));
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
