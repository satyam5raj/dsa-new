/*
 * ============================================================================
 *  MEDIUM 05 : DESIGN HIT COUNTER                             LeetCode #362 (premium)
 *  https://leetcode.com/problems/design-hit-counter/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java M05_HitCounter.java
 * ============================================================================
 *
 *  PROBLEM
 *    hit(timestamp), getHits(timestamp) = hits in the past 300 seconds, i.e. timestamps in
 *    (t - 300, t]. Timestamps are non-decreasing (seconds). Follow-up: huge hit rates.
 *      hit 1, 2, 3; getHits 4 -> 3; hit 300; getHits 300 -> 4; getHits 301 -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    (a) Queue of timestamps: on getHits drop everything <= t - 300 from the front, return
 *        the size. Memory = number of hits in the window (bad if millions per second).
 *    (b) RING BUFFER of 300 slots: slot = t % 300 stores (time, count). A hit at t: if the
 *        slot's time != t it's stale -> reset to (t, 1); else count++. getHits sums slots whose
 *        time is within (t - 300, t]. O(300) per query, O(1) memory regardless of traffic.
 *
 *  APPROACH 1 · LIST OF ALL HITS, COUNT ON QUERY          O(n) query, unbounded memory
 *  APPROACH 2 · QUEUE, EVICT EXPIRED                      amortised O(1), memory = hits in window
 *  APPROACH 3 · 300-SLOT RING BUFFER (best for scale)     hit O(1), get O(300), O(300) memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List:  "Store every hit; count the ones inside the window."
 *    Queue: "Timestamps arrive in order, so expired hits are at the front; pop them, then the
 *            queue size is the answer."
 *    Ring:  "One bucket per second modulo 300, each with the second it represents and a count; a
 *            bucket from an older second is reset before reuse. Sum the valid buckets."
 *
 *  EDGE CASES   many hits in the same second; exactly 300 seconds apart (expired).
 * ============================================================================
 */

import java.util.*;

public class M05_HitCounter {

    interface HC { void hit(int t); int getHits(int t); }

    static class ListHC implements HC {
        final List<Integer> all = new ArrayList<>();
        public void hit(int t) { all.add(t); }
        public int getHits(int t) { int c = 0; for (int x : all) if (x > t - 300 && x <= t) c++; return c; }
    }

    static class QueueHC implements HC {
        final Deque<Integer> q = new ArrayDeque<>();
        public void hit(int t) { q.addLast(t); }
        public int getHits(int t) { while (!q.isEmpty() && q.peekFirst() <= t - 300) q.pollFirst(); return q.size(); }
    }

    static class HitCounter implements HC {
        private final int[] times = new int[300], counts = new int[300];
        public void hit(int timestamp) {
            int i = timestamp % 300;
            if (times[i] != timestamp) { times[i] = timestamp; counts[i] = 1; }   // stale slot: reset
            else counts[i]++;
        }
        public int getHits(int timestamp) {
            int total = 0;
            for (int i = 0; i < 300; i++) if (timestamp - times[i] < 300 && times[i] > 0) total += counts[i];
            return total;
        }
    }

    public static void main(String[] args) {
        HitCounter h = new HitCounter();
        h.hit(1); h.hit(2); h.hit(3);
        List<Integer> got = new ArrayList<>(List.of(h.getHits(4)));
        h.hit(300); got.add(h.getHits(300)); got.add(h.getHits(301));
        check("example", List.of(3, 4, 3), got);
        Random r = new Random(222);
        for (int t = 0; t < 100; t++) {
            HC a = new ListHC(), b = new QueueHC(), c = new HitCounter();
            int time = 1;
            for (int op = 0; op < 80; op++) {
                time += r.nextInt(3) == 0 ? r.nextInt(200) : 0;
                if (r.nextBoolean()) { a.hit(time); b.hit(time); c.hit(time); }
                else { int w = a.getHits(time); same("queue", w, b.getHits(time)); same("ring", w, c.getHits(time)); }
            }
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
