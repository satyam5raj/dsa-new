/*
 * ============================================================================
 *  HARD 01 : REMOVE MAX NUMBER OF EDGES TO KEEP GRAPH FULLY TRAVERSABLE   LeetCode #1579
 *  https://leetcode.com/problems/remove-max-number-of-edges-to-keep-graph-fully-traversable/
 *  Stage 7 · Pattern 72 · Union Find
 *  Run:  java H01_RemoveMaxEdges.java
 * ============================================================================
 *
 *  PROBLEM
 *    Edge types: 1 = Alice only, 2 = Bob only, 3 = both. Remove as many edges as possible so that
 *    both Alice and Bob can still reach every node from any node. Return the max removed, or -1 if
 *    already impossible.
 *      n 4, [[3,1,2],[3,2,3],[1,1,3],[1,2,4],[1,1,2],[2,3,4]] -> 2
 *
 *  HOW TO THINK ABOUT IT
 *    Keep the fewest edges: each person needs a spanning tree (n - 1 useful edges). A type-3 edge
 *    helps BOTH, so it's always at least as good as a single-person edge -> use type 3 first
 *    (union in both DSUs), then type 1 in Alice's DSU, type 2 in Bob's DSU. Count edges that
 *    actually merged something; answer = total - used, if both DSUs end connected.
 *
 *  APPROACH 1 · TRY SUBSETS OF EDGES TO KEEP (tiny)      Time O(2^E · E)
 *  APPROACH 2 · TWO DSUs, SHARED EDGES FIRST (best)      Time O(E α(n))
 *
 *  WHY THE ORDER IS RIGHT
 *    If a type-3 edge joins two components, using it instead of a type-1 (and a type-2) edge never
 *    needs more edges; taking it first can only reduce the total kept.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Choose which edges to keep and check both people stay connected."
 *    Greedy:"Two union-finds. Shared edges first, counted once if they help either; then each
 *            person's own edges. Kept edges are those that merged components; the rest can go.
 *            If either structure isn't fully connected, return −1."
 *
 *  EDGE CASES   n = 1 (remove everything); one person disconnected -> -1.
 * ============================================================================
 */

import java.util.*;

public class H01_RemoveMaxEdges {

    static class DSU {
        int[] p; int comps;
        DSU(int n) { p = new int[n + 1]; for (int i = 0; i <= n; i++) p[i] = i; comps = n; }
        int find(int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }
        boolean union(int a, int b) { a = find(a); b = find(b); if (a == b) return false; p[a] = b; comps--; return true; }
    }

    static int brute(int n, int[][] edges) {
        int E = edges.length, best = -1;
        for (int mask = 0; mask < (1 << E); mask++) {
            DSU a = new DSU(n), b = new DSU(n);
            for (int i = 0; i < E; i++) if ((mask >> i & 1) == 1) {
                if (edges[i][0] != 2) a.union(edges[i][1], edges[i][2]);
                if (edges[i][0] != 1) b.union(edges[i][1], edges[i][2]);
            }
            if (a.comps == 1 && b.comps == 1) best = Math.max(best, E - Integer.bitCount(mask));
        }
        return best;
    }

    static int maxNumEdgesToRemove(int n, int[][] edges) {
        DSU alice = new DSU(n), bob = new DSU(n);
        int used = 0;
        for (int[] e : edges) if (e[0] == 3) {
            boolean a = alice.union(e[1], e[2]), b = bob.union(e[1], e[2]);
            if (a || b) used++;
        }
        for (int[] e : edges) {
            if (e[0] == 1 && alice.union(e[1], e[2])) used++;
            if (e[0] == 2 && bob.union(e[1], e[2])) used++;
        }
        if (alice.comps != 1 || bob.comps != 1) return -1;
        return edges.length - used;
    }

    public static void main(String[] args) {
        check("example 1", 2, maxNumEdgesToRemove(4, new int[][]{{3, 1, 2}, {3, 2, 3}, {1, 1, 3}, {1, 2, 4}, {1, 1, 2}, {2, 3, 4}}));
        check("example 2", 0, maxNumEdgesToRemove(4, new int[][]{{3, 1, 2}, {3, 2, 3}, {1, 1, 4}, {2, 1, 4}}));
        check("example 3", -1, maxNumEdgesToRemove(4, new int[][]{{3, 2, 3}, {1, 1, 2}, {2, 3, 4}}));
        Random r = new Random(305);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(4), E = r.nextInt(9);
            Set<List<Integer>> s = new HashSet<>();
            for (int k = 0; k < E; k++) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a != b) s.add(List.of(1 + r.nextInt(3), Math.min(a, b), Math.max(a, b))); }
            int[][] e = s.stream().map(x -> new int[]{x.get(0), x.get(1), x.get(2)}).toArray(int[][]::new);
            same("random", brute(n, e), maxNumEdgesToRemove(n, e));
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
