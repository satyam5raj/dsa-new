/*
 * ============================================================================
 *  MEDIUM 02 : RECTANGLE AREA                                 LeetCode #223
 *  https://leetcode.com/problems/rectangle-area/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java M02_RectangleArea.java
 * ============================================================================
 *
 *  PROBLEM
 *    Total area covered by two axis-aligned rectangles (coordinates in [−10^4, 10^4]).
 *      (-3,0,3,4) and (0,-1,9,2) -> 45        (-2,-2,2,2) twice -> 16
 *
 *  HOW TO THINK ABOUT IT
 *    Inclusion–exclusion: areaA + areaB − overlap. The overlap is a rectangle with
 *        width  = max(0, min(ax2, bx2) − max(ax1, bx1)),   height likewise on y.
 *    The max(0, …) handles disjoint rectangles in one formula.
 *
 *  APPROACH 1 · COUNT UNIT CELLS COVERED BY EITHER       Time O(area)  (small coordinates only)
 *  APPROACH 2 · INCLUSION–EXCLUSION (best)               Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Add both areas and subtract the double-counted overlap. The overlap's sides are the intersections of
 *     the x-ranges and y-ranges, clamped at zero."
 *
 *  EDGE CASES   touching edges (overlap 0); one inside the other.
 * ============================================================================
 */

import java.util.*;

public class M02_RectangleArea {

    static int cells(int ax1, int ay1, int ax2, int ay2, int bx1, int by1, int bx2, int by2) {
        int c = 0;
        for (int x = -12; x < 12; x++) for (int y = -12; y < 12; y++) if ((ax1 <= x && x < ax2 && ay1 <= y && y < ay2) || (bx1 <= x && x < bx2 && by1 <= y && y < by2)) c++;
        return c;
    }

    static int computeArea(int ax1, int ay1, int ax2, int ay2, int bx1, int by1, int bx2, int by2) {
        int w = Math.max(0, Math.min(ax2, bx2) - Math.max(ax1, bx1)), h = Math.max(0, Math.min(ay2, by2) - Math.max(ay1, by1));
        return (ax2 - ax1) * (ay2 - ay1) + (bx2 - bx1) * (by2 - by1) - w * h;
    }

    public static void main(String[] args) {
        check("example 1", 45, computeArea(-3, 0, 3, 4, 0, -1, 9, 2));
        check("example 2", 16, computeArea(-2, -2, 2, 2, -2, -2, 2, 2));
        Random r = new Random(647);
        for (int t = 0; t < 500; t++) {
            int ax1 = r.nextInt(16) - 10, ay1 = r.nextInt(16) - 10, bx1 = r.nextInt(16) - 10, by1 = r.nextInt(16) - 10;
            int ax2 = ax1 + r.nextInt(6), ay2 = ay1 + r.nextInt(6), bx2 = bx1 + r.nextInt(6), by2 = by1 + r.nextInt(6);
            same("random", cells(ax1, ay1, ax2, ay2, bx1, by1, bx2, by2), computeArea(ax1, ay1, ax2, ay2, bx1, by1, bx2, by2));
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
