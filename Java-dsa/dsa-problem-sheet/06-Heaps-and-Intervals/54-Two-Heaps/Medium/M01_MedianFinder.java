/*
 * ============================================================================
 *  MEDIUM 01 : FIND MEDIAN FROM DATA STREAM                   LeetCode #295
 *  https://leetcode.com/problems/find-median-from-data-stream/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java M01_MedianFinder.java
 * ============================================================================
 *
 *  PROBLEM
 *    addNum(num) and findMedian() over everything added so far.
 *      add 1, add 2 -> 1.5 ; add 3 -> 2.0
 *
 *  HOW TO THINK ABOUT IT
 *    The median only depends on the two middle values. Keep:
 *      low  = max heap of the smaller half (size = ceil(n/2))
 *      high = min heap of the larger half
 *    Add: push to low, move low's max to high (keeps every low <= every high), and if high
 *    became bigger, move high's min back to low.
 *        add 5: low {5} high {}            median 5
 *        add 1: low {1} high {5}           median 3
 *        add 9: low {1,5} high {9}         median 5
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. List + sort on every findMedian -> O(n log n) per query.
 *    2. Keep the list sorted with binary-search insertion -> O(n) per add, O(1) median.
 *    3. Two heaps -> O(log n) add, O(1) median.
 *    Follow-ups: values in [0, 100] -> counting array; 99% in range -> counts + overflow
 *    heaps.
 *
 *  APPROACH 1 · SORT AT QUERY TIME                       add O(1), median O(n log n)
 *  APPROACH 2 · SORTED LIST INSERT                       add O(n), median O(1)
 *  APPROACH 3 · TWO HEAPS (best)                         add O(log n), median O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Store values; sort when asked."
 *    List:  "Binary search the insertion point; shifting makes it O(n)."
 *    Heaps: "Max-heap for the lower half, min-heap for the upper half, lower has equal or one more
 *            element. Route each number through the lower heap into the upper heap and rebalance;
 *            the median is low's top or the average of both tops."
 *
 *  EDGE CASES   negative numbers; average of two ints may need double; one element.
 * ============================================================================
 */

import java.util.*;

public class M01_MedianFinder {

    interface Median { void addNum(int x); double findMedian(); }

    static class SortOnQuery implements Median {
        final List<Integer> a = new ArrayList<>();
        public void addNum(int x) { a.add(x); }
        public double findMedian() { List<Integer> s = new ArrayList<>(a); Collections.sort(s); int n = s.size(); return n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + (double) s.get(n / 2)) / 2; }
    }

    static class SortedInsert implements Median {
        final List<Integer> a = new ArrayList<>();
        public void addNum(int x) { int i = Collections.binarySearch(a, x); a.add(i < 0 ? -i - 1 : i, x); }
        public double findMedian() { int n = a.size(); return n % 2 == 1 ? a.get(n / 2) : (a.get(n / 2 - 1) + (double) a.get(n / 2)) / 2; }
    }

    static class MedianFinder implements Median {
        private final PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder());
        private final PriorityQueue<Integer> high = new PriorityQueue<>();
        public void addNum(int num) {
            low.offer(num);
            high.offer(low.poll());                               // largest of the low half moves up
            if (high.size() > low.size()) low.offer(high.poll()); // low keeps the extra element
        }
        public double findMedian() {
            return low.size() > high.size() ? low.peek() : (low.peek() + (double) high.peek()) / 2;
        }
    }

    public static void main(String[] args) {
        MedianFinder m = new MedianFinder();
        m.addNum(1); m.addNum(2);
        double a = m.findMedian();
        m.addNum(3);
        check("example", List.of(1.5, 2.0), List.of(a, m.findMedian()));
        Random r = new Random(158);
        for (int t = 0; t < 100; t++) {
            Median x = new SortOnQuery(), y = new SortedInsert(), z = new MedianFinder();
            for (int i = 0; i < 40; i++) {
                int v = r.nextInt(2001) - 1000;
                x.addNum(v); y.addNum(v); z.addNum(v);
                double want = x.findMedian();
                same("sorted insert", want, y.findMedian());
                same("two heaps", want, z.findMedian());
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
