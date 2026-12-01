/*
 * ============================================================================
 *  MEDIUM 02 : K CLOSEST POINTS TO ORIGIN                     LeetCode #973
 *  https://leetcode.com/problems/k-closest-points-to-origin/
 *  Stage 3 · Pattern 26 · Quick Select
 *  Run:  java M02_KClosestPoints.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the k points closest to (0, 0) (Euclidean), in any order.
 *      [[1,3],[-2,2]], k=1 -> [[-2,2]]       (dist² 10 vs 8)
 *
 *  HOW TO THINK ABOUT IT
 *    Compare SQUARED distances (no sqrt, no floating point). We need the k smallest
 *    keys, in any order -> exactly what one quickselect provides: after selecting
 *    position k-1, everything left of it is among the k smallest.
 *
 *      points   (3,3) (5,-1) (-2,4)      dist²  18  26  20      k = 2
 *      select index 1 -> [(3,3), (-2,4) | (5,-1)]  -> first 2
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort by distance, take k -> O(n log n).
 *    2. Max-heap of size k (evict the farthest) -> O(n log k); good for streams.
 *    3. Quickselect on squared distance -> O(n) expected.
 *
 *  APPROACH 1 · BRUTE FORCE — sort by distance            Time O(n log n)     Space O(n)
 *  APPROACH 2 · MAX-HEAP OF SIZE k                        Time O(n log k)     Space O(k)
 *  APPROACH 3 · QUICKSELECT (best)                        Time O(n) expected  Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    "Any order" means we don't need to sort the k answers, only separate them from
 *    the rest: a selection, not a sort.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort by x² + y² and take the first k."
 *    Heap:  "Keep the k closest in a max-heap keyed by distance; a closer point replaces the
 *            farthest. O(n log k)."
 *    Select:"Quickselect on squared distance so the k closest end up in the first k slots.
 *            Expected O(n), in place."
 *
 *  EDGE CASES   ties in distance; k = n; overflow (x² + y² fits in int for |x|,|y| <= 10^4).
 * ============================================================================
 */

import java.util.*;

public class M02_KClosestPoints {

    static int d(int[] p) { return p[0] * p[0] + p[1] * p[1]; }

    static int[][] kClosestSort(int[][] pts, int k) {
        int[][] a = pts.clone();
        Arrays.sort(a, Comparator.comparingInt(M02_KClosestPoints::d));
        return Arrays.copyOf(a, k);
    }

    static int[][] kClosestHeap(int[][] pts, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> d(y) - d(x));   // farthest on top
        for (int[] p : pts) { pq.offer(p); if (pq.size() > k) pq.poll(); }
        return pq.toArray(new int[0][]);
    }

    static final Random RND = new Random(6);

    static int[][] kClosest(int[][] pts, int k) {
        int[][] a = pts.clone();
        int lo = 0, hi = a.length - 1, target = k - 1;
        while (lo < hi) {
            int pivot = d(a[lo + RND.nextInt(hi - lo + 1)]);
            int lt = lo, i = lo, gt = hi;
            while (i <= gt) {
                int di = d(a[i]);
                if (di < pivot) swap(a, lt++, i++);
                else if (di > pivot) swap(a, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1;
            else if (target > gt) lo = gt + 1;
            else break;                                     // position k-1 is settled
        }
        return Arrays.copyOf(a, k);
    }
    static void swap(int[][] a, int i, int j) { int[] t = a[i]; a[i] = a[j]; a[j] = t; }

    /** Sorted distances of the answer: ties may choose different points with the same distance. */
    static List<Integer> dists(int[][] pts) { List<Integer> l = new ArrayList<>(); for (int[] p : pts) l.add(d(p)); Collections.sort(l); return l; }

    public static void main(String[] args) {
        check("example 1", List.of(8), dists(kClosest(new int[][]{{1, 3}, {-2, 2}}, 1)));
        check("example 2", List.of(18, 20), dists(kClosest(new int[][]{{3, 3}, {5, -1}, {-2, 4}}, 2)));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(10);
            int[][] pts = new int[n][];
            for (int i = 0; i < n; i++) pts[i] = new int[]{r.nextInt(11) - 5, r.nextInt(11) - 5};
            int k = 1 + r.nextInt(n);
            List<Integer> want = dists(kClosestSort(pts, k));
            same("heap", want, dists(kClosestHeap(pts, k)));
            same("select", want, dists(kClosest(pts, k)));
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
