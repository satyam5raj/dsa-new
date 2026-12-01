/*
 * ============================================================================
 *  HARD 01 : KTH ANCESTOR OF A TREE NODE                      LeetCode #1483
 *  https://leetcode.com/problems/kth-ancestor-of-a-tree-node/
 *  Stage 5 · Pattern 48 · Lowest Common Ancestor
 *  Run:  java H01_KthAncestor.java
 * ============================================================================
 *
 *  PROBLEM
 *    Tree given by parent[] (parent[0] = -1), n ≤ 5·10^4, up to 5·10^4 queries
 *    getKthAncestor(node, k): the k-th ancestor or -1.
 *      parent [-1,0,0,1,1,2,2]: (3,1) -> 1, (5,2) -> 0, (6,3) -> -1
 *
 *  HOW TO THINK ABOUT IT
 *    Walking k parents is O(k) per query (O(n) on a chain) -> too slow overall.
 *
 *    BINARY LIFTING: precompute up[j][v] = the 2^j-th ancestor of v:
 *        up[0][v] = parent[v]
 *        up[j][v] = up[j-1][ up[j-1][v] ]     (two jumps of 2^(j-1))
 *    Any k is a sum of powers of two (its binary digits), so jump once per set bit:
 *        k = 13 = 8 + 4 + 1 -> three jumps
 *
 *        v ──2^0──> p ──2^0──> g          up[1][v] = up[0][up[0][v]] = g
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Walk parents: O(k) per query.
 *    2. Binary lifting: O(n log n) build, O(log k) per query.
 *    (This table is also the standard tool for LCA queries: lift the deeper node, then
 *     lift both while their ancestors differ.)
 *
 *  APPROACH 1 · WALK k PARENTS                           Query O(k)        Space O(1)
 *  APPROACH 2 · BINARY LIFTING (best)                    Build O(n log n), query O(log n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each precomputed jump covers 2^j steps, so k steps take at most log2(k) jumps.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Walk: "Follow parent pointers k times, stopping at −1."
 *    Lift: "Table up[j][v] = 2^j-th ancestor built from up[j−1]. For a query, for each bit set in
 *           k, jump by that power of two; if I fall off the tree (−1), return −1."
 *
 *  EDGE CASES   k larger than the depth -> -1; k = 0 isn't asked (k ≥ 1).
 * ============================================================================
 */

import java.util.*;

public class H01_KthAncestor {

    static class Walker {
        final int[] parent;
        Walker(int n, int[] parent) { this.parent = parent; }
        int getKthAncestor(int node, int k) { while (k-- > 0 && node != -1) node = parent[node]; return node; }
    }

    static class TreeAncestor {
        final int LOG = 17;                                       // 2^16 > 5 * 10^4
        final int[][] up;
        TreeAncestor(int n, int[] parent) {
            up = new int[LOG][n];
            up[0] = parent.clone();
            for (int j = 1; j < LOG; j++)
                for (int v = 0; v < n; v++)
                    up[j][v] = up[j - 1][v] == -1 ? -1 : up[j - 1][up[j - 1][v]];
        }
        int getKthAncestor(int node, int k) {
            for (int j = 0; j < LOG && node != -1; j++)
                if ((k >> j & 1) == 1) node = up[j][node];
            return k >= (1 << LOG) ? -1 : node;
        }
    }

    public static void main(String[] args) {
        TreeAncestor ta = new TreeAncestor(7, new int[]{-1, 0, 0, 1, 1, 2, 2});
        check("(3,1)", 1, ta.getKthAncestor(3, 1));
        check("(5,2)", 0, ta.getKthAncestor(5, 2));
        check("(6,3)", -1, ta.getKthAncestor(6, 3));
        int n = 50_000; int[] chain = new int[n]; chain[0] = -1;
        for (int i = 1; i < n; i++) chain[i] = i - 1;
        TreeAncestor big = new TreeAncestor(n, chain);
        check("chain (49999, 49999)", 0, big.getKthAncestor(n - 1, n - 1));
        check("chain (49999, 50000)", -1, big.getKthAncestor(n - 1, n));
        Random r = new Random(104);
        for (int t = 0; t < 100; t++) {
            int m = 1 + r.nextInt(60);
            int[] p = new int[m]; p[0] = -1;
            for (int i = 1; i < m; i++) p[i] = r.nextInt(i);
            Walker w = new Walker(m, p); TreeAncestor a = new TreeAncestor(m, p);
            for (int q = 0; q < 20; q++) { int v = r.nextInt(m), k = 1 + r.nextInt(m + 2); same("random", w.getKthAncestor(v, k), a.getKthAncestor(v, k)); }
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
