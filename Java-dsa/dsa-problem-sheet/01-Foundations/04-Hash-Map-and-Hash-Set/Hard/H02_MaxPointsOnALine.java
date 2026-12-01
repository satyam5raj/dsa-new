/*
 * ============================================================================
 *  HARD 02 : MAX POINTS ON A LINE                             LeetCode #149
 *  https://leetcode.com/problems/max-points-on-a-line/
 *  Stage 1 · Pattern 04 · Hash Map and Hash Set
 *  Run:  java H02_MaxPointsOnALine.java
 * ============================================================================
 *
 *  PROBLEM
 *    Given distinct points, return the maximum number that lie on one straight line.
 *      [[1,1],[2,2],[3,3]] -> 3
 *
 *  HOW TO THINK ABOUT IT
 *    Fix an anchor point A. Every other point P lies on the line through A with
 *    slope dy/dx. Points with the SAME slope from A are on the same line.
 *    Count slopes in a HashMap; best for A = 1 + max count.
 *
 *         y
 *         │      • C        from A: B has slope 1/1, C has slope 2/2 = 1/1
 *         │   • B                   -> same key (1,1) -> A, B, C collinear
 *         │• A
 *         └──────────── x
 *
 *    Key choice matters! Doubles lose precision (and -0.0 vs 0.0). Use the
 *    REDUCED FRACTION (dy/g, dx/g) with g = gcd, normalised so dx > 0
 *    (or dx == 0 and dy == 1 for vertical lines).
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every pair defines a line; count points on it with a cross-product
 *       test -> O(n^3).
 *    2. Anchor + slope map -> O(n^2). Explain the slope key normalisation.
 *    3. Small win: only pairs with j > i are needed, and you can stop when the
 *       remaining points can't beat the best.
 *
 *  APPROACH 1 · BRUTE FORCE — every pair, count collinear   Time O(n^3)  Space O(1)
 *  APPROACH 2 · ANCHOR + REDUCED-SLOPE HASHMAP (best)       Time O(n^2 log C)  Space O(n)
 *       (log C for gcd on coordinates of size C)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The brute re-tests each line against every point. With a fixed anchor,
 *    all points on one line share a key, so one map pass groups them: n^3 -> n^2.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Any two points define a line; for each pair I count points with zero
 *            cross product: (x2−x1)(y−y1) == (y2−y1)(x−x1). O(n^3)."
 *    Map:   "For each anchor I bucket the other points by slope. To avoid floating
 *            point errors, the slope is a reduced fraction dy/g, dx/g with a fixed
 *            sign convention. The biggest bucket + 1 is the best line through that
 *            anchor. O(n^2) overall."
 *
 *  EDGE CASES   1 or 2 points; vertical lines; horizontal lines; negative slopes.
 * ============================================================================
 */

import java.util.*;

public class H02_MaxPointsOnALine {

    // APPROACH 1: every pair, count collinear points with a cross product
    static int maxPointsBrute(int[][] p) {
        int n = p.length;
        if (n <= 2) return n;
        int best = 2;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int cnt = 0;
                for (int[] q : p)
                    if ((long) (p[j][0] - p[i][0]) * (q[1] - p[i][1]) == (long) (p[j][1] - p[i][1]) * (q[0] - p[i][0])) cnt++;
                best = Math.max(best, cnt);
            }
        return best;
    }

    // APPROACH 2: anchor + reduced slope key
    static int maxPoints(int[][] p) {
        int n = p.length;
        if (n <= 2) return n;
        int best = 2;
        for (int i = 0; i < n; i++) {
            Map<String, Integer> slopes = new HashMap<>();
            for (int j = i + 1; j < n; j++) {
                int dx = p[j][0] - p[i][0], dy = p[j][1] - p[i][1];
                int g = gcd(Math.abs(dx), Math.abs(dy));
                dx /= g; dy /= g;
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }   // one sign convention
                int c = slopes.merge(dy + "/" + dx, 1, Integer::sum);
                best = Math.max(best, c + 1);                                 // +1 for the anchor
            }
        }
        return best;
    }
    private static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    public static void main(String[] args) {
        check("[[1,1],[2,2],[3,3]]", 3, maxPoints(new int[][]{{1, 1}, {2, 2}, {3, 3}}));
        check("LeetCode example 2", 4, maxPoints(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}));
        check("vertical line", 3, maxPoints(new int[][]{{0, 0}, {0, 5}, {0, -2}, {1, 1}}));
        check("single point", 1, maxPoints(new int[][]{{4, 4}}));
        Random r = new Random(8);
        for (int t = 0; t < 400; t++) {
            Set<String> used = new HashSet<>();
            List<int[]> pts = new ArrayList<>();
            int n = 1 + r.nextInt(9);
            while (pts.size() < n) {
                int x = r.nextInt(7) - 3, y = r.nextInt(7) - 3;
                if (used.add(x + "," + y)) pts.add(new int[]{x, y});
            }
            int[][] a = pts.toArray(new int[0][]);
            same("random #" + t, maxPointsBrute(a), maxPoints(a));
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
