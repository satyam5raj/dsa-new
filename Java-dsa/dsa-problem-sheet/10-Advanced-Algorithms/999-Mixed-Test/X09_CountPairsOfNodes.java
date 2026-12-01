/*
 * ============================================================================
 *  MIXED 09 : COUNT PAIRS OF NODES                            LeetCode #1782
 *  https://leetcode.com/problems/count-pairs-of-nodes/
 *  Stage 10 · Mixed Test   ->  PATTERN: counting + two pointers (looks like graphs)
 *  Run:  java X09_CountPairsOfNodes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Undirected multigraph (n <= 2·10^4 nodes, 10^5 edges). incident(a, b) = number of edges touching a or b.
 *    For each query q (<= 20 queries), count pairs a < b with incident(a, b) > q.
 *      n 4, edges [[1,2],[2,4],[1,3],[2,3],[2,1]], queries [2,3] -> [6,5]
 *
 *  SIGNAL YOU SHOULD SPOT
 *    incident(a, b) = deg[a] + deg[b] − shared(a, b). Ignoring `shared`, counting pairs with
 *    deg[a] + deg[b] > q is a SORTED TWO-POINTER count — no graph traversal at all. Then correct only the
 *    pairs that actually share edges (at most #edges distinct pairs): if deg-sum > q but
 *    deg-sum − shared <= q, subtract one.
 *
 *  APPROACH 1 · ALL PAIRS PER QUERY                      Time O(q · n^2)
 *  APPROACH 2 · SORTED DEGREES + TWO POINTERS + FIX SHARED PAIRS (pattern)   Time O(q · (n + E))
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The count is degrees added minus the edges between the two nodes. I count pairs by degree sum with two
 *     pointers on sorted degrees, and then fix the over-count for the few pairs that are actually connected."
 *
 *  EDGE CASES   multi-edges between the same pair; q larger than any degree sum -> 0.
 * ============================================================================
 */

import java.util.*;

public class X09_CountPairsOfNodes {

    static int[] brute(int n, int[][] edges, int[] queries) {
        int[] out = new int[queries.length];
        for (int k = 0; k < queries.length; k++) for (int a = 1; a <= n; a++) for (int b = a + 1; b <= n; b++) { int c = 0; for (int[] e : edges) if (e[0] == a || e[1] == a || e[0] == b || e[1] == b) c++; if (c > queries[k]) out[k]++; }
        return out;
    }

    static int[] countPairs(int n, int[][] edges, int[] queries) {
        int[] deg = new int[n + 1]; Map<Long, Integer> shared = new HashMap<>();
        for (int[] e : edges) { deg[e[0]]++; deg[e[1]]++; int a = Math.min(e[0], e[1]), b = Math.max(e[0], e[1]); shared.merge((long) a * (n + 1) + b, 1, Integer::sum); }
        int[] sorted = Arrays.copyOfRange(deg, 1, n + 1); Arrays.sort(sorted);
        int[] out = new int[queries.length];
        for (int k = 0; k < queries.length; k++) {
            int q = queries[k], cnt = 0;
            for (int lo = 0, hi = n - 1; lo < hi; ) { if (sorted[lo] + sorted[hi] > q) { cnt += hi - lo; hi--; } else lo++; }
            for (Map.Entry<Long, Integer> e : shared.entrySet()) {
                int a = (int) (e.getKey() / (n + 1)), b = (int) (e.getKey() % (n + 1)), s = deg[a] + deg[b];
                if (s > q && s - e.getValue() <= q) cnt--;
            }
            out[k] = cnt;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", "[6, 5]", Arrays.toString(countPairs(4, new int[][]{{1, 2}, {2, 4}, {1, 3}, {2, 3}, {2, 1}}, new int[]{2, 3})));
        check("example 2", "[10, 10, 9, 8, 6]", Arrays.toString(countPairs(5, new int[][]{{1, 5}, {1, 5}, {3, 4}, {2, 5}, {1, 3}, {5, 1}, {2, 3}, {2, 5}}, new int[]{1, 2, 3, 4, 5})));
        Random r = new Random(683);
        for (int t = 0; t < 300; t++) {
            int n = 2 + r.nextInt(7); int[][] e = new int[1 + r.nextInt(10)][]; for (int i = 0; i < e.length; i++) { int a = 1 + r.nextInt(n), b = 1 + r.nextInt(n); if (a == b) b = a % n + 1; e[i] = new int[]{a, b}; }
            int[] q = randArray(r, 3, 0, 8);
            same("random", Arrays.toString(brute(n, e, q)), Arrays.toString(countPairs(n, e, q)));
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
