/*
 * ============================================================================
 *  HARD 01 : MAX POINTS ON A LINE  (revisited with exact geometry)   LeetCode #149
 *  https://leetcode.com/problems/max-points-on-a-line/
 *  Stage 10 · Pattern 121 · Computational Geometry
 *  Run:  java H01_MaxPointsOnLine.java
 *  Full write-up (pair + check, slope hash map): 01-Foundations/04-Hash-Map-and-Hash-Set/Hard/H02_MaxPointsOnALine.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    The geometry detail is the KEY for "same line through an anchor": a reduced direction (dx/g, dy/g) with
 *    a normalised sign (dx > 0, or dx == 0 and dy > 0). Never a double slope — 1/3 vs 0.33333 and −0.0 bite.
 *    Brute force cross-checks every pair's line against all points with the cross product.
 *      [[1,1],[2,2],[3,3]] -> 3        [[1,1],[3,2],[5,3],[4,1],[2,3],[1,4]] -> 4
 *
 *  APPROACH 1 · EVERY PAIR, COUNT POINTS WITH cross == 0 Time O(n^3)
 *  APPROACH 2 · PER ANCHOR, MAP OF REDUCED DIRECTIONS    Time O(n^2 log V)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Fix an anchor; points on the same line through it share the same reduced direction vector. I count
 *     directions with a hash map using gcd-normalised integer keys."
 * ============================================================================
 */

import java.util.*;

public class H01_MaxPointsOnLine {

    static int brute(int[][] p) {
        int n = p.length; if (n <= 2) return n; int best = 2;
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) { int c = 0; for (int[] q : p) if ((long) (p[j][0] - p[i][0]) * (q[1] - p[i][1]) - (long) (p[j][1] - p[i][1]) * (q[0] - p[i][0]) == 0) c++; best = Math.max(best, c); }
        return best;
    }

    static int gcd(int a, int b) { return b == 0 ? Math.abs(a) : gcd(b, a % b); }

    static int maxPoints(int[][] points) {
        int n = points.length, best = Math.min(n, 1);
        for (int i = 0; i < n; i++) {
            Map<Long, Integer> dirs = new HashMap<>();
            for (int j = i + 1; j < n; j++) {
                int dx = points[j][0] - points[i][0], dy = points[j][1] - points[i][1], g = gcd(dx, dy);
                dx /= g; dy /= g;
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }
                best = Math.max(best, 1 + dirs.merge(((long) dx << 32) ^ (dy & 0xffffffffL), 1, Integer::sum));
            }
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 3, maxPoints(new int[][]{{1, 1}, {2, 2}, {3, 3}}));
        check("example 2", 4, maxPoints(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}));
        Random r = new Random(650);
        for (int t = 0; t < 300; t++) {
            Set<String> used = new HashSet<>(); List<int[]> l = new ArrayList<>();
            for (int k = 0; k < 1 + r.nextInt(10); k++) { int[] q = {r.nextInt(7) - 3, r.nextInt(7) - 3}; if (used.add(q[0] + "," + q[1])) l.add(q); }
            int[][] p = l.toArray(new int[0][]); same("random", brute(p), maxPoints(p));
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
