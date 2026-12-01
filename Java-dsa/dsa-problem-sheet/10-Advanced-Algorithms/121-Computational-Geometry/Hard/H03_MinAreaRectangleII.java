/*
 * ============================================================================
 *  HARD 03 : MINIMUM AREA RECTANGLE II                        LeetCode #963
 *  https://leetcode.com/problems/minimum-area-rectangle-ii/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java H03_MinAreaRectangleII.java
 * ============================================================================
 *
 *  PROBLEM
 *    Distinct points (n <= 50). Minimum area of a rectangle (ANY orientation) with 4 of them as corners, or 0.
 *      [[1,2],[2,1],[1,0],[0,1]] -> 2.0      [[0,1],[2,1],[1,1],[1,0],[2,0]] -> 1.0      [[0,3],[1,2],[3,1],[1,3],[2,1]] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    A quadrilateral is a rectangle iff its two DIAGONALS have the same midpoint and the same length. So group
 *    all pairs (i, j) by key (x_i + x_j, y_i + y_j, |p_i − p_j|^2) — integer-exact. Any two pairs in a group
 *    form a rectangle: corners a, b (one diagonal) and c (from the other); area = |ac| · |bc|.
 *
 *  APPROACH 1 · ALL QUADRUPLES, TEST RIGHT ANGLES        Time O(n^4)
 *  APPROACH 2 · GROUP DIAGONALS BY (MIDPOINT, LENGTH) (best)   Time O(n^2 + pairs per group^2) ~ O(n^3) worst
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two segments are the diagonals of a rectangle exactly when they share a midpoint and have equal length.
 *     I bucket every pair by that (using doubled midpoints so it stays integer) and combine pairs within a
 *     bucket; the area is the product of two adjacent side lengths."
 *
 *  EDGE CASES   no rectangle -> 0; axis-aligned rectangles are included.
 * ============================================================================
 */

import java.util.*;

public class H03_MinAreaRectangleII {

    static double brute(int[][] p) {
        int n = p.length; double best = Double.MAX_VALUE;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) for (int c = 0; c < n; c++) {
            if (a == b || b == c || a == c) continue;
            long dot = (long) (p[b][0] - p[a][0]) * (p[c][0] - p[a][0]) + (long) (p[b][1] - p[a][1]) * (p[c][1] - p[a][1]);
            if (dot != 0) continue;                                             // right angle at a
            int dx = p[b][0] + p[c][0] - p[a][0], dy = p[b][1] + p[c][1] - p[a][1];
            for (int[] q : p) if (q[0] == dx && q[1] == dy) {
                double area = Math.hypot(p[b][0] - p[a][0], p[b][1] - p[a][1]) * Math.hypot(p[c][0] - p[a][0], p[c][1] - p[a][1]);
                if (area > 0) best = Math.min(best, area);
            }
        }
        return best == Double.MAX_VALUE ? 0 : best;
    }

    static double minAreaFreeRect(int[][] points) {
        int n = points.length; Map<String, List<int[]>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) {
            long dx = points[i][0] - points[j][0], dy = points[i][1] - points[j][1];
            String key = (points[i][0] + points[j][0]) + "," + (points[i][1] + points[j][1]) + "," + (dx * dx + dy * dy);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(new int[]{i, j});
        }
        double best = Double.MAX_VALUE;
        for (List<int[]> g : groups.values())
            for (int x = 0; x < g.size(); x++) for (int y = x + 1; y < g.size(); y++) {
                int[] a = points[g.get(x)[0]], b = points[g.get(x)[1]], c = points[g.get(y)[0]];
                double area = Math.hypot(a[0] - c[0], a[1] - c[1]) * Math.hypot(b[0] - c[0], b[1] - c[1]);
                best = Math.min(best, area);
            }
        return best == Double.MAX_VALUE ? 0 : best;
    }

    public static void main(String[] args) {
        check("example 1", true, Math.abs(minAreaFreeRect(new int[][]{{1, 2}, {2, 1}, {1, 0}, {0, 1}}) - 2.0) < 1e-5);
        check("example 2", true, Math.abs(minAreaFreeRect(new int[][]{{0, 1}, {2, 1}, {1, 1}, {1, 0}, {2, 0}}) - 1.0) < 1e-5);
        check("example 3", 0.0, minAreaFreeRect(new int[][]{{0, 3}, {1, 2}, {3, 1}, {1, 3}, {2, 1}}));
        Random r = new Random(652);
        for (int t = 0; t < 300; t++) {
            Set<String> used = new HashSet<>(); List<int[]> l = new ArrayList<>();
            for (int k = 0; k < 4 + r.nextInt(8); k++) { int[] q = {r.nextInt(5), r.nextInt(5)}; if (used.add(q[0] + "," + q[1])) l.add(q); }
            int[][] p = l.toArray(new int[0][]); same("random", true, Math.abs(brute(p) - minAreaFreeRect(p)) < 1e-6);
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
