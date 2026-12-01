/*
 * ============================================================================
 *  MEDIUM 04 : POINT LOCATION TEST                            CSES 2189
 *  https://cses.fi/problemset/task/2189
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java M04_PointLocation.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    The line goes through p1 → p2 (directed). Is p3 to the LEFT, to the RIGHT, or on the line (TOUCH)?
 *    Coordinates up to 10^9.
 *      p1 (1,1), p2 (5,3): p3 (2,3) -> LEFT;  (4,1) -> RIGHT;  (3,2) -> TOUCH
 *
 *  HOW TO THINK ABOUT IT
 *    Sign of cross(p1, p2, p3): positive = counter-clockwise turn = LEFT, negative = RIGHT, zero = TOUCH.
 *    Products up to (2·10^9)^2 = 4·10^18 < 9.2·10^18 -> long is just enough.
 *
 *  APPROACH 1 · COMPARE p3.y WITH THE LINE'S y AT p3.x (division, vertical special case)   Time O(1)
 *  APPROACH 2 · SIGN OF THE CROSS PRODUCT (best)                                          Time O(1) exact
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The cross product of p1→p2 and p1→p3 is positive for a left turn, negative for a right turn and zero
 *     when collinear — exact in 64-bit integers."
 *
 *  EDGE CASES   vertical or horizontal lines; p3 equal to p1.
 * ============================================================================
 */

import java.util.*;

public class M04_PointLocation {

    static String viaY(long x1, long y1, long x2, long y2, long x3, long y3) {
        if (x1 == x2) { if (x3 == x1) return "TOUCH"; boolean up = y2 > y1; return (x3 < x1) == up ? "LEFT" : "RIGHT"; }
        double yLine = y1 + (double) (y2 - y1) * (x3 - x1) / (x2 - x1);
        if (Math.abs(y3 - yLine) < 1e-9) return "TOUCH";
        boolean above = y3 > yLine, rightward = x2 > x1;
        return above == rightward ? "LEFT" : "RIGHT";
    }

    static String locate(long x1, long y1, long x2, long y2, long x3, long y3) {
        long c = (x2 - x1) * (y3 - y1) - (y2 - y1) * (x3 - x1);
        return c > 0 ? "LEFT" : c < 0 ? "RIGHT" : "TOUCH";
    }

    public static void main(String[] args) {
        check("CSES sample 1", "LEFT", locate(1, 1, 5, 3, 2, 3));
        check("CSES sample 2", "RIGHT", locate(1, 1, 5, 3, 4, 1));
        check("CSES sample 3", "TOUCH", locate(1, 1, 5, 3, 3, 2));
        Random r = new Random(649);
        for (int t = 0; t < 500; t++) { long[] v = new long[6]; for (int i = 0; i < 6; i++) v[i] = r.nextInt(9) - 4; if (v[0] == v[2] && v[1] == v[3]) v[2]++; same("random", viaY(v[0], v[1], v[2], v[3], v[4], v[5]), locate(v[0], v[1], v[2], v[3], v[4], v[5])); }
        check("10^9 coordinates", "LEFT", locate(-1_000_000_000, -1_000_000_000, 1_000_000_000, 1_000_000_000, -1_000_000_000, 1_000_000_000));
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
