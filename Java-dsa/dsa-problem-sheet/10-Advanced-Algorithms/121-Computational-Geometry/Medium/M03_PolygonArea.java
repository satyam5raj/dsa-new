/*
 * ============================================================================
 *  MEDIUM 03 : POLYGON AREA                                   CSES 2191
 *  https://cses.fi/problemset/task/2191
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java M03_PolygonArea.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Simple polygon with n <= 1000 vertices in order (coordinates up to 10^9). Print 2 × area (an integer).
 *      (1,1),(4,2),(3,5),(1,4) -> 16
 *
 *  HOW TO THINK ABOUT IT
 *    Shoelace: 2·area = |Σ (x_i · y_{i+1} − x_{i+1} · y_i)| with indices mod n. It's the sum of signed
 *    cross products of a triangle fan from the origin; signs make the outside parts cancel, so it works for
 *    any simple polygon (convex or not). Use long (products up to 10^18).
 *
 *  APPROACH 1 · TRIANGLE FAN FROM VERTEX 0 (signed cross products)   Time O(n)   — same math, different anchor
 *  APPROACH 2 · SHOELACE FORMULA (best)                              Time O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Sum the cross products of consecutive vertices; each term is a signed triangle with the origin, and
 *     the signs cancel everything outside the polygon. Take the absolute value — that's twice the area."
 *
 *  EDGE CASES   clockwise vs counter-clockwise (absolute value); collinear vertices.
 * ============================================================================
 */

import java.util.*;

public class M03_PolygonArea {

    static long fan(long[][] p) { long s = 0; for (int i = 1; i + 1 < p.length; i++) s += (p[i][0] - p[0][0]) * (p[i + 1][1] - p[0][1]) - (p[i][1] - p[0][1]) * (p[i + 1][0] - p[0][0]); return Math.abs(s); }

    static long twiceArea(long[][] p) {
        long s = 0; int n = p.length;
        for (int i = 0; i < n; i++) { long[] a = p[i], b = p[(i + 1) % n]; s += a[0] * b[1] - b[0] * a[1]; }
        return Math.abs(s);
    }

    public static void main(String[] args) {
        check("CSES sample", 16L, twiceArea(new long[][]{{1, 1}, {4, 2}, {3, 5}, {1, 4}}));
        Random r = new Random(648);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(8); double[] ang = new double[n]; for (int i = 0; i < n; i++) ang[i] = r.nextDouble() * 2 * Math.PI; Arrays.sort(ang);   // star-shaped polygon around (0,0)
            long[][] p = new long[n][]; for (int i = 0; i < n; i++) { double rad = 5 + r.nextInt(50); p[i] = new long[]{Math.round(rad * Math.cos(ang[i])), Math.round(rad * Math.sin(ang[i]))}; }
            same("random", fan(p), twiceArea(p));
        }
        check("10^9 square", 2_000_000_000_000_000_000L, twiceArea(new long[][]{{0, 0}, {1_000_000_000, 0}, {1_000_000_000, 1_000_000_000}, {0, 1_000_000_000}}));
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
