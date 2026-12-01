/*
 * ============================================================================
 *  MEDIUM 02 : KTH ANCESTOR OF A TREE NODE  (revisited as binary lifting)   LeetCode #1483
 *  https://leetcode.com/problems/kth-ancestor-of-a-tree-node/
 *  Stage 10 · Pattern 119 · Sparse Table
 *  Run:  java M02_KthAncestor.java
 *  Full write-up (walk parents, binary lifting, DFS order): 05-Trees-and-BST/48-Lowest-Common-Ancestor/Hard/H01_KthAncestor.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Binary lifting IS a sparse table over "parent" applied 2^j times: up[j][v] = up[j−1][ up[j−1][v] ].
 *    To jump k, decompose k into powers of two and jump along each set bit. O(n log n) build, O(log n) query.
 *      TreeAncestor(7, [-1,0,0,1,1,2,2]): getKthAncestor(3,1) = 1, (5,2) = 0, (6,3) = -1
 *
 *  APPROACH 1 · FOLLOW PARENTS k TIMES                   Time O(k) per query
 *  APPROACH 2 · BINARY LIFTING TABLE                     Time O(log n) per query, O(n log n) build
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "I precompute each node's 1st, 2nd, 4th, 8th... ancestor — each from the previous level twice. A k-step
 *     jump is one table jump per set bit of k."
 * ============================================================================
 */

import java.util.*;

public class M02_KthAncestor {

    static int walk(int[] parent, int node, int k) { while (k-- > 0 && node != -1) node = parent[node]; return node; }

    static final class TreeAncestor {
        final int[][] up; final int LOG = 17;
        TreeAncestor(int n, int[] parent) {
            up = new int[LOG][n]; up[0] = parent.clone();
            for (int j = 1; j < LOG; j++) for (int v = 0; v < n; v++) up[j][v] = up[j - 1][v] == -1 ? -1 : up[j - 1][up[j - 1][v]];
        }
        int getKthAncestor(int node, int k) {
            for (int j = 0; j < LOG && node != -1; j++) if ((k >> j & 1) == 1) node = up[j][node];
            return k >= (1 << LOG) ? -1 : node;
        }
    }

    public static void main(String[] args) {
        int[] p = {-1, 0, 0, 1, 1, 2, 2}; TreeAncestor ta = new TreeAncestor(7, p);
        check("(3,1)", 1, ta.getKthAncestor(3, 1)); check("(5,2)", 0, ta.getKthAncestor(5, 2)); check("(6,3)", -1, ta.getKthAncestor(6, 3));
        Random r = new Random(631);
        for (int t = 0; t < 200; t++) {
            int n = 1 + r.nextInt(40); int[] par = new int[n]; par[0] = -1; for (int v = 1; v < n; v++) par[v] = r.nextInt(v);
            TreeAncestor a = new TreeAncestor(n, par);
            for (int q = 0; q < 8; q++) { int v = r.nextInt(n), k = 1 + r.nextInt(n); same("random", walk(par, v, k), a.getKthAncestor(v, k)); }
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
