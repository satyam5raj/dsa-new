/*
 * ============================================================================
 *  HARD 01 : MINIMUM COST TO CONVERT STRING I                 LeetCode #2976
 *  https://leetcode.com/problems/minimum-cost-to-convert-string-i/
 *  Stage 7 · Pattern 75 · Floyd-Warshall
 *  Run:  java H01_MinCostConvertString.java
 * ============================================================================
 *
 *  PROBLEM
 *    Convert source to target (same length ≤ 10^5). Operation: change a character original[i] to
 *    changed[i] at cost cost[i] (any number of times, any position). Minimum total cost, or -1.
 *      source "abcd", target "acbe", original [a,b,c,c,e,d], changed [b,c,b,e,b,e],
 *      cost [2,5,5,1,2,20] -> 28
 *
 *  HOW TO THINK ABOUT IT
 *    Positions are independent: total = Σ dist(source[i] -> target[i]) where dist is the cheapest
 *    chain of character changes. Only 26 characters -> Floyd–Warshall on a 26-node graph
 *    (26^3 = 17576 steps), then sum lookups. Keep the minimum cost among duplicate rules. Use long.
 *
 *  APPROACH 1 · DIJKSTRA FOR EACH POSITION               Time O(n · E log 26)
 *  APPROACH 2 · DIJKSTRA FROM EACH OF 26 LETTERS         Time O(26 · E log 26 + n)
 *  APPROACH 3 · FLOYD ON 26 LETTERS (best, simplest)     Time O(26^3 + n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each position needs the cheapest conversion chain between two letters. With only 26 letters I
 *     precompute all-pairs costs with Floyd–Warshall, then sum the costs position by position; any
 *     impossible position makes the answer −1."
 *
 *  EDGE CASES   source[i] == target[i] costs 0; duplicate rules (take the cheapest).
 * ============================================================================
 */

import java.util.*;

public class H01_MinCostConvertString {

    static final long INF = Long.MAX_VALUE / 4;

    static long viaDijkstra(String source, String target, char[] original, char[] changed, int[] cost) {
        List<List<int[]>> adj = new ArrayList<>(); for (int i = 0; i < 26; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < cost.length; i++) adj.get(original[i] - 'a').add(new int[]{changed[i] - 'a', cost[i]});
        long[][] d = new long[26][];
        for (int s = 0; s < 26; s++) {
            long[] ds = new long[26]; Arrays.fill(ds, INF); ds[s] = 0;
            PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0])); pq.add(new long[]{0, s});
            while (!pq.isEmpty()) { long[] t = pq.poll(); int u = (int) t[1]; if (t[0] > ds[u]) continue; for (int[] e : adj.get(u)) if (ds[u] + e[1] < ds[e[0]]) { ds[e[0]] = ds[u] + e[1]; pq.add(new long[]{ds[e[0]], e[0]}); } }
            d[s] = ds;
        }
        long total = 0;
        for (int i = 0; i < source.length(); i++) { long c = d[source.charAt(i) - 'a'][target.charAt(i) - 'a']; if (c >= INF) return -1; total += c; }
        return total;
    }

    static long minimumCost(String source, String target, char[] original, char[] changed, int[] cost) {
        long[][] d = new long[26][26];
        for (long[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < 26; i++) d[i][i] = 0;
        for (int i = 0; i < cost.length; i++) { int a = original[i] - 'a', b = changed[i] - 'a'; d[a][b] = Math.min(d[a][b], cost[i]); }
        for (int k = 0; k < 26; k++) for (int i = 0; i < 26; i++) for (int j = 0; j < 26; j++) if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];
        long total = 0;
        for (int i = 0; i < source.length(); i++) {
            long c = d[source.charAt(i) - 'a'][target.charAt(i) - 'a'];
            if (c >= INF) return -1;
            total += c;
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 28L, minimumCost("abcd", "acbe", "abcced".toCharArray(), "bcbebe".toCharArray(), new int[]{2, 5, 5, 1, 2, 20}));
        check("example 2", 12L, minimumCost("aaaa", "bbbb", "ac".toCharArray(), "cb".toCharArray(), new int[]{1, 2}));
        check("example 3", -1L, minimumCost("abcd", "abce", "a".toCharArray(), "e".toCharArray(), new int[]{10000}));
        Random r = new Random(324);
        for (int t = 0; t < 300; t++) {
            int L = 1 + r.nextInt(8), m = r.nextInt(12);
            String s = randString(r, L, "abcde"), tg = randString(r, L, "abcde");
            char[] o = new char[m], c = new char[m]; int[] cs = new int[m];
            for (int i = 0; i < m; i++) { o[i] = (char) ('a' + r.nextInt(5)); do c[i] = (char) ('a' + r.nextInt(5)); while (c[i] == o[i]); cs[i] = 1 + r.nextInt(20); }
            same("random", viaDijkstra(s, tg, o, c, cs), minimumCost(s, tg, o, c, cs));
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
