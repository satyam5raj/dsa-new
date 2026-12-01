/*
 * ============================================================================
 *  HARD 02 : MINIMUM INTERVAL TO INCLUDE EACH QUERY           LeetCode #1851
 *  https://leetcode.com/problems/minimum-interval-to-include-each-query/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java H02_MinIntervalPerQuery.java
 * ============================================================================
 *
 *  PROBLEM
 *    For each query q, the size (right - left + 1) of the SMALLEST interval containing q,
 *    or -1. n, q up to 10^5.
 *      intervals [[1,4],[2,4],[3,6],[4,4]], queries [2,3,4,5] -> [3,3,1,4]
 *
 *  HOW TO THINK ABOUT IT
 *    OFFLINE: sort intervals by left, queries by value (keep original indices).
 *    Sweep the queries in increasing order:
 *      - push every interval with left <= q into a MIN heap keyed by size (store its right too)
 *      - pop from the heap while the top's right < q (it ended before q — and it will also have
 *        ended for every later, larger query, so it can be discarded forever)
 *      - the heap top (if any) is the smallest interval containing q.
 *
 *        q=2: push [1,4](4),[2,4](3) -> top size 3 (right 4 >= 2) -> 3
 *        q=4: push [3,6](4),[4,4](1) -> top 1 -> 1
 *        q=5: pop [4,4] (right 4 < 5), pop [2,4], pop [1,4] -> top [3,6] size 4
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. For each query scan every interval -> O(n · q).
 *    2. Offline sort + heap -> O((n + q) log n).
 *
 *  APPROACH 1 · SCAN ALL INTERVALS PER QUERY             Time O(n · q)
 *  APPROACH 2 · OFFLINE SWEEP + MIN HEAP (best)          Time O(n log n + q log q)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorted queries make "has started" a growing set and "has ended" a permanent removal,
 *    so each interval enters and leaves the heap once.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Check every interval for every query."
 *    Sweep: "Answer queries in increasing order. Intervals that have started go into a heap by size;
 *            ones whose right end is before the query are thrown out lazily from the top. The top
 *            is the answer."
 *
 *  EDGE CASES   duplicate queries; no covering interval -> -1.
 * ============================================================================
 */

import java.util.*;

public class H02_MinIntervalPerQuery {

    static int[] brute(int[][] iv, int[] queries) {
        int[] res = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            int best = -1;
            for (int[] x : iv) if (x[0] <= queries[i] && queries[i] <= x[1]) { int s = x[1] - x[0] + 1; if (best == -1 || s < best) best = s; }
            res[i] = best;
        }
        return res;
    }

    static int[] minInterval(int[][] intervals, int[] queries) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> Integer.compare(a[0], b[0]));
        Integer[] order = new Integer[queries.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> queries[i]));
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);   // {size, right}
        int[] res = new int[queries.length];
        int p = 0;
        for (int qi : order) {
            int q = queries[qi];
            while (p < iv.length && iv[p][0] <= q) { pq.offer(new int[]{iv[p][1] - iv[p][0] + 1, iv[p][1]}); p++; }
            while (!pq.isEmpty() && pq.peek()[1] < q) pq.poll();     // ended before q: useless forever
            res[qi] = pq.isEmpty() ? -1 : pq.peek()[0];
        }
        return res;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{3, 3, 1, 4}, minInterval(new int[][]{{1, 4}, {2, 4}, {3, 6}, {4, 4}}, new int[]{2, 3, 4, 5}));
        check("example 2", new int[]{2, -1, 4, 6}, minInterval(new int[][]{{2, 3}, {2, 5}, {1, 8}, {20, 25}}, new int[]{2, 19, 5, 22}));
        Random r = new Random(191);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(30); iv[i] = new int[]{a, a + r.nextInt(8)}; }
            int[] q = randArray(r, 1 + r.nextInt(10), 0, 40);
            same("random", brute(iv, q), minInterval(iv, q));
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
