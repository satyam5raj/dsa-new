/*
 * ============================================================================
 *  HARD 02 : THE SKYLINE PROBLEM                              LeetCode #218
 *  https://leetcode.com/problems/the-skyline-problem/
 *  Stage 3 · Pattern 30 · Divide and Conquer
 *  Run:  java H02_SkylineProblem.java
 * ============================================================================
 *
 *  PROBLEM
 *    buildings[i] = [left, right, height] (rectangles on flat ground, sorted by left).
 *    Return the skyline as "key points" [x, height]: where the outline's height
 *    changes. No two consecutive key points may have the same height; the last point
 *    has height 0.
 *      [[2,9,10],[3,7,15],[5,12,12],[15,20,10],[19,24,8]]
 *      -> [[2,10],[3,15],[7,12],[12,0],[15,10],[20,8],[24,0]]
 *
 *  HOW TO THINK ABOUT IT
 *         15 ┌───┐
 *         12 │   └──┐
 *         10┌┘      │   ┌──┐
 *          8│       │   │  └──┐
 *           2 3   7 12  15 20 24
 *
 *    DIVIDE AND CONQUER: the skyline of n buildings = MERGE(skyline of left half,
 *    skyline of right half). Merging two skylines is like merging two sorted lists:
 *    walk key points in x order, remembering each skyline's current height; the
 *    merged height at x is max(h1, h2); emit a point only when it changes.
 *
 *    SWEEP + HEAP (also O(n log n)): events at every left/right edge; a max-heap of
 *    active heights; the skyline height is the heap's max after processing each x.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: collect every edge x; for each x, the height is the max height of the
 *       buildings covering [x, next x) -> O(n^2).
 *    2. D&C merge of skylines -> O(n log n).
 *    3. Line sweep with a max-heap (TreeMap for removals) -> O(n log n).
 *
 *  APPROACH 1 · BRUTE FORCE — height at every edge        Time O(n^2)      Space O(n)
 *  APPROACH 2 · DIVIDE AND CONQUER MERGE (best fit here)  Time O(n log n)  Space O(n)
 *  APPROACH 3 · SWEEP WITH A TREEMAP OF HEIGHTS           Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute recomputes each x against all buildings. The merge combines two
 *    already-correct skylines in linear time, so the total is n log n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For every distinct edge coordinate find the tallest building covering it and emit
 *            a point when the height changes: O(n^2)."
 *    D&C:   "Split the buildings, build both skylines recursively, and merge them like merging
 *            sorted lists, tracking the current height of each side; the merged height is the
 *            max. Emit only changes. O(n log n)."
 *    Sweep: "Sort start and end events; keep active heights in a TreeMap (counts); after each x
 *            the current max height is the skyline height there."
 *
 *  EDGE CASES   touching buildings with equal height (no duplicate points); nested buildings.
 * ============================================================================
 */

import java.util.*;

public class H02_SkylineProblem {

    static List<List<Integer>> skylineBrute(int[][] b) {
        TreeSet<Integer> xs = new TreeSet<>();
        for (int[] x : b) { xs.add(x[0]); xs.add(x[1]); }
        List<List<Integer>> res = new ArrayList<>();
        int prev = 0;
        for (int x : xs) {
            int h = 0;
            for (int[] k : b) if (k[0] <= x && x < k[1]) h = Math.max(h, k[2]);   // covers [x, next)
            if (h != prev) { res.add(List.of(x, h)); prev = h; }
        }
        return res;
    }

    static List<List<Integer>> getSkyline(int[][] b) { return b.length == 0 ? new ArrayList<>() : dc(b, 0, b.length - 1); }
    private static List<List<Integer>> dc(int[][] b, int lo, int hi) {
        if (lo == hi) {
            List<List<Integer>> one = new ArrayList<>();
            one.add(List.of(b[lo][0], b[lo][2]));
            one.add(List.of(b[lo][1], 0));
            return one;
        }
        int mid = (lo + hi) >>> 1;
        return mergeSkylines(dc(b, lo, mid), dc(b, mid + 1, hi));
    }
    private static List<List<Integer>> mergeSkylines(List<List<Integer>> A, List<List<Integer>> B) {
        List<List<Integer>> res = new ArrayList<>();
        int i = 0, j = 0, hA = 0, hB = 0;
        while (i < A.size() || j < B.size()) {
            int x;
            if (j >= B.size() || (i < A.size() && A.get(i).get(0) < B.get(j).get(0))) { x = A.get(i).get(0); hA = A.get(i++).get(1); }
            else if (i >= A.size() || B.get(j).get(0) < A.get(i).get(0)) { x = B.get(j).get(0); hB = B.get(j++).get(1); }
            else { x = A.get(i).get(0); hA = A.get(i++).get(1); hB = B.get(j++).get(1); }   // same x: take both
            int h = Math.max(hA, hB);
            if (res.isEmpty() || res.get(res.size() - 1).get(1) != h) {
                if (!res.isEmpty() && res.get(res.size() - 1).get(0) == x) res.remove(res.size() - 1);
                if (res.isEmpty() || res.get(res.size() - 1).get(1) != h) res.add(List.of(x, h));
            }
        }
        return res;
    }

    static List<List<Integer>> skylineSweep(int[][] b) {
        List<int[]> ev = new ArrayList<>();
        for (int[] k : b) { ev.add(new int[]{k[0], -k[2]}); ev.add(new int[]{k[1], k[2]}); }   // start: negative height
        ev.sort((p, q) -> p[0] != q[0] ? p[0] - q[0] : p[1] - q[1]);   // starts (taller first) before ends
        TreeMap<Integer, Integer> active = new TreeMap<>();
        active.put(0, 1);
        List<List<Integer>> res = new ArrayList<>();
        int prev = 0;
        for (int[] e : ev) {
            if (e[1] < 0) active.merge(-e[1], 1, Integer::sum);
            else if (active.merge(e[1], -1, Integer::sum) == 0) active.remove(e[1]);
            int h = active.lastKey();
            if (h != prev) {
                if (!res.isEmpty() && res.get(res.size() - 1).get(0) == e[0]) res.remove(res.size() - 1);
                if (res.isEmpty() || res.get(res.size() - 1).get(1) != h) res.add(List.of(e[0], h));
                prev = h;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[][] ex = {{2, 9, 10}, {3, 7, 15}, {5, 12, 12}, {15, 20, 10}, {19, 24, 8}};
        List<List<Integer>> want = List.of(List.of(2, 10), List.of(3, 15), List.of(7, 12), List.of(12, 0), List.of(15, 10), List.of(20, 8), List.of(24, 0));
        check("example 1", want, getSkyline(ex));
        check("touching equal heights", List.of(List.of(0, 3), List.of(5, 0)), getSkyline(new int[][]{{0, 2, 3}, {2, 5, 3}}));
        Random r = new Random(7);
        for (int t = 0; t < 500; t++) {
            int n = 1 + r.nextInt(6);
            int[][] b = new int[n][];
            for (int i = 0; i < n; i++) { int L = r.nextInt(10); b[i] = new int[]{L, L + 1 + r.nextInt(6), 1 + r.nextInt(5)}; }
            Arrays.sort(b, Comparator.comparingInt(x -> x[0]));
            List<List<Integer>> w = skylineBrute(b);
            same("d&c #" + t, w, getSkyline(b));
            same("sweep #" + t, w, skylineSweep(b));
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
