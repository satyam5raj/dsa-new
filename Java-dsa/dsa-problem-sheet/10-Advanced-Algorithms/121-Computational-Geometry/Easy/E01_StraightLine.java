/*
 * ============================================================================
 *  EASY 01 : CHECK IF IT IS A STRAIGHT LINE                   LeetCode #1232
 *  https://leetcode.com/problems/check-if-it-is-a-straight-line/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java E01_StraightLine.java
 * ============================================================================
 *
 *  PROBLEM
 *    Do all points (2 <= n <= 1000, coordinates in [−10^4, 10^4]) lie on one straight line?
 *      [[1,2],[2,3],[3,4],[4,5],[5,6],[6,7]] -> true        [[1,1],[2,2],[3,4],[4,5],[5,6],[7,7]] -> false
 *
 *  HOW TO THINK ABOUT IT
 *    Slope comparison with division breaks on vertical lines and rounds. Instead: P_i is on line P0P1 iff
 *    cross(P0, P1, P_i) == 0 — exact integer arithmetic.
 *
 *  APPROACH 1 · COMPARE SLOPES AS DOUBLES (vertical-line special case)   Time O(n) — fragile
 *  APPROACH 2 · CROSS PRODUCT WITH THE FIRST TWO POINTS (best)            Time O(n)  exact
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Three points are collinear exactly when the cross product of the two difference vectors is zero. That
 *     avoids dividing and handles vertical lines."
 *
 *  EDGE CASES   two points -> true; vertical lines.
 * ============================================================================
 */

import java.util.*;

public class E01_StraightLine {

    static boolean slopes(int[][] p) {
        int dx = p[1][0] - p[0][0], dy = p[1][1] - p[0][1];
        for (int i = 2; i < p.length; i++) {
            int ex = p[i][0] - p[0][0], ey = p[i][1] - p[0][1];
            if (dx == 0 || ex == 0) { if (dx != 0 || ex != 0) { if (!(ex == 0 && ey == 0)) return false; } continue; }
            if (Math.abs((double) dy / dx - (double) ey / ex) > 1e-12) return false;
        }
        return true;
    }

    static boolean checkStraightLine(int[][] c) {
        long dx = c[1][0] - c[0][0], dy = c[1][1] - c[0][1];
        for (int i = 2; i < c.length; i++) if (dx * (c[i][1] - c[0][1]) - dy * (c[i][0] - c[0][0]) != 0) return false;
        return true;
    }

    public static void main(String[] args) {
        check("example 1", true, checkStraightLine(new int[][]{{1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {6, 7}}));
        check("example 2", false, checkStraightLine(new int[][]{{1, 1}, {2, 2}, {3, 4}, {4, 5}, {5, 6}, {7, 7}}));
        check("vertical", true, checkStraightLine(new int[][]{{0, 0}, {0, 1}, {0, -1}}));
        Random r = new Random(643);
        for (int t = 0; t < 400; t++) {
            int n = 2 + r.nextInt(5), dx = r.nextInt(5) - 2, dy = r.nextInt(5) - 2; if (dx == 0 && dy == 0) dx = 1;
            int[][] p = new int[n][]; Set<String> used = new HashSet<>(); int k = 0;
            while (k < n) { int s = r.nextInt(11) - 5; int[] q = r.nextInt(4) == 0 ? new int[]{r.nextInt(11) - 5, r.nextInt(11) - 5} : new int[]{s * dx, s * dy}; if (used.add(q[0] + "," + q[1])) p[k++] = q; }
            same("random", slopes(p), checkStraightLine(p));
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
