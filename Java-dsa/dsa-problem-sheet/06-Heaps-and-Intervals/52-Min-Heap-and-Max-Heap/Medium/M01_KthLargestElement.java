/*
 * ============================================================================
 *  MEDIUM 01 : KTH LARGEST ELEMENT IN AN ARRAY  (revisited as a heap)   LeetCode #215
 *  https://leetcode.com/problems/kth-largest-element-in-an-array/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java M01_KthLargestElement.java
 *  Full write-up (sort, heap, quickselect, counting):
 *    03-Sorting-and-Searching/26-Quick-Select/Medium/M01_KthLargestElement.java
 * ============================================================================
 *
 *  WHY IT'S A HEAP PROBLEM
 *    Two heap shapes solve it, with different trade-offs:
 *      MIN heap of size k: scan once, keep the k largest; root = answer.
 *          O(n log k) time, O(k) space — great when k is small or data is a stream.
 *      MAX heap of everything (heapify O(n)), pop k-1 times, peek.
 *          O(n + k log n) — great when k is small relative to n and the array fits in memory.
 *    Quickselect (average O(n)) is in the full write-up.
 *
 *  APPROACH 1 · MIN HEAP OF SIZE k                       Time O(n log k)       Space O(k)
 *  APPROACH 2 · HEAPIFY ALL + k POPS                     Time O(n + k log n)   Space O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "A min-heap capped at k holds the k largest values; anything smaller than the root can't be in
 *     the answer. After the scan the root is the k-th largest. If k is close to n, I'd flip it and
 *     keep a max-heap of size n − k + 1."
 * ============================================================================
 */

import java.util.*;

public class M01_KthLargestElement {

    static int findKthLargest(int[] nums, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : nums) { pq.offer(x); if (pq.size() > k) pq.poll(); }
        return pq.peek();
    }

    static int heapifyAll(int[] nums, int k) {
        List<Integer> l = new ArrayList<>(); for (int x : nums) l.add(x);
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        pq.addAll(l);
        for (int i = 1; i < k; i++) pq.poll();
        return pq.peek();
    }

    public static void main(String[] args) {
        check("example 1", 5, findKthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2));
        check("example 2", 4, findKthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4));
        Random r = new Random(143);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(40), -20, 20);
            int k = 1 + r.nextInt(a.length);
            int[] s = a.clone(); Arrays.sort(s);
            same("size-k heap", s[a.length - k], findKthLargest(a, k));
            same("heapify", s[a.length - k], heapifyAll(a, k));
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
