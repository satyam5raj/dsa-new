/*
 * ============================================================================
 *  EASY 02 : MAXIMUM POPULATION YEAR  (revisited as a sweep line)   LeetCode #1854
 *  https://leetcode.com/problems/maximum-population-year/
 *  Stage 6 · Pattern 58 · Overlapping Intervals
 *  Run:  java E02_MaximumPopulationYear.java
 *  Full write-up (difference array): 01-Foundations/08-Difference-Array/Easy/E02_MaximumPopulationYear.java
 * ============================================================================
 *
 *  WHY IT'S AN OVERLAP-DEPTH PROBLEM
 *    Each person is the half-open interval [birth, death). The population in a year is the
 *    number of intervals covering it -> "maximum overlap depth", earliest year on ties.
 *    Sweep line: events (birth, +1) and (death, -1) in time order; at equal times process -1
 *    before +1 (death year doesn't count). Works for any coordinate range, unlike a fixed
 *    1950..2050 array.
 *      [[1993,1999],[2000,2010]] -> 1993
 *
 *  APPROACH 1 · COUNT PEOPLE ALIVE IN EACH YEAR          Time O(years · n)
 *  APPROACH 2 · SWEEP LINE OVER SORTED EVENTS            Time O(n log n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Turn people into +1 at birth and −1 at death, sort the events (deaths first on ties because
 *     the interval is half-open), run a prefix count and remember the first time it peaks."
 * ============================================================================
 */

import java.util.*;

public class E02_MaximumPopulationYear {

    static int brute(int[][] logs) {
        int best = 0, year = 0;
        for (int y = 1950; y <= 2050; y++) {
            int c = 0; for (int[] l : logs) if (l[0] <= y && y < l[1]) c++;
            if (c > best) { best = c; year = y; }
        }
        return year;
    }

    static int maximumPopulation(int[][] logs) {
        List<int[]> ev = new ArrayList<>();
        for (int[] l : logs) { ev.add(new int[]{l[0], 1}); ev.add(new int[]{l[1], -1}); }
        ev.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);   // -1 before +1 at the same year
        int cur = 0, best = 0, year = 0;
        for (int[] e : ev) {
            cur += e[1];
            if (cur > best) { best = cur; year = e[0]; }
        }
        return year;
    }

    public static void main(String[] args) {
        check("example 1", 1993, maximumPopulation(new int[][]{{1993, 1999}, {2000, 2010}}));
        check("example 2", 1960, maximumPopulation(new int[][]{{1950, 1961}, {1960, 1971}, {1970, 1981}}));
        Random r = new Random(184);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[][] logs = new int[n][];
            for (int i = 0; i < n; i++) { int b = 1950 + r.nextInt(99); logs[i] = new int[]{b, b + 1 + r.nextInt(2050 - b)}; }
            same("random", brute(logs), maximumPopulation(logs));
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
