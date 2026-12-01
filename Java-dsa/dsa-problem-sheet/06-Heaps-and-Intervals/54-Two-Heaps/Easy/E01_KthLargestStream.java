/*
 * ============================================================================
 *  EASY 01 : KTH LARGEST ELEMENT IN A STREAM  (revisited as two heaps)   LeetCode #703
 *  https://leetcode.com/problems/kth-largest-element-in-a-stream/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java E01_KthLargestStream.java
 *  Single-heap write-up: 06-Heaps-and-Intervals/52-Min-Heap-and-Max-Heap/Easy/E02_KthLargestStream.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The size-k min heap IS the "upper half" of a two-heap split: the top k values
 *    (min heap) vs the rest. LC 703 throws the rest away because k never changes. If k
 *    could change (k-th largest for different k, or LC 2102 where the index moves), you'd
 *    keep the rest in a MAX heap and move elements across the boundary.
 *    This version keeps both heaps, so `setK` can move the boundary later — a warm-up for
 *    LC 2102 in this folder.
 *
 *  APPROACH 1 · ONE MIN HEAP OF SIZE k (LC 703 as asked)  add O(log k)
 *  APPROACH 2 · TOP-k MIN HEAP + REST MAX HEAP            add O(log n), boundary can move
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "The top k live in a min-heap whose root is the answer; the other values live in a max-heap.
 *     A new value goes to the top side if it beats the root, and the root drops to the other heap;
 *     changing k moves roots across the boundary."
 * ============================================================================
 */

import java.util.*;

public class E01_KthLargestStream {

    static class OneHeap {
        final int k; final PriorityQueue<Integer> pq = new PriorityQueue<>();
        OneHeap(int k, int[] nums) { this.k = k; for (int x : nums) add(x); }
        int add(int v) { pq.offer(v); if (pq.size() > k) pq.poll(); return pq.size() == k ? pq.peek() : Integer.MIN_VALUE; }
    }

    static class TwoHeaps {
        int k;
        final PriorityQueue<Integer> top = new PriorityQueue<>();                         // k largest
        final PriorityQueue<Integer> rest = new PriorityQueue<>(Collections.reverseOrder());
        TwoHeaps(int k, int[] nums) { this.k = k; for (int x : nums) add(x); }
        int add(int v) {
            top.offer(v);
            rebalance();
            return top.size() == k ? top.peek() : Integer.MIN_VALUE;
        }
        void setK(int newK) { k = newK; rebalance(); }
        private void rebalance() {
            while (top.size() > k) rest.offer(top.poll());
            while (top.size() < k && !rest.isEmpty()) top.offer(rest.poll());
            while (!rest.isEmpty() && !top.isEmpty() && rest.peek() > top.peek()) { top.offer(rest.poll()); rest.offer(top.poll()); }
        }
        int kth() { return top.size() == k ? top.peek() : Integer.MIN_VALUE; }
    }

    public static void main(String[] args) {
        TwoHeaps th = new TwoHeaps(3, new int[]{4, 5, 8, 2});
        check("example 1", List.of(4, 5, 5, 8, 8), List.of(th.add(3), th.add(5), th.add(10), th.add(9), th.add(4)));
        Random r = new Random(157);
        for (int t = 0; t < 200; t++) {
            int k = 1 + r.nextInt(5);
            int[] init = randArray(r, k + r.nextInt(5), -50, 50);
            OneHeap a = new OneHeap(k, init); TwoHeaps b = new TwoHeaps(k, init);
            List<Integer> all = new ArrayList<>(); for (int x : init) all.add(x);
            for (int i = 0; i < 15; i++) { int v = r.nextInt(101) - 50; all.add(v); same("add", a.add(v), b.add(v)); }
            int nk = 1 + r.nextInt(all.size());
            b.setK(nk);
            all.sort(Collections.reverseOrder());
            same("moved boundary", all.get(nk - 1), b.kth());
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
