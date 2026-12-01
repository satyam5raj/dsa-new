/*
 * ============================================================================
 *  MEDIUM 03 : TREE MATCHING                                  CSES 1130
 *  https://cses.fi/problemset/task/1130
 *  Stage 9 · Pattern 103 · Tree DP
 *  Run:  java M03_TreeMatching.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    A tree with n nodes (<= 2·10^5). Choose the maximum number of edges such that no node is an endpoint
 *    of two chosen edges (maximum matching).
 *      n 5, edges (1,2),(1,3),(3,4),(3,5) -> 2   (e.g. 1-2 and 3-4)
 *
 *  HOW TO THINK ABOUT IT
 *    Root at 1. For each node v:
 *        free[v]    = best in v's subtree with v NOT matched to a child = Σ max(free[c], used[c])
 *        used[v]    = best with v matched to ONE child c: free[v] − max(free[c], used[c]) + free[c] + 1
 *    Greedy alternative (also O(n)): process nodes leaves-first; if a node and its parent are both
 *    unmatched, match them. Matching a leaf to its parent is always safe (exchange argument).
 *
 *  APPROACH 1 · TRY ALL EDGE SUBSETS                     Time O(2^(n−1) · n)
 *  APPROACH 2 · (free, used) TREE DP, ITERATIVE          Time O(n)
 *  APPROACH 3 · GREEDY FROM THE LEAVES                   Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each node is either left free for its parent or matched with one child. If it's free, every child
 *     takes its best option; if it's matched with child c, c must be free. I pick the c whose switch
 *     costs least. I process nodes in reverse BFS order to avoid deep recursion."
 *
 *  EDGE CASES   n = 1 -> 0; star -> 1; path -> floor(n/2).
 * ============================================================================
 */

import java.util.*;

public class M03_TreeMatching {

    static int brute(int n, int[][] e) {
        int best = 0;
        for (int m = 0; m < 1 << e.length; m++) { boolean[] used = new boolean[n + 1]; boolean ok = true; for (int i = 0; i < e.length && ok; i++) if ((m >> i & 1) == 1) { if (used[e[i][0]] || used[e[i][1]]) ok = false; used[e[i][0]] = used[e[i][1]] = true; } if (ok) best = Math.max(best, Integer.bitCount(m)); }
        return best;
    }

    static int[] bfsOrder(int n, List<List<Integer>> a, int[] parent) {
        int[] order = new int[n]; int h = 0, t = 0; order[t++] = 1; parent[1] = 0;
        while (h < t) { int u = order[h++]; for (int v : a.get(u)) if (v != parent[u]) { parent[v] = u; order[t++] = v; } }
        return order;
    }
    static List<List<Integer>> adj(int n, int[][] e) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i <= n; i++) a.add(new ArrayList<>()); for (int[] x : e) { a.get(x[0]).add(x[1]); a.get(x[1]).add(x[0]); } return a; }

    static int maxMatching(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges); int[] parent = new int[n + 1]; int[] order = bfsOrder(n, a, parent);
        long[] free = new long[n + 1], used = new long[n + 1];
        for (int k = n - 1; k >= 0; k--) {
            int v = order[k]; long sum = 0, bestSwitch = Long.MIN_VALUE;
            for (int c : a.get(v)) if (c != parent[v]) { long bc = Math.max(free[c], used[c]); sum += bc; bestSwitch = Math.max(bestSwitch, free[c] + 1 - bc); }
            free[v] = sum;
            used[v] = bestSwitch == Long.MIN_VALUE ? Long.MIN_VALUE / 2 : sum + bestSwitch;
        }
        return (int) Math.max(free[1], used[1]);
    }

    static int greedy(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges); int[] parent = new int[n + 1]; int[] order = bfsOrder(n, a, parent);
        boolean[] matched = new boolean[n + 1]; int cnt = 0;
        for (int k = n - 1; k >= 1; k--) { int v = order[k], p = parent[v]; if (!matched[v] && !matched[p]) { matched[v] = matched[p] = true; cnt++; } }
        return cnt;
    }

    public static void main(String[] args) {
        int[][] sample = {{1, 2}, {1, 3}, {3, 4}, {3, 5}};
        check("CSES sample", 2, maxMatching(5, sample));
        check("CSES sample greedy", 2, greedy(5, sample));
        Random r = new Random(512);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12); int[][] e = new int[n - 1][]; for (int v = 2; v <= n; v++) e[v - 2] = new int[]{v, 1 + r.nextInt(v - 1)};
            int want = brute(n, e);
            same("dp", want, maxMatching(n, e)); same("greedy", want, greedy(n, e));
        }
        int N = 200000; int[][] path = new int[N - 1][]; for (int v = 2; v <= N; v++) path[v - 2] = new int[]{v - 1, v};
        check("path of 2·10^5", N / 2, maxMatching(N, path));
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
