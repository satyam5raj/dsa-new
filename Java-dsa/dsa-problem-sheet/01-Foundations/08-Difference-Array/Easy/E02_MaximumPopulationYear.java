/*
 * ============================================================================
 *  EASY 02 : MAXIMUM POPULATION YEAR                          LeetCode #1854
 *  https://leetcode.com/problems/maximum-population-year/
 *  Stage 1 · Pattern 08 · Difference Array
 *  Run:  java E02_MaximumPopulationYear.java
 * ============================================================================
 *
 *  PROBLEM
 *    logs[i] = [birth, death], 1950 <= birth < death <= 2050. A person is alive
 *    in years birth..death-1 (NOT in the death year). Return the EARLIEST year
 *    with the maximum population.
 *      [[1993,1999],[2000,2010]] -> 1993      [[1950,1961],[1960,1971],[1970,1981]] -> 1960
 *
 *  HOW TO THINK ABOUT IT
 *    Each person: +1 at birth, -1 at death (death is already "end + 1" because
 *    the death year is excluded).
 *
 *      year    1950  1960  1961  1970  1971  1981
 *      diff     +1    +1    -1    +1    -1    -1
 *      alive     1     2     1     2     1     0     -> max 2, first at 1960
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Clarify the half-open interval [birth, death).
 *    2. Brute: for each of the 101 years count people alive -> O(101 · n).
 *    3. Difference array over years, prefix-sum, first max (use strict >).
 *
 *  APPROACH 1 · BRUTE FORCE — count per year              Time O(Y · n)  Space O(1)
 *  APPROACH 2 · DIFFERENCE ARRAY OVER YEARS (best)        Time O(Y + n)  Space O(Y)
 *       (Y = 101 years)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Each person becomes two events instead of being checked against every year.
 *    The same idea handles 10^5 people and 10^9 years with sorted events.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each year count people with birth <= year < death: O(years·n)."
 *    Diff:  "Each person adds +1 at birth and −1 at death. A running sum over years
 *            gives the population; I keep the first year with a strictly larger
 *            value. O(n + years)."
 *
 *  EDGE CASES   death year excluded; ties -> earliest year; one person.
 * ============================================================================
 */

import java.util.*;

public class E02_MaximumPopulationYear {

    static int maximumPopulationBrute(int[][] logs) {
        int bestYear = 1950, best = -1;
        for (int y = 1950; y <= 2050; y++) {
            int alive = 0;
            for (int[] p : logs) if (p[0] <= y && y < p[1]) alive++;
            if (alive > best) { best = alive; bestYear = y; }
        }
        return bestYear;
    }

    static int maximumPopulation(int[][] logs) {
        int[] diff = new int[2051 - 1950 + 1];
        for (int[] p : logs) { diff[p[0] - 1950]++; diff[p[1] - 1950]--; }
        int run = 0, best = -1, bestYear = 1950;
        for (int i = 0; i <= 100; i++) {
            run += diff[i];
            if (run > best) { best = run; bestYear = 1950 + i; }   // strict: keeps the earliest
        }
        return bestYear;
    }

    public static void main(String[] args) {
        check("[[1993,1999],[2000,2010]]", 1993, maximumPopulation(new int[][]{{1993, 1999}, {2000, 2010}}));
        check("[[1950,1961],[1960,1971],[1970,1981]]", 1960, maximumPopulation(new int[][]{{1950, 1961}, {1960, 1971}, {1970, 1981}}));
        check("death year excluded", 1950, maximumPopulation(new int[][]{{1950, 1951}, {1951, 1952}}));
        Random r = new Random(2);
        for (int t = 0; t < 400; t++) {
            int[][] logs = new int[1 + r.nextInt(8)][];
            for (int i = 0; i < logs.length; i++) { int b = 1950 + r.nextInt(100); logs[i] = new int[]{b, b + 1 + r.nextInt(2050 - b)}; }
            same("random #" + t, maximumPopulationBrute(logs), maximumPopulation(logs));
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
