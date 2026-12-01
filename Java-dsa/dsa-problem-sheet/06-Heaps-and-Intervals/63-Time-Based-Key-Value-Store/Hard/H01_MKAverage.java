/*
 * ============================================================================
 *  HARD 01 : FINDING MK AVERAGE                               LeetCode #1825
 *  https://leetcode.com/problems/finding-mk-average/
 *  Stage 6 · Pattern 63 · Time-Based Key-Value Store
 *  Run:  java H01_MKAverage.java
 * ============================================================================
 *
 *  PROBLEM
 *    MKAverage(m, k); addElement(num); calculateMKAverage(): if fewer than m elements, -1;
 *    otherwise take the LAST m elements, drop the k smallest and k largest, return the floor
 *    of the average of the rest. m up to 10^5, 10^5 calls.
 *      m 3, k 1: add 3, 1 -> -1; add 10 -> avg of [3] = 3; add 5, 5, 5 -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    Sliding window of the last m (a queue) + the window split into three sorted MULTISETS:
 *        low (k smallest) | mid (m - 2k) | high (k largest),  with sumMid maintained.
 *    add x: push into mid (sumMid += x), then rebalance: if low has > k, or low.max > mid.min,
 *    move elements across; same for high. When the window exceeds m, remove the oldest value
 *    from whichever multiset holds it, then rebalance again. Each step moves O(1) elements.
 *    Multiset = TreeMap<value, count> with a size counter.
 *    calculate = sumMid / (m - 2k) in O(1).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Copy the last m, sort, sum the middle -> O(m log m) per query.
 *    2. Three multisets with a running middle sum -> O(log m) per add, O(1) per query.
 *
 *  APPROACH 1 · SORT THE WINDOW PER QUERY                query O(m log m)
 *  APPROACH 2 · THREE MULTISETS + SUM (best)             add O(log m), query O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Keep the last m numbers; on a query sort a copy and average the middle part."
 *    Trees: "Keep the window partitioned into the k smallest, the middle, and the k largest, each a
 *            TreeMap multiset, plus the middle's sum. Inserting and expiring touch at most a couple
 *            of boundary elements, each O(log m)."
 *
 *  EDGE CASES   duplicates (counts in the multisets); sum needs long.
 * ============================================================================
 */

import java.util.*;

public class H01_MKAverage {

    static class SortEach {
        final int m, k; final Deque<Integer> w = new ArrayDeque<>();
        SortEach(int m, int k) { this.m = m; this.k = k; }
        void addElement(int x) { w.addLast(x); if (w.size() > m) w.pollFirst(); }
        int calculateMKAverage() {
            if (w.size() < m) return -1;
            List<Integer> s = new ArrayList<>(w); Collections.sort(s);
            long sum = 0; for (int i = k; i < m - k; i++) sum += s.get(i);
            return (int) (sum / (m - 2 * k));
        }
    }

    static class Multiset {
        final TreeMap<Integer, Integer> map = new TreeMap<>(); int size = 0; long sum = 0;
        void add(int x) { map.merge(x, 1, Integer::sum); size++; sum += x; }
        boolean remove(int x) { Integer c = map.get(x); if (c == null) return false; if (c == 1) map.remove(x); else map.put(x, c - 1); size--; sum -= x; return true; }
        int first() { return map.firstKey(); } int last() { return map.lastKey(); }
        int pollFirst() { int x = first(); remove(x); return x; } int pollLast() { int x = last(); remove(x); return x; }
    }

    static class MKAverage {
        private final int m, k;
        private final Deque<Integer> window = new ArrayDeque<>();
        private final Multiset low = new Multiset(), mid = new Multiset(), high = new Multiset();
        MKAverage(int m, int k) { this.m = m; this.k = k; }
        public void addElement(int num) {
            window.addLast(num);
            // insert into the right part
            if (low.size > 0 && num <= low.last()) low.add(num);
            else if (high.size > 0 && num >= high.first()) high.add(num);
            else mid.add(num);
            if (window.size() > m) {
                int old = window.pollFirst();
                if (!low.remove(old) && !high.remove(old)) mid.remove(old);   // remove from whichever holds it
            }
            rebalance();
        }
        private void rebalance() {
            // sizes: low = k, high = k (once enough elements), mid = rest
            int total = low.size + mid.size + high.size;
            int want = Math.min(k, total / 2);
            while (low.size > want) mid.add(low.pollLast());
            while (high.size > want) mid.add(high.pollFirst());
            while (low.size < want && mid.size > 0) low.add(mid.pollFirst());
            while (high.size < want && mid.size > 0) high.add(mid.pollLast());
            // order between parts
            while (low.size > 0 && mid.size > 0 && low.last() > mid.first()) { int a = low.pollLast(), b = mid.pollFirst(); low.add(b); mid.add(a); }
            while (high.size > 0 && mid.size > 0 && high.first() < mid.last()) { int a = high.pollFirst(), b = mid.pollLast(); high.add(b); mid.add(a); }
        }
        public int calculateMKAverage() { return window.size() < m ? -1 : (int) (mid.sum / (m - 2 * k)); }
    }

    public static void main(String[] args) {
        MKAverage a = new MKAverage(3, 1);
        a.addElement(3); a.addElement(1);
        List<Integer> got = new ArrayList<>(List.of(a.calculateMKAverage()));
        a.addElement(10); got.add(a.calculateMKAverage());
        a.addElement(5); a.addElement(5); a.addElement(5); got.add(a.calculateMKAverage());
        check("example", List.of(-1, 3, 5), got);
        Random r = new Random(223);
        for (int t = 0; t < 100; t++) {
            int k = 1 + r.nextInt(3), m = 2 * k + 1 + r.nextInt(5);
            SortEach x = new SortEach(m, k); MKAverage y = new MKAverage(m, k);
            for (int op = 0; op < 60; op++) {
                if (r.nextBoolean()) { int v = 1 + r.nextInt(20); x.addElement(v); y.addElement(v); }
                else same("avg", x.calculateMKAverage(), y.calculateMKAverage());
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
