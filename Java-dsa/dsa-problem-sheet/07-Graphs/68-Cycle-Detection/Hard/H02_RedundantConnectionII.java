/*
 * ============================================================================
 *  HARD 02 : REDUNDANT CONNECTION II                          LeetCode #685
 *  https://leetcode.com/problems/redundant-connection-ii/
 *  Stage 7 · Pattern 68 · Cycle Detection
 *  Run:  java H02_RedundantConnectionII.java
 * ============================================================================
 *
 *  PROBLEM
 *    A ROOTED tree (directed edges parent -> child, nodes 1..n) plus one extra directed edge.
 *    Return the edge to remove so the rest is a rooted tree; if several, the last in input order.
 *      [[1,2],[1,3],[2,3]] -> [2,3]        [[1,2],[2,3],[3,4],[4,1],[1,5]] -> [4,1]
 *
 *  HOW TO THINK ABOUT IT
 *    The extra edge creates one of three situations:
 *      (1) some node has TWO parents (no cycle): remove the later of its two parent edges;
 *      (2) a directed cycle and no node with two parents (the extra edge points to the root):
 *          remove the last edge of the cycle (union-find, like LC 684);
 *      (3) both: a node has two parents AND one of those parent edges is on the cycle -> remove
 *          that one.
 *    Algorithm: find node with two parents -> candidates A (earlier) and B (later). Run
 *    union-find over all edges SKIPPING B.
 *      - no cycle found  -> answer B
 *      - cycle found     -> answer A if candidates exist, else the edge that closed the cycle.
 *
 *  APPROACH 1 · TRY REMOVING EACH EDGE FROM THE BACK + VALIDATE ROOTED TREE   Time O(n^2)
 *  APPROACH 2 · TWO CANDIDATES + UNION-FIND (best)                             Time O(n α)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Remove edges from the end; the first removal leaving exactly one root, every other node
 *            with one parent, and everything reachable from the root is the answer."
 *    Smart: "Either a node has two parents, or there's a cycle, or both. Pick the two parent edges as
 *            candidates; temporarily drop the later one; if the rest is acyclic, it was the culprit,
 *            otherwise the earlier one is. With no double parent, it's the edge closing the cycle."
 *
 *  EDGE CASES   extra edge pointing to the root (pure cycle); double parent without a cycle.
 * ============================================================================
 */

import java.util.*;

public class H02_RedundantConnectionII {

    static boolean isRootedTree(int n, int[][] edges, int skip) {
        int[] par = new int[n + 1];
        List<List<Integer>> ch = new ArrayList<>(); for (int i = 0; i <= n; i++) ch.add(new ArrayList<>());
        for (int i = 0; i < edges.length; i++) {
            if (i == skip) continue;
            if (par[edges[i][1]] != 0) return false;
            par[edges[i][1]] = edges[i][0]; ch.get(edges[i][0]).add(edges[i][1]);
        }
        int root = -1;
        for (int v = 1; v <= n; v++) if (par[v] == 0) { if (root != -1) return false; root = v; }
        if (root == -1) return false;
        int cnt = 0; Deque<Integer> st = new ArrayDeque<>(List.of(root));
        while (!st.isEmpty()) { cnt++; st.addAll(ch.get(st.pop())); }
        return cnt == n;
    }
    static int[] brute(int[][] edges) {
        for (int skip = edges.length - 1; skip >= 0; skip--) if (isRootedTree(edges.length, edges, skip)) return edges[skip];
        return null;
    }

    static int[] parent;
    static int find(int x) { while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; }
    static int[] findRedundantDirectedConnection(int[][] edges) {
        int n = edges.length;
        int[] firstParentEdge = new int[n + 1];
        Arrays.fill(firstParentEdge, -1);
        int candA = -1, candB = -1;
        for (int i = 0; i < n; i++) {
            int child = edges[i][1];
            if (firstParentEdge[child] == -1) firstParentEdge[child] = i;
            else { candA = firstParentEdge[child]; candB = i; }
        }
        parent = new int[n + 1];
        for (int i = 0; i <= n; i++) parent[i] = i;
        for (int i = 0; i < n; i++) {
            if (i == candB) continue;                                 // tentatively drop the later parent edge
            int a = find(edges[i][0]), b = find(edges[i][1]);
            if (a == b) return candA != -1 ? edges[candA] : edges[i]; // cycle still there
            parent[b] = a;
        }
        return edges[candB];                                          // dropping B fixed everything
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 3}, findRedundantDirectedConnection(new int[][]{{1, 2}, {1, 3}, {2, 3}}));
        check("example 2", new int[]{4, 1}, findRedundantDirectedConnection(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 1}, {1, 5}}));
        check("both cases", new int[]{2, 1}, findRedundantDirectedConnection(new int[][]{{2, 1}, {3, 1}, {4, 2}, {1, 4}}));
        Random r = new Random(276);
        for (int t = 0; t < 400; t++) {
            int n = 3 + r.nextInt(7);
            int[] perm = new int[n]; for (int i = 0; i < n; i++) perm[i] = i + 1;
            for (int i = n - 1; i > 0; i--) { int j = r.nextInt(i + 1); int x = perm[i]; perm[i] = perm[j]; perm[j] = x; }
            List<int[]> e = new ArrayList<>();
            for (int i = 1; i < n; i++) e.add(new int[]{perm[r.nextInt(i)], perm[i]});   // rooted at perm[0]
            int u, v;
            Set<Long> exist = new HashSet<>(); for (int[] x : e) exist.add((long) x[0] * 100 + x[1]);
            do { u = 1 + r.nextInt(n); v = 1 + r.nextInt(n); } while (u == v || exist.contains((long) u * 100 + v));
            e.add(new int[]{u, v});
            Collections.shuffle(e, r);
            int[][] edges = e.toArray(new int[0][]);
            same("random", brute(edges), findRedundantDirectedConnection(edges));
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
