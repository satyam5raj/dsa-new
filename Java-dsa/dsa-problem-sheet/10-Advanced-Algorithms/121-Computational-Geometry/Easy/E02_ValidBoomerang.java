/*
 * ============================================================================
 *  EASY 02 : VALID BOOMERANG                                  LeetCode #1037
 *  https://leetcode.com/problems/valid-boomerang/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java E02_ValidBoomerang.java
 * ============================================================================
 *
 *  PROBLEM
 *    Three points form a boomerang if they are distinct and not collinear.
 *      [[1,1],[2,3],[3,2]] -> true        [[1,1],[2,2],[3,3]] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Twice the triangle's signed area = cross(p0, p1, p2). Non-zero area <=> distinct AND not collinear
 *    (duplicate points also give 0). One expression covers both conditions.
 *
 *  APPROACH 1 · CHECK DISTINCT, THEN COMPARE SLOPES      Time O(1) — division, special cases
 *  APPROACH 2 · CROSS PRODUCT != 0 (best)                Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Three points make a proper triangle exactly when its area isn't zero, and the cross product is twice
 *     that area — so one integer check handles both repeated points and collinearity."
 *
 *  EDGE CASES   two equal points; vertical alignment.
 * ============================================================================
 */

import java.util.*;

public class E02_ValidBoomerang {

    static boolean slopes(int[][] p) {
        for (int i = 0; i < 3; i++) for (int j = i + 1; j < 3; j++) if (p[i][0] == p[j][0] && p[i][1] == p[j][1]) return false;
        int dx1 = p[1][0] - p[0][0], dy1 = p[1][1] - p[0][1], dx2 = p[2][0] - p[0][0], dy2 = p[2][1] - p[0][1];
        if (dx1 == 0 && dx2 == 0) return false;
        if (dx1 == 0 || dx2 == 0) return true;
        return (double) dy1 / dx1 != (double) dy2 / dx2;
    }

    static boolean isBoomerang(int[][] p) { return (p[1][0] - p[0][0]) * (p[2][1] - p[0][1]) - (p[1][1] - p[0][1]) * (p[2][0] - p[0][0]) != 0; }

    public static void main(String[] args) {
        check("example 1", true, isBoomerang(new int[][]{{1, 1}, {2, 3}, {3, 2}}));
        check("example 2", false, isBoomerang(new int[][]{{1, 1}, {2, 2}, {3, 3}}));
        Random r = new Random(644);
        for (int t = 0; t < 500; t++) { int[][] p = new int[3][]; for (int i = 0; i < 3; i++) p[i] = new int[]{r.nextInt(5), r.nextInt(5)}; same("random", slopes(p), isBoomerang(p)); }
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
