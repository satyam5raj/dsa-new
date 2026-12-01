/*
 * ============================================================================
 *  MIXED 05 : MAXIMUM RUNNING TIME OF N COMPUTERS             LeetCode #2141
 *  https://leetcode.com/problems/maximum-running-time-of-n-computers/
 *  Stage 8 · Mixed Test   ->  PATTERN: binary search on the answer (looks greedy — trap)
 *  Run:  java X05_MaxRunningTime.java
 * ============================================================================
 *
 *  PROBLEM
 *    n computers, batteries[i] = minutes of charge. Each computer runs on one battery at a time; batteries
 *    can be swapped between computers at any integer minute instantly. Max minutes ALL n computers can
 *    run simultaneously.
 *      n 2, [3,3,3] -> 4        n 2, [1,1,1,1] -> 2
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Maximum T such that it's possible" and possibility is MONOTONE in T -> binary search on T.
 *    Feasibility of T: one battery can contribute at most T minutes (it can power only one computer at a
 *    time), and that's also enough because swaps are free: feasible iff Σ min(b, T) >= n · T.
 *    The tempting greedy simulation (each minute run the n fullest batteries) is correct but O(T·n log n)
 *    with T up to 10^14 — the trap.
 *
 *  APPROACH 1 · MINUTE-BY-MINUTE SIMULATION WITH A MAX-HEAP   Time O(T · n log m)  (tiny inputs only)
 *  APPROACH 2 · BINARY SEARCH ON T (pattern)                 Time O(m log(Σ/n))
 *  APPROACH 3 · SORT + DROP OVERSIZED BATTERIES               Time O(m log m)
 *    If the biggest battery exceeds sum/n, it can be dedicated to one computer for the whole run: remove
 *    it, n−1 computers remain. When no battery exceeds sum/n, the answer is sum/n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A battery can't help more than T minutes for a T-minute run, and with free swapping that's the only
 *     limit, so T works iff Σ min(b, T) ≥ nT. That's monotone, so binary search T. Alternatively, peel off
 *     batteries larger than the average — each just powers one computer — then answer = remaining sum / n."
 *
 *  EDGE CASES   n == number of batteries -> min battery; huge sums -> long.
 * ============================================================================
 */

import java.util.*;

public class X05_MaxRunningTime {

    static long simulate(int n, int[] b) {
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int x : b) pq.offer(x);
        long minutes = 0;
        while (true) {
            List<Integer> used = new ArrayList<>();
            for (int i = 0; i < n; i++) { if (pq.isEmpty() || pq.peek() == 0) { return minutes; } used.add(pq.poll() - 1); }
            pq.addAll(used); minutes++;
        }
    }

    static long maxRunTime(int n, int[] batteries) {
        long sum = 0; for (int b : batteries) sum += b;
        long lo = 0, hi = sum / n;
        while (lo < hi) {
            long mid = lo + (hi - lo + 1) / 2, have = 0;
            for (int b : batteries) have += Math.min(b, mid);
            if (have >= mid * n) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    static long peel(int n, int[] batteries) {
        int[] b = batteries.clone(); Arrays.sort(b);
        long sum = 0; for (int x : b) sum += x;
        for (int i = b.length - 1; b[i] > sum / n; i--) { sum -= b[i]; n--; }
        return sum / n;
    }

    public static void main(String[] args) {
        check("example 1", 4L, maxRunTime(2, new int[]{3, 3, 3}));
        check("example 2", 2L, maxRunTime(2, new int[]{1, 1, 1, 1}));
        Random r = new Random(417);
        for (int t = 0; t < 300; t++) {
            int m = 1 + r.nextInt(7), n = 1 + r.nextInt(m); int[] b = randArray(r, m, 1, 12);
            long want = simulate(n, b);
            same("binary search", want, maxRunTime(n, b));
            same("peel", want, peel(n, b));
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
