/*
 * ============================================================================
 *  EASY 01 : NUMBER OF RECENT CALLS                           LeetCode #933
 *  https://leetcode.com/problems/number-of-recent-calls/
 *  Stage 2 · Pattern 18 · Queue and Deque
 *  Run:  java E01_NumberOfRecentCalls.java
 * ============================================================================
 *
 *  PROBLEM
 *    ping(t) is called with STRICTLY INCREASING t; return how many pings happened
 *    in [t - 3000, t] (including this one).
 *      ping(1)=1, ping(100)=2, ping(3001)=3, ping(3002)=3
 *
 *  HOW TO THINK ABOUT IT
 *    The window slides forward with time. New pings join at the back; pings older
 *    than t - 3000 can never count again, so drop them from the front:
 *
 *      t=3002:  queue [1, 100, 3001, 3002]  -> 1 < 2 drops  -> [100, 3001, 3002] -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: store all pings, count the ones in range each call -> O(n) per call.
 *    2. Queue: offer t, poll while front < t - 3000, return size -> amortized O(1).
 *    (A sorted list + binary search also works, O(log n), but keeps all history.)
 *
 *  APPROACH 1 · BRUTE FORCE — scan all history            O(n) per call, O(n) space
 *  APPROACH 2 · QUEUE WITH EXPIRY (best)                  amortized O(1), O(window) space
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each ping is added once and removed once; memory only holds pings inside the window.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep every ping and count those >= t − 3000 each time: O(n) per call."
 *    Queue: "Because t increases, expired pings are always at the front. I add t, pop from
 *            the front while it's older than t − 3000, and return the queue size."
 *
 *  EDGE CASES   pings exactly 3000 apart are included (inclusive range).
 * ============================================================================
 */

import java.util.*;

public class E01_NumberOfRecentCalls {

    static class RecentCounterBrute {
        final List<Integer> all = new ArrayList<>();
        int ping(int t) { all.add(t); int c = 0; for (int x : all) if (x >= t - 3000) c++; return c; }
    }

    static class RecentCounter {
        final Deque<Integer> q = new ArrayDeque<>();
        int ping(int t) {
            q.offer(t);
            while (q.peek() < t - 3000) q.poll();     // expired from the front
            return q.size();
        }
    }

    public static void main(String[] args) {
        RecentCounter rc = new RecentCounter();
        List<Integer> got = new ArrayList<>();
        for (int t : new int[]{1, 100, 3001, 3002}) got.add(rc.ping(t));
        check("LeetCode example", List.of(1, 2, 3, 3), got);
        Random r = new Random(1);
        for (int run = 0; run < 100; run++) {
            RecentCounterBrute b = new RecentCounterBrute();
            RecentCounter f = new RecentCounter();
            int t = 0;
            for (int k = 0; k < 30; k++) { t += 1 + r.nextInt(1500); same("t=" + t, b.ping(t), f.ping(t)); }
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
