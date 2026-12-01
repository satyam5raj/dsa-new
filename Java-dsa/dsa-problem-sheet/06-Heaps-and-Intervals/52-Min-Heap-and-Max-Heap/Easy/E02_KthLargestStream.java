/*
 * ============================================================================
 *  EASY 02 : KTH LARGEST ELEMENT IN A STREAM                  LeetCode #703
 *  https://leetcode.com/problems/kth-largest-element-in-a-stream/
 *  Stage 6 · Pattern 52 · Min Heap and Max Heap
 *  Run:  java E02_KthLargestStream.java
 * ============================================================================
 *
 *  PROBLEM
 *    KthLargest(k, nums); add(val) returns the k-th largest of everything seen so far.
 *      k=3, [4,5,8,2]: add 3 -> 4, add 5 -> 5, add 10 -> 5, add 9 -> 8, add 4 -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Only the k largest values matter. Keep them in a MIN heap of size k: its ROOT is the
 *    smallest of the top k = the k-th largest.
 *      new value <= root -> can't enter the top k (skip)
 *      otherwise         -> push, and if size > k pop the root
 *
 *        top-3 heap {4, 5, 8}: add 10 -> {5, 8, 10} root 5 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Keep a sorted list, insert with binary search (O(n) shifting) and read index
 *       size - k.
 *    2. Min heap of size k: O(log k) per add, O(k) memory.
 *
 *  APPROACH 1 · SORTED LIST + BINARY INSERT              add O(n)       Space O(n)
 *  APPROACH 2 · MIN HEAP OF SIZE k (best)                add O(log k)   Space O(k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Values below the k-th largest can never matter again, so they're dropped; the heap
 *    holds only k items.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "Maintain all values sorted; answer is at index size − k."
 *    Heap: "A min-heap of the k largest so far; the root is the answer. Push each value and pop
 *           when the heap exceeds k."
 *
 *  EDGE CASES   fewer than k initial numbers (the problem guarantees k-th exists after each add).
 * ============================================================================
 */

import java.util.*;

public class E02_KthLargestStream {

    static class SortedList {
        final int k; final List<Integer> a = new ArrayList<>();
        SortedList(int k, int[] nums) { this.k = k; for (int x : nums) add(x); }
        int add(int val) {
            int i = Collections.binarySearch(a, val);
            a.add(i < 0 ? -i - 1 : i, val);
            return a.size() >= k ? a.get(a.size() - k) : Integer.MIN_VALUE;
        }
    }

    static class KthLargest {
        final int k; final PriorityQueue<Integer> pq = new PriorityQueue<>();
        KthLargest(int k, int[] nums) { this.k = k; for (int x : nums) add(x); }
        int add(int val) {
            if (pq.size() < k) pq.offer(val);
            else if (val > pq.peek()) { pq.poll(); pq.offer(val); }
            return pq.size() == k ? pq.peek() : Integer.MIN_VALUE;
        }
    }

    public static void main(String[] args) {
        KthLargest kl = new KthLargest(3, new int[]{4, 5, 8, 2});
        check("example 1", List.of(4, 5, 5, 8, 8), List.of(kl.add(3), kl.add(5), kl.add(10), kl.add(9), kl.add(4)));
        KthLargest k2 = new KthLargest(4, new int[]{7, 7, 7, 7, 8, 3});
        check("example 2", List.of(7, 7, 7, 8), List.of(k2.add(2), k2.add(10), k2.add(9), k2.add(9)));
        Random r = new Random(141);
        for (int t = 0; t < 200; t++) {
            int k = 1 + r.nextInt(5);
            int[] init = randArray(r, k - 1 + r.nextInt(5), -50, 50);
            SortedList a = new SortedList(k, init); KthLargest b = new KthLargest(k, init);
            for (int i = 0; i < 20; i++) { int v = r.nextInt(101) - 50; same("add", a.add(v), b.add(v)); }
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
