/*
 * ============================================================================
 *  MEDIUM 01 : VALID SQUARE                                   LeetCode #593
 *  https://leetcode.com/problems/valid-square/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java M01_ValidSquare.java
 * ============================================================================
 *
 *  PROBLEM
 *    Four points in any order: do they form a square (positive area, any orientation)?
 *      [0,0],[1,1],[1,0],[0,1] -> true      [0,0],[1,1],[1,0],[0,12] -> false      [1,0],[-1,0],[0,1],[0,-1] -> true
 *
 *  HOW TO THINK ABOUT IT
 *    Compute the 6 pairwise SQUARED distances and sort them: a square has 4 equal sides s > 0 and 2 equal
 *    diagonals d with d == 2s. (A rhombus fails d == 2s; a rectangle fails 4 equal sides.)
 *
 *  APPROACH 1 · TRY ALL 3 CYCLIC ORDERINGS, CHECK SIDES + RIGHT ANGLES (dot products)   Time O(1)
 *  APPROACH 2 · SORTED SQUARED DISTANCES (best)                                          Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Among the six distances, a square has four equal sides and two equal diagonals, with diagonal² equal
 *     to twice side² — order-independent and integer-only."
 *
 *  EDGE CASES   duplicate points (side 0) -> false.
 * ============================================================================
 */

import java.util.*;

public class M01_ValidSquare {

    static long d2(int[] a, int[] b) { long dx = a[0] - b[0], dy = a[1] - b[1]; return dx * dx + dy * dy; }

    static boolean orderings(int[] p1, int[] p2, int[] p3, int[] p4) {
        int[][][] cycles = {{p1, p2, p3, p4}, {p1, p2, p4, p3}, {p1, p3, p2, p4}};
        for (int[][] c : cycles) {
            boolean ok = d2(c[0], c[1]) > 0;
            for (int i = 0; i < 4 && ok; i++) {
                int[] a = c[i], b = c[(i + 1) % 4], d = c[(i + 2) % 4];
                if (d2(a, b) != d2(c[0], c[1])) ok = false;
                long dot = (long) (b[0] - a[0]) * (d[0] - b[0]) + (long) (b[1] - a[1]) * (d[1] - b[1]);
                if (dot != 0) ok = false;
            }
            if (ok) return true;
        }
        return false;
    }

    static boolean validSquare(int[] p1, int[] p2, int[] p3, int[] p4) {
        int[][] p = {p1, p2, p3, p4}; long[] d = new long[6]; int k = 0;
        for (int i = 0; i < 4; i++) for (int j = i + 1; j < 4; j++) d[k++] = d2(p[i], p[j]);
        Arrays.sort(d);
        return d[0] > 0 && d[0] == d[1] && d[1] == d[2] && d[2] == d[3] && d[4] == d[5] && d[4] == 2 * d[0];
    }

    public static void main(String[] args) {
        check("example 1", true, validSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 1}));
        check("example 2", false, validSquare(new int[]{0, 0}, new int[]{1, 1}, new int[]{1, 0}, new int[]{0, 12}));
        check("example 3", true, validSquare(new int[]{1, 0}, new int[]{-1, 0}, new int[]{0, 1}, new int[]{0, -1}));
        Random r = new Random(646);
        for (int t = 0; t < 500; t++) {
            int[][] p = new int[4][];
            if (r.nextBoolean()) { int x = r.nextInt(5), y = r.nextInt(5), a = r.nextInt(4), b = r.nextInt(4); p[0] = new int[]{x, y}; p[1] = new int[]{x + a, y + b}; p[2] = new int[]{x + a - b, y + b + a}; p[3] = new int[]{x - b, y + a}; if (r.nextInt(3) == 0) p[3][0]++; List<int[]> l = new ArrayList<>(Arrays.asList(p)); Collections.shuffle(l, r); p = l.toArray(new int[0][]); }
            else for (int i = 0; i < 4; i++) p[i] = new int[]{r.nextInt(4), r.nextInt(4)};
            same("random", orderings(p[0], p[1], p[2], p[3]), validSquare(p[0], p[1], p[2], p[3]));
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
