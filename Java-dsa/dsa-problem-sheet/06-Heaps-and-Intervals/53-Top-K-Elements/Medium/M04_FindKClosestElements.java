/*
 * ============================================================================
 *  MEDIUM 04 : FIND K CLOSEST ELEMENTS                        LeetCode #658
 *  https://leetcode.com/problems/find-k-closest-elements/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java M04_FindKClosestElements.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted array arr. Return the k elements closest to x, in ascending order. a is closer
 *    than b if |a - x| < |b - x|, or equal distance and a < b.
 *      [1,2,3,4,5], k 4, x 3 -> [1,2,3,4]       x -1 -> [1,2,3,4]
 *
 *  HOW TO THINK ABOUT IT
 *    Generic top-k: max heap of size k keyed by (distance, value) -> O(n log k).
 *    But the array is SORTED: the answer is a CONTIGUOUS window of length k.
 *      - Shrink: start with the whole array; drop whichever end is farther until k remain.
 *      - Binary search the window's left edge L in [0, n-k]: compare x - arr[mid] with
 *        arr[mid+k] - x. If x is closer to arr[mid+k], the window should move right.
 *
 *        arr 1 2 3 4 5, k 4, x 3: mid 0 -> x-arr[0] = 2 vs arr[4]-x = 2 -> not strictly
 *        greater -> keep left -> L = 0 -> [1,2,3,4]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort by (|a - x|, a), take k, sort again -> O(n log n).
 *    2. Size-k max heap -> O(n log k).
 *    3. Two-pointer shrink -> O(n).
 *    4. Binary search on the window start -> O(log(n - k) + k).
 *
 *  APPROACH 1 · SORT BY DISTANCE                         Time O(n log n)
 *  APPROACH 2 · SIZE-k HEAP                              Time O(n log k)
 *  APPROACH 3 · SHRINK FROM BOTH ENDS                    Time O(n)
 *  APPROACH 4 · BINARY SEARCH THE WINDOW START (best)    Time O(log(n-k) + k)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Using the sorted order, only the window's position needs searching, not every element.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Heap:   "Max-heap on (distance, value); evict the worst when size > k; sort the result."
 *    Shrink: "The answer is a window; while it's longer than k, remove the end that is farther
 *             from x (ties remove the right end)."
 *    BS:     "Binary search L: if x − arr[mid] > arr[mid + k] − x, the window starting at mid is
 *             worse than the one starting at mid + 1, so go right; otherwise go left."
 *
 *  EDGE CASES   x outside the array range; duplicates; k = n.
 * ============================================================================
 */

import java.util.*;

public class M04_FindKClosestElements {

    static List<Integer> viaSort(int[] arr, int k, int x) {
        List<Integer> l = new ArrayList<>(); for (int a : arr) l.add(a);
        l.sort((a, b) -> Math.abs(a - x) != Math.abs(b - x) ? Math.abs(a - x) - Math.abs(b - x) : a - b);
        List<Integer> res = new ArrayList<>(l.subList(0, k)); Collections.sort(res); return res;
    }

    static List<Integer> viaHeap(int[] arr, int k, int x) {
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> Math.abs(a - x) != Math.abs(b - x) ? Math.abs(b - x) - Math.abs(a - x) : b - a);
        for (int a : arr) { pq.offer(a); if (pq.size() > k) pq.poll(); }
        List<Integer> res = new ArrayList<>(pq); Collections.sort(res); return res;
    }

    static List<Integer> viaShrink(int[] arr, int k, int x) {
        int lo = 0, hi = arr.length - 1;
        while (hi - lo + 1 > k) { if (x - arr[lo] <= arr[hi] - x) hi--; else lo++; }
        List<Integer> res = new ArrayList<>(); for (int i = lo; i <= hi; i++) res.add(arr[i]); return res;
    }

    static List<Integer> findClosestElements(int[] arr, int k, int x) {
        int lo = 0, hi = arr.length - k;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (x - arr[mid] > arr[mid + k] - x) lo = mid + 1;      // window starting at mid+1 is better
            else hi = mid;
        }
        List<Integer> res = new ArrayList<>();
        for (int i = lo; i < lo + k; i++) res.add(arr[i]);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of(1, 2, 3, 4), findClosestElements(new int[]{1, 2, 3, 4, 5}, 4, 3));
        check("example 2", List.of(1, 2, 3, 4), findClosestElements(new int[]{1, 2, 3, 4, 5}, 4, -1));
        check("duplicates", List.of(1, 1, 2, 3), findClosestElements(new int[]{1, 1, 2, 3, 4, 5}, 4, -1));
        Random r = new Random(153);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(20), -15, 15); Arrays.sort(a);
            int k = 1 + r.nextInt(a.length), x = r.nextInt(41) - 20;
            List<Integer> want = viaSort(a, k, x);
            same("heap", want, viaHeap(a, k, x));
            same("shrink", want, viaShrink(a, k, x));
            same("binary search", want, findClosestElements(a, k, x));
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
