/*
 * ============================================================================
 *  EASY 02 : POINTS THAT INTERSECT WITH CARS  (revisited as a sweep)   LeetCode #2848
 *  https://leetcode.com/problems/points-that-intersect-with-cars/
 *  Stage 10 · Pattern 120 · Line Sweep
 *  Run:  java E02_PointsWithCars.java
 *  Full write-up (mark points, difference array): 01-Foundations/08-Difference-Array/Easy/E01_PointsIntersectWithCars.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Count integer points covered by at least one inclusive interval [start, end]. Sort by start and sweep,
 *    merging overlaps: each new interval adds only the part beyond the current covered end. No bound on the
 *    coordinates needed (unlike the difference array).
 *      [[3,6],[1,5],[4,7]] -> 7      [[1,3],[5,8]] -> 7
 *
 *  APPROACH 1 · MARK EVERY POINT                         Time O(range · n)
 *  APPROACH 2 · SORT + SWEEP WITH A COVERED-UNTIL POINTER   Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "After sorting by start, I keep the rightmost covered point; each interval contributes only the points
 *     to the right of it."
 * ============================================================================
 */

import java.util.*;

public class E02_PointsWithCars {

    static int brute(int[][] cars) { Set<Integer> s = new HashSet<>(); for (int[] c : cars) for (int x = c[0]; x <= c[1]; x++) s.add(x); return s.size(); }

    static int numberOfPoints(int[][] nums) {
        int[][] a = nums.clone(); Arrays.sort(a, (x, y) -> x[0] - y[0]);
        int count = 0, coveredTo = Integer.MIN_VALUE;
        for (int[] c : a) {
            int from = Math.max(c[0], coveredTo + 1);
            if (c[1] >= from) count += c[1] - from + 1;
            coveredTo = Math.max(coveredTo, c[1]);
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 7, numberOfPoints(new int[][]{{3, 6}, {1, 5}, {4, 7}}));
        check("example 2", 7, numberOfPoints(new int[][]{{1, 3}, {5, 8}}));
        Random r = new Random(635);
        for (int t = 0; t < 400; t++) { int n = 1 + r.nextInt(8); int[][] c = new int[n][]; for (int i = 0; i < n; i++) { int s = 1 + r.nextInt(30); c[i] = new int[]{s, s + r.nextInt(10)}; } same("random", brute(c), numberOfPoints(c)); }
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
