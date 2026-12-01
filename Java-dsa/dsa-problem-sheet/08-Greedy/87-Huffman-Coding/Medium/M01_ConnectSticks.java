/*
 * ============================================================================
 *  MEDIUM 01 : MINIMUM COST TO CONNECT STICKS                 LeetCode #1167 (premium)
 *  https://leetcode.com/problems/minimum-cost-to-connect-sticks/
 *  Stage 8 · Pattern 87 · Huffman Coding
 *  Run:  java M01_ConnectSticks.java
 * ============================================================================
 *
 *  PROBLEM
 *    Connecting sticks of lengths x and y costs x + y and produces a stick of x + y. Minimum cost to end
 *    with one stick.  (Same as GFG "Minimum cost of ropes".)
 *      [2,4,3] -> 14        [1,8,3,5] -> 30        [5] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Exactly Huffman: each original stick is paid once per merge it's part of. Merge the two shortest.
 *
 *  APPROACH 1 · TRY EVERY PAIR AT EVERY STEP             exponential
 *  APPROACH 2 · MIN-HEAP (best in interviews)            Time O(n log n)
 *  APPROACH 3 · SORT + TWO QUEUES                         Time O(n log n) sort, then O(n)
 *    Merged sticks are created in non-decreasing order, so keep them in a plain FIFO queue next to the
 *    sorted originals; the two smallest are always at the fronts of the two queues.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Heap:       "Two cheapest sticks first — long sticks should be merged as few times as possible."
 *    Two queues: "Merge results only grow, so a second FIFO stays sorted for free; no heap needed."
 *
 *  EDGE CASES   one stick -> 0; costs exceed int? n·max ≤ 10^4·10^4·log -> int is fine on LC, use long.
 * ============================================================================
 */

import java.util.*;

public class M01_ConnectSticks {

    static long brute(List<Long> w) {
        if (w.size() <= 1) return 0;
        long best = Long.MAX_VALUE;
        for (int i = 0; i < w.size(); i++) for (int j = i + 1; j < w.size(); j++) {
            List<Long> rest = new ArrayList<>(); for (int k = 0; k < w.size(); k++) if (k != i && k != j) rest.add(w.get(k));
            long m = w.get(i) + w.get(j); rest.add(m); best = Math.min(best, m + brute(rest));
        }
        return best;
    }

    static long connectSticks(int[] sticks) {
        PriorityQueue<Long> pq = new PriorityQueue<>();
        for (int s : sticks) pq.offer((long) s);
        long cost = 0;
        while (pq.size() > 1) { long m = pq.poll() + pq.poll(); cost += m; pq.offer(m); }
        return cost;
    }

    static long twoQueues(int[] sticks) {
        long[] a = Arrays.stream(sticks).asLongStream().sorted().toArray();
        Deque<Long> merged = new ArrayDeque<>();
        int i = 0; long cost = 0;
        while ((a.length - i) + merged.size() > 1) {
            long x = pickMin(a, i, merged); if (i < a.length && (merged.isEmpty() || a[i] <= merged.peek())) i++; else merged.poll();
            long y = pickMin(a, i, merged); if (i < a.length && (merged.isEmpty() || a[i] <= merged.peek())) i++; else merged.poll();
            cost += x + y; merged.add(x + y);
        }
        return cost;
    }
    private static long pickMin(long[] a, int i, Deque<Long> m) { if (i >= a.length) return m.peek(); if (m.isEmpty()) return a[i]; return Math.min(a[i], m.peek()); }

    public static void main(String[] args) {
        check("example 1", 14L, connectSticks(new int[]{2, 4, 3}));
        check("example 2", 30L, connectSticks(new int[]{1, 8, 3, 5}));
        check("example 3", 0L, connectSticks(new int[]{5}));
        Random r = new Random(393);
        for (int t = 0; t < 200; t++) {
            int[] a = randArray(r, 1 + r.nextInt(6), 1, 20);
            List<Long> w = new ArrayList<>(); for (int x : a) w.add((long) x);
            long want = brute(w);
            same("heap", want, connectSticks(a));
            same("two queues", want, twoQueues(a));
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
