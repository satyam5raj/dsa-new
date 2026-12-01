/*
 * ============================================================================
 *  HARD 03 : PERFECT RECTANGLE                                LeetCode #391
 *  https://leetcode.com/problems/perfect-rectangle/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java H03_PerfectRectangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Do the axis-aligned rectangles (n <= 2·10^4) together form an exact cover of one rectangle — no gaps, no
 *    overlaps?
 *      [[1,1,3,3],[3,1,4,2],[3,2,4,4],[1,3,2,4],[2,3,3,4]] -> true
 *      [[1,1,2,3],[1,3,2,4],[3,1,4,2],[3,2,4,4]] -> false (gap)
 *      [[1,1,3,3],[3,1,4,2],[1,3,2,4],[2,2,4,4]] -> false (overlap)
 *
 *  HOW TO THINK ABOUT IT
 *    Two invariants of a perfect cover:
 *      1. Σ areas == area of the bounding box;
 *      2. every corner point appears an EVEN number of times except the 4 bounding-box corners (exactly once):
 *         interior corners are shared by 2 or 4 rectangles. Toggle corners in a set; at the end the set must
 *         be exactly the 4 outer corners.
 *    Either check alone can be fooled (a gap and an overlap of equal size keep the area right); together
 *    they are sufficient. (A sweep line with an interval tree checking overlaps is the heavier alternative.)
 *
 *  APPROACH 1 · FILL A GRID AND CHECK EACH CELL COVERED ONCE   Time O(area)  (small coordinates only)
 *  APPROACH 2 · AREA + CORNER PARITY (best)                    Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "If the pieces tile the bounding box, their areas add up to it, and every inside corner is shared by an
 *     even number of pieces while the four outer corners appear once. Overlaps or gaps break one of those."
 *
 *  EDGE CASES   single rectangle -> true; area equal but with overlap + gap -> caught by corners.
 * ============================================================================
 */

import java.util.*;

public class H03_PerfectRectangle {

    static boolean grid(int[][] rects) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (int[] r : rects) { minX = Math.min(minX, r[0]); minY = Math.min(minY, r[1]); maxX = Math.max(maxX, r[2]); maxY = Math.max(maxY, r[3]); }
        int[][] cnt = new int[maxX - minX][maxY - minY];
        for (int[] r : rects) for (int x = r[0]; x < r[2]; x++) for (int y = r[1]; y < r[3]; y++) cnt[x - minX][y - minY]++;
        for (int[] row : cnt) for (int c : row) if (c != 1) return false;
        return true;
    }

    static boolean isRectangleCover(int[][] rectangles) {
        long area = 0; int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        Set<Long> corners = new HashSet<>();
        for (int[] r : rectangles) {
            minX = Math.min(minX, r[0]); minY = Math.min(minY, r[1]); maxX = Math.max(maxX, r[2]); maxY = Math.max(maxY, r[3]);
            area += (long) (r[2] - r[0]) * (r[3] - r[1]);
            for (long c : new long[]{key(r[0], r[1]), key(r[0], r[3]), key(r[2], r[1]), key(r[2], r[3])}) if (!corners.add(c)) corners.remove(c);
        }
        if (area != (long) (maxX - minX) * (maxY - minY)) return false;
        return corners.size() == 4 && corners.contains(key(minX, minY)) && corners.contains(key(minX, maxY)) && corners.contains(key(maxX, minY)) && corners.contains(key(maxX, maxY));
    }
    private static long key(int x, int y) { return ((long) x << 32) ^ (y & 0xffffffffL); }

    public static void main(String[] args) {
        check("example 1", true, isRectangleCover(new int[][]{{1, 1, 3, 3}, {3, 1, 4, 2}, {3, 2, 4, 4}, {1, 3, 2, 4}, {2, 3, 3, 4}}));
        check("example 2", false, isRectangleCover(new int[][]{{1, 1, 2, 3}, {1, 3, 2, 4}, {3, 1, 4, 2}, {3, 2, 4, 4}}));
        check("example 3", false, isRectangleCover(new int[][]{{1, 1, 3, 3}, {3, 1, 4, 2}, {1, 3, 2, 4}, {2, 2, 4, 4}}));
        Random r = new Random(642);
        for (int t = 0; t < 400; t++) {
            List<int[]> rs = new ArrayList<>();
            if (r.nextBoolean()) {                                               // build a real tiling by recursive cuts
                Deque<int[]> st = new ArrayDeque<>(); st.push(new int[]{0, 0, 2 + r.nextInt(5), 2 + r.nextInt(5)});
                while (!st.isEmpty()) { int[] c = st.pop(); boolean v = r.nextBoolean(); int w = c[2] - c[0], h = c[3] - c[1];
                    if (v && w > 1 && r.nextInt(3) > 0) { int m = c[0] + 1 + r.nextInt(w - 1); st.push(new int[]{c[0], c[1], m, c[3]}); st.push(new int[]{m, c[1], c[2], c[3]}); }
                    else if (!v && h > 1 && r.nextInt(3) > 0) { int m = c[1] + 1 + r.nextInt(h - 1); st.push(new int[]{c[0], c[1], c[2], m}); st.push(new int[]{c[0], m, c[2], c[3]}); }
                    else rs.add(c); }
                if (r.nextInt(3) == 0 && rs.size() > 1) rs.remove(r.nextInt(rs.size()));                       // make a gap
                else if (r.nextInt(3) == 0) rs.add(rs.get(r.nextInt(rs.size())).clone());                     // make an overlap
            } else for (int i = 0; i < 1 + r.nextInt(4); i++) { int x = r.nextInt(5), y = r.nextInt(5); rs.add(new int[]{x, y, x + 1 + r.nextInt(3), y + 1 + r.nextInt(3)}); }
            int[][] a = rs.toArray(new int[0][]);
            same("random", grid(a), isRectangleCover(a));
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
