/*
 * ============================================================================
 *  MEDIUM 03 : K CLOSEST POINTS TO ORIGIN  (revisited as a heap)   LeetCode #973
 *  https://leetcode.com/problems/k-closest-points-to-origin/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java M03_KClosestPoints.java
 *  Full write-up (sort, heap, quickselect):
 *    03-Sorting-and-Searching/26-Quick-Select/Medium/M02_KClosestPoints.java
 * ============================================================================
 *
 *  WHY IT'S A TOP-K PROBLEM
 *    "k smallest distances" -> MAX heap of size k keyed by x² + y² (no sqrt needed: it
 *    preserves order). The farthest of the kept points is evicted when a closer one comes.
 *      [[3,3],[5,-1],[-2,4]], k 2 -> [[3,3],[-2,4]]   (18, 26, 20)
 *
 *  APPROACH 1 · SORT BY DISTANCE                         Time O(n log n)
 *  APPROACH 2 · SIZE-k MAX HEAP                          Time O(n log k)  Space O(k)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Max-heap on squared distance capped at k; the root is the farthest of the current best k, so a
 *     closer point replaces it. Good for streams; quickselect gives expected O(n) if needed."
 * ============================================================================
 */

import java.util.*;

public class M03_KClosestPoints {

    static int d(int[] p) { return p[0] * p[0] + p[1] * p[1]; }

    static List<Integer> sortedDists(int[][] pts) { List<Integer> l = new ArrayList<>(); for (int[] p : pts) l.add(d(p)); Collections.sort(l); return l; }

    static int[][] kClosest(int[][] points, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> d(b) - d(a));
        for (int[] p : points) { pq.offer(p); if (pq.size() > k) pq.poll(); }
        return pq.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        check("example 1 point", "[[-2, 2]]", Arrays.deepToString(kClosest(new int[][]{{1, 3}, {-2, 2}}, 1)));
        check("example 2 distances", List.of(18, 20), sortedDists(kClosest(new int[][]{{3, 3}, {5, -1}, {-2, 4}}, 2)));
        Random r = new Random(152);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(30);
            int[][] pts = new int[n][];
            for (int i = 0; i < n; i++) pts[i] = new int[]{r.nextInt(41) - 20, r.nextInt(41) - 20};
            int k = 1 + r.nextInt(n);
            same("k smallest distances", sortedDists(pts).subList(0, k), sortedDists(kClosest(pts, k)));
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
