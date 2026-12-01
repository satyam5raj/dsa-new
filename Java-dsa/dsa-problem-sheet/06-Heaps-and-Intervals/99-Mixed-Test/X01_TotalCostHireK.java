/*
 * ============================================================================
 *  MIXED 01 : TOTAL COST TO HIRE K WORKERS                    LeetCode #2462
 *  https://leetcode.com/problems/total-cost-to-hire-k-workers/
 *  Stage 6 · Mixed Test   ->  PATTERN: Two heaps (one per end of the array)
 *  Run:  java X01_TotalCostHireK.java
 * ============================================================================
 *
 *  PROBLEM
 *    k hiring rounds. Each round pick the cheapest worker among the first `candidates` and
 *    the last `candidates` remaining workers (ties -> smaller index); remove them. Total cost.
 *      costs [17,12,10,2,7,2,11,20,8], k 3, candidates 4 -> 11  (2 + 2 + 7)
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Repeatedly the minimum" from two moving windows at the two ends -> two min heaps with
 *    pointers that refill the heap a worker came from.
 *
 *  HOW TO THINK ABOUT IT
 *    left heap  = costs[0 .. candidates-1], pointer l to the next unused from the left
 *    right heap = last `candidates` (not overlapping the left ones), pointer r from the right
 *    Each round: compare tops (left wins ties — smaller index); pop it; refill THAT heap from
 *    its pointer if l <= r.
 *
 *  APPROACH 1 · SIMULATE: SCAN BOTH WINDOWS EACH ROUND    Time O(k · candidates + k · n) (list removals)
 *  APPROACH 2 · TWO MIN HEAPS + POINTERS (pattern)        Time O((k + candidates) log candidates)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan:  "Keep the remaining workers in a list; each round look at the two end windows for the
 *            cheapest, remove it."
 *    Heaps: "One heap per end. The cheaper top wins (left on ties since its index is smaller);
 *            replace it with the next worker from that side while the two sides haven't met."
 *
 *  EDGE CASES   2 · candidates >= n (windows overlap: every worker in one pool); long sum.
 * ============================================================================
 */

import java.util.*;

public class X01_TotalCostHireK {

    static long simulate(int[] costs, int k, int candidates) {
        List<Integer> w = new ArrayList<>(); for (int c : costs) w.add(c);
        long total = 0;
        for (int round = 0; round < k; round++) {
            int n = w.size(), best = -1;
            for (int i = 0; i < n; i++)
                if (i < candidates || i >= n - candidates)
                    if (best == -1 || w.get(i) < w.get(best)) best = i;
            total += w.remove(best);
        }
        return total;
    }

    static long totalCost(int[] costs, int k, int candidates) {
        PriorityQueue<Integer> left = new PriorityQueue<>(), right = new PriorityQueue<>();
        int l = 0, r = costs.length - 1;
        for (int i = 0; i < candidates && l <= r; i++) left.offer(costs[l++]);
        for (int i = 0; i < candidates && l <= r; i++) right.offer(costs[r--]);
        long total = 0;
        for (int round = 0; round < k; round++) {
            if (right.isEmpty() || (!left.isEmpty() && left.peek() <= right.peek())) {
                total += left.poll();
                if (l <= r) left.offer(costs[l++]);
            } else {
                total += right.poll();
                if (l <= r) right.offer(costs[r--]);
            }
        }
        return total;
    }

    public static void main(String[] args) {
        check("example 1", 11L, totalCost(new int[]{17, 12, 10, 2, 7, 2, 11, 20, 8}, 3, 4));
        check("example 2", 4L, totalCost(new int[]{1, 2, 4, 1}, 3, 3));
        Random r = new Random(225);
        for (int t = 0; t < 300; t++) {
            int[] c = randArray(r, 1 + r.nextInt(15), 1, 10);
            int k = 1 + r.nextInt(c.length), cand = 1 + r.nextInt(c.length);
            same("random", simulate(c, k, cand), totalCost(c, k, cand));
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
