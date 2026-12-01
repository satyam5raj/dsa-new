/*
 * ============================================================================
 *  HARD 03 : RECTANGLE AREA II                                LeetCode #850
 *  https://leetcode.com/problems/rectangle-area-ii/
 *  Stage 10 · Pattern 117 · Segment Tree
 *  Run:  java H03_RectangleAreaII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Total area covered by the union of axis-aligned rectangles [x1,y1,x2,y2] (n <= 200, coordinates
 *    <= 10^9), mod 1e9+7.
 *      [[0,0,2,2],[1,0,2,3],[1,0,3,1]] -> 6        [[0,0,1000000000,1000000000]] -> 49
 *
 *  HOW TO THINK ABOUT IT
 *    Sweep a vertical line over x. Events: at x1 add [y1, y2), at x2 remove it. Between consecutive event
 *    x's, the covered area = (covered y-length) · Δx. The covered length is maintained by a segment tree over
 *    COMPRESSED y-coordinates where each node keeps:
 *        cnt  = how many active intervals cover this node's whole range
 *        len  = covered length inside the node = cnt > 0 ? full width : len(left) + len(right)
 *    No push-down needed: intervals are removed exactly as they were added.
 *
 *  APPROACH 1 · COMPRESSED GRID, MARK EVERY CELL         Time O(n^3)
 *  APPROACH 2 · SWEEP + COVERED-LENGTH SEGMENT TREE (best)   Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sweep x and keep the total covered length of the active y-intervals; area is that length times the gap
 *     to the next event. A segment tree over compressed y with a cover count per node gives the covered
 *     length in O(log n) per add/remove."
 *
 *  EDGE CASES   area up to 10^18 -> long, mod at the end; zero-width rectangles.
 * ============================================================================
 */

import java.util.*;

public class H03_RectangleAreaII {

    static final long MOD = 1_000_000_007L;

    static int grid(int[][] rects) {
        TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>(); for (int[] r : rects) { xs.add(r[0]); xs.add(r[2]); ys.add(r[1]); ys.add(r[3]); }
        Integer[] X = xs.toArray(new Integer[0]), Y = ys.toArray(new Integer[0]); long area = 0;
        for (int i = 0; i + 1 < X.length; i++) for (int j = 0; j + 1 < Y.length; j++) {
            boolean covered = false; for (int[] r : rects) if (r[0] <= X[i] && X[i + 1] <= r[2] && r[1] <= Y[j] && Y[j + 1] <= r[3]) { covered = true; break; }
            if (covered) area += (long) (X[i + 1] - X[i]) * (Y[j + 1] - Y[j]);
        }
        return (int) (area % MOD);
    }

    static int[] ys; static int[] cnt; static long[] len;
    static void update(int node, int l, int r, int ql, int qr, int d) {          // node covers [ys[l], ys[r+1])
        if (qr < l || r < ql) return;
        if (ql <= l && r <= qr) cnt[node] += d;
        else { int m = (l + r) / 2; update(2 * node, l, m, ql, qr, d); update(2 * node + 1, m + 1, r, ql, qr, d); }
        if (cnt[node] > 0) len[node] = ys[r + 1] - ys[l];
        else if (l == r) len[node] = 0;
        else len[node] = len[2 * node] + len[2 * node + 1];
    }

    static int rectangleArea(int[][] rectangles) {
        TreeSet<Integer> ySet = new TreeSet<>(); for (int[] r : rectangles) { ySet.add(r[1]); ySet.add(r[3]); }
        ys = ySet.stream().mapToInt(Integer::intValue).toArray();
        int segs = ys.length - 1; if (segs <= 0) return 0;
        cnt = new int[4 * segs]; len = new long[4 * segs];
        List<int[]> events = new ArrayList<>();                                 // {x, +1/−1, y1, y2}
        for (int[] r : rectangles) { if (r[0] == r[2] || r[1] == r[3]) continue; events.add(new int[]{r[0], 1, r[1], r[3]}); events.add(new int[]{r[2], -1, r[1], r[3]}); }
        events.sort(Comparator.comparingInt(e -> e[0]));
        long area = 0; int prevX = events.isEmpty() ? 0 : events.get(0)[0];
        for (int[] e : events) {
            area += len[1] * (e[0] - prevX);
            prevX = e[0];
            int lo = Arrays.binarySearch(ys, e[2]), hi = Arrays.binarySearch(ys, e[3]) - 1;
            update(1, 0, segs - 1, lo, hi, e[1]);
        }
        return (int) (area % MOD);
    }

    public static void main(String[] args) {
        check("example 1", 6, rectangleArea(new int[][]{{0, 0, 2, 2}, {1, 0, 2, 3}, {1, 0, 3, 1}}));
        check("example 2", 49, rectangleArea(new int[][]{{0, 0, 1000000000, 1000000000}}));
        Random r = new Random(622);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(6); int[][] rs = new int[n][];
            for (int i = 0; i < n; i++) { int x1 = r.nextInt(15), y1 = r.nextInt(15); rs[i] = new int[]{x1, y1, x1 + 1 + r.nextInt(8), y1 + 1 + r.nextInt(8)}; }
            same("random", grid(rs), rectangleArea(rs));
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
