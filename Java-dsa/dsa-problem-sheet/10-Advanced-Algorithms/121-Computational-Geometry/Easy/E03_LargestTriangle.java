/*
 * ============================================================================
 *  EASY 03 : LARGEST TRIANGLE AREA                            LeetCode #812
 *  https://leetcode.com/problems/largest-triangle-area/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java E03_LargestTriangle.java
 * ============================================================================
 *
 *  PROBLEM
 *    Largest area of a triangle formed by any three of the points (n <= 50).
 *      [[0,0],[0,1],[1,0],[0,2],[2,0]] -> 2.0        [[1,0],[0,0],[0,1]] -> 0.5
 *
 *  HOW TO THINK ABOUT IT
 *    Area = |cross(a, b, c)| / 2 — exact in integers until the final halving. With n <= 50, all C(n,3)
 *    triples is ~20k: fine. (For huge n: the optimal triangle uses convex-hull vertices; rotating techniques
 *    then give O(h^2) — worth mentioning, not needed here.)
 *
 *  APPROACH 1 · HERON'S FORMULA WITH SIDE LENGTHS (doubles)   Time O(n^3) — rounding
 *  APPROACH 2 · CROSS PRODUCT OVER ALL TRIPLES (best)         Time O(n^3)  exact until /2
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Twice a triangle's area is the absolute cross product of two edge vectors, so I try every triple with
 *     integer math and divide by two once at the end."
 *
 *  EDGE CASES   collinear points give 0.
 * ============================================================================
 */

import java.util.*;

public class E03_LargestTriangle {

    static double heron(int[][] p) {
        double best = 0;
        for (int i = 0; i < p.length; i++) for (int j = i + 1; j < p.length; j++) for (int k = j + 1; k < p.length; k++) {
            double a = Math.hypot(p[i][0] - p[j][0], p[i][1] - p[j][1]), b = Math.hypot(p[j][0] - p[k][0], p[j][1] - p[k][1]), c = Math.hypot(p[k][0] - p[i][0], p[k][1] - p[i][1]), s = (a + b + c) / 2;
            best = Math.max(best, Math.sqrt(Math.max(0, s * (s - a) * (s - b) * (s - c))));
        }
        return best;
    }

    static double largestTriangleArea(int[][] points) {
        long best = 0; int n = points.length;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) for (int k = j + 1; k < n; k++) {
            long cr = (long) (points[j][0] - points[i][0]) * (points[k][1] - points[i][1]) - (long) (points[j][1] - points[i][1]) * (points[k][0] - points[i][0]);
            best = Math.max(best, Math.abs(cr));
        }
        return best / 2.0;
    }

    public static void main(String[] args) {
        check("example 1", 2.0, largestTriangleArea(new int[][]{{0, 0}, {0, 1}, {1, 0}, {0, 2}, {2, 0}}));
        check("example 2", 0.5, largestTriangleArea(new int[][]{{1, 0}, {0, 0}, {0, 1}}));
        Random r = new Random(645);
        for (int t = 0; t < 300; t++) { int[][] p = new int[3 + r.nextInt(6)][]; for (int i = 0; i < p.length; i++) p[i] = new int[]{r.nextInt(21) - 10, r.nextInt(21) - 10}; same("random", true, Math.abs(heron(p) - largestTriangleArea(p)) < 1e-6); }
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
