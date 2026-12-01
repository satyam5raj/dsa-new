/*
 * ============================================================================
 *  MEDIUM 03 : STOCK PRICE FLUCTUATION                        LeetCode #2034
 *  https://leetcode.com/problems/stock-price-fluctuation/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java M03_StockPrice.java
 * ============================================================================
 *
 *  PROBLEM
 *    update(timestamp, price) — records may arrive out of order and a later update for the
 *    same timestamp CORRECTS the earlier one. current() = price at the latest timestamp;
 *    maximum() / minimum() over the current (corrected) records.
 *      update(1,10) update(2,5) current 5 max 10 update(1,3) max 5 update(4,2) min 2
 *
 *  HOW TO THINK ABOUT IT
 *    byTime: timestamp -> price (HashMap), plus latestTime.
 *    For max/min with corrections:
 *      (a) TreeMap price -> count: on a correction decrement the old price's count (remove at
 *          0), increment the new. max = lastKey, min = firstKey. O(log n).
 *      (b) Two heaps of (price, timestamp) with LAZY deletion: when the top's price no longer
 *          matches byTime[timestamp], it's stale -> pop it. Amortised O(log n).
 *
 *  APPROACH 1 · SCAN ALL RECORDS FOR max/min             O(n) per query
 *  APPROACH 2 · TreeMap OF PRICE COUNTS (best simple)    O(log n)
 *  APPROACH 3 · TWO HEAPS + LAZY VALIDATION              amortised O(log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Scan: "Keep timestamp → price and scan for max and min."
 *    Tree: "A sorted multiset of current prices: corrections remove the old price once and add the
 *           new one; the ends of the TreeMap are the answers."
 *    Heap: "Push every (price, time). When reading a top, discard it if that time's price has since
 *           changed — the entry is stale."
 *
 *  EDGE CASES   correcting the latest timestamp; equal prices at different timestamps.
 * ============================================================================
 */

import java.util.*;

public class M03_StockPrice {

    interface SP { void update(int t, int p); int current(); int maximum(); int minimum(); }

    static class Scan implements SP {
        final Map<Integer, Integer> byTime = new HashMap<>(); int latest = 0;
        public void update(int t, int p) { byTime.put(t, p); latest = Math.max(latest, t); }
        public int current() { return byTime.get(latest); }
        public int maximum() { return Collections.max(byTime.values()); }
        public int minimum() { return Collections.min(byTime.values()); }
    }

    static class StockPrice implements SP {
        private final Map<Integer, Integer> byTime = new HashMap<>();
        private final TreeMap<Integer, Integer> priceCount = new TreeMap<>();
        private int latest = 0;
        public void update(int timestamp, int price) {
            Integer old = byTime.put(timestamp, price);
            if (old != null && priceCount.merge(old, -1, Integer::sum) == 0) priceCount.remove(old);
            priceCount.merge(price, 1, Integer::sum);
            latest = Math.max(latest, timestamp);
        }
        public int current() { return byTime.get(latest); }
        public int maximum() { return priceCount.lastKey(); }
        public int minimum() { return priceCount.firstKey(); }
    }

    static class LazyHeaps implements SP {
        final Map<Integer, Integer> byTime = new HashMap<>(); int latest = 0;
        final PriorityQueue<int[]> maxH = new PriorityQueue<>((a, b) -> b[0] - a[0]), minH = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        public void update(int t, int p) { byTime.put(t, p); latest = Math.max(latest, t); maxH.offer(new int[]{p, t}); minH.offer(new int[]{p, t}); }
        public int current() { return byTime.get(latest); }
        int top(PriorityQueue<int[]> h) { while (byTime.get(h.peek()[1]) != h.peek()[0]) h.poll(); return h.peek()[0]; }   // drop stale
        public int maximum() { return top(maxH); }
        public int minimum() { return top(minH); }
    }

    public static void main(String[] args) {
        StockPrice s = new StockPrice();
        s.update(1, 10); s.update(2, 5);
        List<Integer> got = new ArrayList<>(List.of(s.current(), s.maximum()));
        s.update(1, 3); got.add(s.maximum());
        s.update(4, 2); got.add(s.minimum());
        check("example", List.of(5, 10, 5, 2), got);
        Random r = new Random(220);
        for (int t = 0; t < 100; t++) {
            SP a = new Scan(), b = new StockPrice(), c = new LazyHeaps();
            boolean any = false;
            for (int op = 0; op < 60; op++) {
                if (!any || r.nextBoolean()) { int ts = 1 + r.nextInt(10), p = 1 + r.nextInt(20); a.update(ts, p); b.update(ts, p); c.update(ts, p); any = true; }
                else {
                    same("current", a.current(), b.current()); same("current heaps", a.current(), c.current());
                    same("max", a.maximum(), b.maximum()); same("max heaps", a.maximum(), c.maximum());
                    same("min", a.minimum(), b.minimum()); same("min heaps", a.minimum(), c.minimum());
                }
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
