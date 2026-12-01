/*
 * ============================================================================
 *  HARD 02 : RECTANGLE AREA II  (revisited: sweep with merged intervals)   LeetCode #850
 *  https://leetcode.com/problems/rectangle-area-ii/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java H02_RectangleAreaII.java
 *  Full write-up (grid, sweep + covered-length segment tree): 10-Advanced-Algorithms/117-Segment-Tree/Hard/H03_RectangleAreaII.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The SWEEP part on its own, without the segment tree: walk x-events in order; between two consecutive
 *    x's the covered y-length is the union length of the ACTIVE y-intervals — recompute it by sorting and
 *    merging them (O(n log n) per event). With n <= 200 that's ~n^2 log n — plenty, and much simpler to code
 *    in an interview. The segment tree version makes each event O(log n).
 *      [[0,0,2,2],[1,0,2,3],[1,0,3,1]] -> 6        [[0,0,1000000000,1000000000]] -> 49
 *
 *  APPROACH 1 · COMPRESSED GRID                          Time O(n^3)
 *  APPROACH 2 · x-SWEEP, MERGE ACTIVE y-INTERVALS PER EVENT   Time O(n^2 log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Between two x-events the set of rectangles crossing the strip is fixed, so the area there is the union
 *     length of their y-intervals times the strip width. I recompute that union by merging sorted intervals."
 * ============================================================================
 */

import java.util.*;

public class H02_RectangleAreaII {

    static final long MOD = 1_000_000_007L;

    static int grid(int[][] rects) {
        TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>(); for (int[] r : rects) { xs.add(r[0]); xs.add(r[2]); ys.add(r[1]); ys.add(r[3]); }
        Integer[] X = xs.toArray(new Integer[0]), Y = ys.toArray(new Integer[0]); long area = 0;
        for (int i = 0; i + 1 < X.length; i++) for (int j = 0; j + 1 < Y.length; j++) { for (int[] r : rects) if (r[0] <= X[i] && X[i + 1] <= r[2] && r[1] <= Y[j] && Y[j + 1] <= r[3]) { area += (long) (X[i + 1] - X[i]) * (Y[j + 1] - Y[j]); break; } }
        return (int) (area % MOD);
    }

    static int rectangleArea(int[][] rectangles) {
        TreeSet<Integer> xs = new TreeSet<>(); for (int[] r : rectangles) { xs.add(r[0]); xs.add(r[2]); }
        long area = 0; Integer prev = null;
        for (int x : xs) {
            if (prev != null) {
                List<int[]> active = new ArrayList<>();
                for (int[] r : rectangles) if (r[0] <= prev && x <= r[2]) active.add(new int[]{r[1], r[3]});
                active.sort(Comparator.comparingInt(a -> a[0]));
                long covered = 0; int curL = Integer.MIN_VALUE, curR = Integer.MIN_VALUE;
                for (int[] iv : active) {
                    if (iv[0] > curR) { covered += (long) curR - curL; curL = iv[0]; curR = iv[1]; }
                    else curR = Math.max(curR, iv[1]);
                }
                covered += (long) curR - curL;
                area += covered * (x - prev);
            }
            prev = x;
        }
        return (int) (area % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 6, rectangleArea(new int[][]{{0, 0, 2, 2}, {1, 0, 2, 3}, {1, 0, 3, 1}}));
        check("example 2", 49, rectangleArea(new int[][]{{0, 0, 1000000000, 1000000000}}));
        Random r = new Random(641);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(6); int[][] rs = new int[n][]; for (int i = 0; i < n; i++) { int x1 = r.nextInt(15), y1 = r.nextInt(15); rs[i] = new int[]{x1, y1, x1 + 1 + r.nextInt(8), y1 + 1 + r.nextInt(8)}; } same("random", grid(rs), rectangleArea(rs)); }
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
