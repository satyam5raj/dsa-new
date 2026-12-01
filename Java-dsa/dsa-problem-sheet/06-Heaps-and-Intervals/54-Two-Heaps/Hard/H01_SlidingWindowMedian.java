/*
 * ============================================================================
 *  HARD 01 : SLIDING WINDOW MEDIAN                            LeetCode #480
 *  https://leetcode.com/problems/sliding-window-median/
 *  Stage 6 · Pattern 54 · Two Heaps
 *  Run:  java H01_SlidingWindowMedian.java
 * ============================================================================
 *
 *  PROBLEM
 *    Median of every window of size k.
 *      [1,3,-1,-3,5,3,6,7], k 3 -> [1,-1,-1,3,5,6]
 *
 *  HOW TO THINK ABOUT IT
 *    MedianFinder (LC 295) + REMOVAL of the element leaving the window. Heaps can't remove
 *    an arbitrary element cheaply (PriorityQueue.remove is O(k)). Two fixes:
 *
 *    (a) LAZY DELETION: remember "value v must be deleted" in a map; keep logical sizes; only
 *        when a deleted value reaches a heap TOP, pop it for real. Balance using the logical
 *        sizes. Each element is pushed and popped once overall -> O(n log n).
 *
 *    (b) Two TreeSets of INDICES ordered by (value, index): low and high halves. Removal of a
 *        specific index is O(log k); balancing moves first()/last() across.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Copy and sort each window -> O(n · k log k).
 *    2. Sorted window list with binary-search insert/remove -> O(n · k).
 *    3. Two TreeSets of indices (cleanest O(n log k)).
 *    4. Two heaps + lazy deletion (classic O(n log n)).
 *    Use double/long for the average (values are full ints).
 *
 *  APPROACH 1 · SORT EVERY WINDOW                        Time O(n · k log k)
 *  APPROACH 2 · SORTED LIST, INSERT/REMOVE               Time O(n · k)
 *  APPROACH 3 · TWO TREESETS OF INDICES (best)           Time O(n log k)
 *  APPROACH 4 · TWO HEAPS + LAZY DELETION                Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "For each window, copy, sort, read the middle."
 *    List:  "Maintain the window sorted: remove the outgoing value and insert the incoming one by
 *            binary search."
 *    Trees: "Two sorted sets of indices (ordered by value then index) act as the two halves, with
 *            O(log k) removal of the outgoing index; rebalance so low has the extra element."
 *    Lazy:  "Two heaps as in MedianFinder; outgoing values are only marked, and discarded when they
 *            surface at a top; balancing uses the counts of live elements."
 *
 *  EDGE CASES   k = 1; duplicates; Integer.MAX_VALUE + Integer.MAX_VALUE (average in double).
 * ============================================================================
 */

import java.util.*;

public class H01_SlidingWindowMedian {

    static double med(List<Integer> s) { int k = s.size(); return k % 2 == 1 ? s.get(k / 2) : ((double) s.get(k / 2 - 1) + s.get(k / 2)) / 2; }

    static double[] viaSort(int[] nums, int k) {
        double[] res = new double[nums.length - k + 1];
        for (int i = 0; i + k <= nums.length; i++) {
            List<Integer> w = new ArrayList<>(); for (int j = i; j < i + k; j++) w.add(nums[j]);
            Collections.sort(w); res[i] = med(w);
        }
        return res;
    }

    static double[] viaSortedList(int[] nums, int k) {
        List<Integer> w = new ArrayList<>();
        double[] res = new double[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            int p = Collections.binarySearch(w, nums[i]); w.add(p < 0 ? -p - 1 : p, nums[i]);
            if (i >= k) w.remove(Collections.binarySearch(w, nums[i - k]));
            if (i >= k - 1) res[i - k + 1] = med(w);
        }
        return res;
    }

    static double[] medianSlidingWindow(int[] nums, int k) {
        Comparator<Integer> byVal = (a, b) -> nums[a] != nums[b] ? Integer.compare(nums[a], nums[b]) : a - b;
        TreeSet<Integer> low = new TreeSet<>(byVal), high = new TreeSet<>(byVal);
        double[] res = new double[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            if (i >= k && !low.remove(i - k)) high.remove(i - k);     // outgoing index
            low.add(i);
            high.add(low.pollLast());                                 // keep every low <= every high
            if (high.size() > low.size()) low.add(high.pollFirst());
            if (i >= k - 1) res[i - k + 1] = k % 2 == 1 ? nums[low.last()] : ((double) nums[low.last()] + nums[high.first()]) / 2;
        }
        return res;
    }

    static double[] viaLazyHeaps(int[] nums, int k) {
        PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
        Map<Integer, Integer> toDelete = new HashMap<>();
        int lowSize = 0, highSize = 0;                                // live counts
        double[] res = new double[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            if (low.isEmpty() || nums[i] <= low.peek()) { low.offer(nums[i]); lowSize++; } else { high.offer(nums[i]); highSize++; }
            if (i >= k) {
                int out = nums[i - k];
                toDelete.merge(out, 1, Integer::sum);
                if (out <= low.peek()) lowSize--; else highSize--;
            }
            // rebalance by live sizes (low = high or high + 1)
            if (lowSize > highSize + 1) { high.offer(low.poll()); lowSize--; highSize++; }
            else if (lowSize < highSize) { low.offer(high.poll()); lowSize++; highSize--; }
            prune(low, toDelete); prune(high, toDelete);
            if (lowSize > highSize + 1) { high.offer(low.poll()); lowSize--; highSize++; prune(low, toDelete); }
            else if (lowSize < highSize) { low.offer(high.poll()); lowSize++; highSize--; prune(high, toDelete); }
            if (i >= k - 1) res[i - k + 1] = k % 2 == 1 ? low.peek() : ((double) low.peek() + high.peek()) / 2;
        }
        return res;
    }
    static void prune(PriorityQueue<Integer> h, Map<Integer, Integer> del) {
        while (!h.isEmpty() && del.getOrDefault(h.peek(), 0) > 0) { del.merge(h.peek(), -1, Integer::sum); h.poll(); }
    }

    public static void main(String[] args) {
        check("example 1", new double[]{1, -1, -1, 3, 5, 6}, medianSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3));
        check("example 2", new double[]{2, 3, 3, 3, 2, 3, 2}, medianSlidingWindow(new int[]{1, 2, 3, 4, 2, 3, 1, 4, 2}, 3));
        check("overflow", new double[]{2147483647.0}, medianSlidingWindow(new int[]{2147483647, 2147483647}, 2));
        Random r = new Random(160);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(25), -10, 10);
            int k = 1 + r.nextInt(a.length);
            double[] want = viaSort(a, k);
            same("sorted list", want, viaSortedList(a, k));
            same("treesets", want, medianSlidingWindow(a, k));
            same("lazy heaps", want, viaLazyHeaps(a, k));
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
