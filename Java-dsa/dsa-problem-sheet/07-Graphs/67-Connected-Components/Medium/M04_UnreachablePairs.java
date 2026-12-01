/*
 * ============================================================================
 *  MEDIUM 04 : COUNT UNREACHABLE PAIRS OF NODES IN AN UNDIRECTED GRAPH   LeetCode #2316
 *  https://leetcode.com/problems/count-unreachable-pairs-of-nodes-in-an-undirected-graph/
 *  Stage 7 · Pattern 67 · Connected Components
 *  Run:  java M04_UnreachablePairs.java
 * ============================================================================
 *
 *  PROBLEM
 *    n ≤ 10^5 nodes. Number of pairs (i, j) that cannot reach each other. Answer can exceed int.
 *      n 7, [[0,2],[0,5],[2,4],[1,6],[5,4]] -> 14
 *
 *  HOW TO THINK ABOUT IT
 *    Two nodes are unreachable iff they're in DIFFERENT components. With sizes s1, s2, ...:
 *        answer = Σ s_i · (nodes already processed in other components)
 *    i.e. keep a running total `seen` of nodes in earlier components; each new component of size
 *    s adds s · seen. (Equivalently (n² - Σ s_i²) / 2.)
 *
 *        sizes 4 ({0,2,4,5}), 2 ({1,6}), 1 ({3}): 4·0 + 2·4 + 1·6 = 14
 *
 *  APPROACH 1 · REACHABILITY FOR EVERY PAIR              Time O(n^2 · (n + E))  (tiny n)
 *  APPROACH 2 · COMPONENT SIZES + RUNNING SUM (best)     Time O(n + E)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Run a search from each node and count nodes it can't reach; divide by two."
 *    Sizes: "Only component sizes matter. Every node in a new component pairs with every node of the
 *            components before it."
 *
 *  EDGE CASES   no edges -> n(n-1)/2 (needs long); fully connected -> 0.
 * ============================================================================
 */

import java.util.*;

public class M04_UnreachablePairs {

    static List<List<Integer>> adj(int n, int[][] edges) { List<List<Integer>> a = new ArrayList<>(); for (int i = 0; i < n; i++) a.add(new ArrayList<>()); for (int[] e : edges) { a.get(e[0]).add(e[1]); a.get(e[1]).add(e[0]); } return a; }

    static long brute(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges); long cnt = 0;
        for (int s = 0; s < n; s++) {
            boolean[] seen = new boolean[n]; seen[s] = true; Deque<Integer> st = new ArrayDeque<>(List.of(s));
            while (!st.isEmpty()) for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); }
            for (int v = s + 1; v < n; v++) if (!seen[v]) cnt++;
        }
        return cnt;
    }

    static long countPairs(int n, int[][] edges) {
        List<List<Integer>> a = adj(n, edges);
        boolean[] seen = new boolean[n];
        long answer = 0, before = 0;
        for (int s = 0; s < n; s++) {
            if (seen[s]) continue;
            long size = 0;
            Deque<Integer> st = new ArrayDeque<>(List.of(s)); seen[s] = true;
            while (!st.isEmpty()) { size++; for (int v : a.get(st.pop())) if (!seen[v]) { seen[v] = true; st.push(v); } }
            answer += size * before;
            before += size;
        }
        return answer;
    }

    public static void main(String[] args) {
        check("example 1", 0L, countPairs(3, new int[][]{{0, 1}, {0, 2}, {1, 2}}));
        check("example 2", 14L, countPairs(7, new int[][]{{0, 2}, {0, 5}, {2, 4}, {1, 6}, {5, 4}}));
        check("no edges, n=100000", 4999950000L, countPairs(100000, new int[][]{}));
        Random r = new Random(266);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12), m = r.nextInt(n + 2);
            int[][] e = new int[m][];
            for (int i = 0; i < m; i++) e[i] = new int[]{r.nextInt(n), r.nextInt(n)};
            same("random", brute(n, e), countPairs(n, e));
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
