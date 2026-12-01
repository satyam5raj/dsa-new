/*
 * ============================================================================
 *  HARD 04 : LINE SEGMENT INTERSECTION                        CSES 2190
 *  https://cses.fi/problemset/task/2190
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java H04_SegmentIntersection.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Do segments p1p2 and p3p4 share at least one point (touching counts)? Coordinates up to 10^9.
 *    My worked examples against (1,1)-(5,3):
 *      (1,2)-(4,3) -> NO (parallel, above)    (1,1)-(4,3) -> YES (shared endpoint)    (2,3)-(4,1) -> YES (cross)
 *      (2,4)-(3,4) -> NO (above)              (3,2)-(7,4) -> YES (collinear overlap)
 *
 *  HOW TO THINK ABOUT IT
 *    General case: they cross iff p3, p4 are on opposite sides of line p1p2 AND p1, p2 on opposite sides of
 *    p3p4 (orientations differ). Special cases: an orientation is 0 (endpoint on the other line) -> check the
 *    point lies within the other segment's bounding box. Collinear segments: overlap iff some endpoint lies
 *    on the other segment.
 *
 *  APPROACH 1 · SOLVE THE 2x2 SYSTEM WITH EXACT FRACTIONS (+ collinear overlap by projection)   Time O(1)
 *  APPROACH 2 · ORIENTATION TESTS + ON-SEGMENT CHECKS (best)                                    Time O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Two segments intersect if each one straddles the line through the other. When an orientation is zero, a
 *     point is on the other line, and I just check it's within that segment's bounding box — that also covers
 *     collinear overlaps and shared endpoints."
 *
 *  EDGE CASES   shared endpoints; collinear disjoint vs overlapping; degenerate segments (a point).
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class H04_SegmentIntersection {

    static int sign(long v) { return Long.compare(v, 0); }
    static long cross(long[] o, long[] a, long[] b) { return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]); }
    static boolean onSeg(long[] a, long[] b, long[] q) { return Math.min(a[0], b[0]) <= q[0] && q[0] <= Math.max(a[0], b[0]) && Math.min(a[1], b[1]) <= q[1] && q[1] <= Math.max(a[1], b[1]); }

    static boolean intersect(long[] p1, long[] p2, long[] p3, long[] p4) {
        int d1 = sign(cross(p1, p2, p3)), d2 = sign(cross(p1, p2, p4)), d3 = sign(cross(p3, p4, p1)), d4 = sign(cross(p3, p4, p2));
        if (d1 * d2 < 0 && d3 * d4 < 0) return true;
        if (d1 == 0 && onSeg(p1, p2, p3)) return true;
        if (d2 == 0 && onSeg(p1, p2, p4)) return true;
        if (d3 == 0 && onSeg(p3, p4, p1)) return true;
        if (d4 == 0 && onSeg(p3, p4, p2)) return true;
        return false;
    }

    // Approach 1: p1 + t(p2−p1) = p3 + u(p4−p3) solved by Cramer's rule with exact BigInteger fractions.
    static boolean fractions(long[] p1, long[] p2, long[] p3, long[] p4) {
        long rx = p2[0] - p1[0], ry = p2[1] - p1[1], sx = p4[0] - p3[0], sy = p4[1] - p3[1], qx = p3[0] - p1[0], qy = p3[1] - p1[1];
        long den = rx * sy - ry * sx;
        if (den != 0) {
            BigInteger D = BigInteger.valueOf(den), T = BigInteger.valueOf(qx * sy - qy * sx), U = BigInteger.valueOf(qx * ry - qy * rx);
            if (D.signum() < 0) { D = D.negate(); T = T.negate(); U = U.negate(); }
            return T.signum() >= 0 && T.compareTo(D) <= 0 && U.signum() >= 0 && U.compareTo(D) <= 0;
        }
        if (qx * ry - qy * rx != 0) return false;                              // parallel, not collinear
        if (rx == 0 && ry == 0) { if (sx == 0 && sy == 0) return qx == 0 && qy == 0; return onLine(p3, p4, p1); }
        long rr = rx * rx + ry * ry, a = qx * rx + qy * ry, b = (p4[0] - p1[0]) * rx + (p4[1] - p1[1]) * ry;   // project onto r
        return Math.max(Math.min(a, b), 0) <= Math.min(Math.max(a, b), rr);
    }
    private static boolean onLine(long[] a, long[] b, long[] q) { return cross(a, b, q) == 0 && onSeg(a, b, q); }

    public static void main(String[] args) {
        long[] a = {1, 1}, b = {5, 3};
        check("parallel above", false, intersect(a, b, new long[]{1, 2}, new long[]{4, 3}));
        check("shared endpoint", true, intersect(a, b, new long[]{1, 1}, new long[]{4, 3}));
        check("proper crossing", true, intersect(a, b, new long[]{2, 3}, new long[]{4, 1}));
        check("disjoint above", false, intersect(a, b, new long[]{2, 4}, new long[]{3, 4}));
        check("collinear overlap", true, intersect(a, b, new long[]{3, 2}, new long[]{7, 4}));
        Random r = new Random(653);
        for (int t = 0; t < 2000; t++) { long[][] p = new long[4][]; for (int i = 0; i < 4; i++) p[i] = new long[]{r.nextInt(7), r.nextInt(7)}; same("random", fractions(p[0], p[1], p[2], p[3]), intersect(p[0], p[1], p[2], p[3])); }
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
