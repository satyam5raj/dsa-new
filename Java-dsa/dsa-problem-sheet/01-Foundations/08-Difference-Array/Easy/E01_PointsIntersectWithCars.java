/*
 * ============================================================================
 *  EASY 01 : POINTS THAT INTERSECT WITH CARS                  LeetCode #2848
 *  https://leetcode.com/problems/points-that-intersect-with-cars/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java E01_PointsIntersectWithCars.java
 * ============================================================================
 *
 *  PROBLEM
 *    Each car covers the integer points [start, end] (1 <= start <= end <= 100).
 *    Count integer points covered by at least one car.
 *      [[3,6],[1,5],[4,7]] -> 7   (points 1..7)
 *
 *  HOW TO THINK ABOUT IT
 *    Each car is a range update "+1 on [start, end]". After all updates, count
 *    positions with a positive value.
 *
 *      diff  (+1 at start, -1 at end+1)
 *      point   1  2  3  4  5  6  7  8
 *      diff   +1     +1 +1    -1 -1 -1  ... (accumulated)
 *      cover   1  1  2  3  3  2  1  0     -> 7 points > 0
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: add every point of every car to a set; answer = set size.
 *       O(total length of all cars).
 *    2. Difference array: O(1) per car + one pass over 1..100.
 *    3. Alternative: sort intervals and merge (pattern 56): O(k log k), good when
 *       coordinates are huge.
 *
 *  APPROACH 1 · BRUTE FORCE — set of covered points       Time O(k · L)       Space O(L)
 *  APPROACH 2 · DIFFERENCE ARRAY (best here)              Time O(k + MAX)     Space O(MAX)
 *  APPROACH 3 · SORT + MERGE INTERVALS                    Time O(k log k)     Space O(1) extra
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    A car of length L costs L insertions in the brute force but 2 writes in the
 *    difference array.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Put every covered point into a set and return its size."
 *    Diff:  "Each car is +1 at start and −1 after end. One prefix pass gives the cover
 *            count per point; I count the positive ones. O(k + 100)."
 *    Merge: "If coordinates were large, I'd sort by start, merge overlaps and add up
 *            the merged lengths."
 *
 *  EDGE CASES   single-point car [5,5]; nested cars; touching cars [1,2],[3,4].
 * ============================================================================
 */

import java.util.*;

public class E01_PointsIntersectWithCars {

    static int numberOfPointsBrute(int[][] cars) {
        Set<Integer> covered = new HashSet<>();
        for (int[] c : cars) for (int p = c[0]; p <= c[1]; p++) covered.add(p);
        return covered.size();
    }

    static int numberOfPoints(int[][] cars) {
        int[] diff = new int[102];
        for (int[] c : cars) { diff[c[0]]++; diff[c[1] + 1]--; }
        int run = 0, count = 0;
        for (int p = 1; p <= 100; p++) if ((run += diff[p]) > 0) count++;
        return count;
    }

    static int numberOfPointsMerge(int[][] cars) {
        int[][] a = cars.clone();
        Arrays.sort(a, Comparator.comparingInt(x -> x[0]));
        int count = 0, curS = a[0][0], curE = a[0][1];
        for (int i = 1; i < a.length; i++) {
            if (a[i][0] <= curE) curE = Math.max(curE, a[i][1]);   // overlaps: extend
            else { count += curE - curS + 1; curS = a[i][0]; curE = a[i][1]; }
        }
        return count + curE - curS + 1;
    }

    public static void main(String[] args) {
        check("[[3,6],[1,5],[4,7]]", 7, numberOfPoints(new int[][]{{3, 6}, {1, 5}, {4, 7}}));
        check("[[1,3],[5,8]]", 7, numberOfPoints(new int[][]{{1, 3}, {5, 8}}));
        check("single point", 1, numberOfPoints(new int[][]{{5, 5}}));
        Random r = new Random(1);
        for (int t = 0; t < 400; t++) {
            int[][] cars = new int[1 + r.nextInt(6)][];
            for (int i = 0; i < cars.length; i++) { int s = 1 + r.nextInt(100); cars[i] = new int[]{s, s + r.nextInt(101 - s)}; }
            int want = numberOfPointsBrute(cars);
            same("diff #" + t, want, numberOfPoints(cars));
            same("merge #" + t, want, numberOfPointsMerge(cars));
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
