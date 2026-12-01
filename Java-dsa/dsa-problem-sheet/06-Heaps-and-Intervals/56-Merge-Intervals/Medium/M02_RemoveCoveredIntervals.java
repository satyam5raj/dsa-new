/*
 * ============================================================================
 *  MEDIUM 02 : REMOVE COVERED INTERVALS                       LeetCode #1288
 *  https://leetcode.com/problems/remove-covered-intervals/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java M02_RemoveCoveredIntervals.java
 * ============================================================================
 *
 *  PROBLEM
 *    [a,b) is covered by [c,d) if c <= a and b <= d. Remove covered intervals; return how
 *    many remain. Intervals are distinct.
 *      [[1,4],[3,6],[2,8]] -> 2   ([3,6] is covered by [2,8])
 *
 *  HOW TO THINK ABOUT IT
 *    Sort by start ASC and, for equal starts, end DESC (so the longer one comes first and
 *    covers the shorter). Sweeping, every earlier interval has start <= current start, so
 *    the current one is covered iff its end <= the max end seen so far.
 *        sorted [1,4] [2,8] [3,6]: maxEnd 4 -> 8 -> 6 <= 8 covered -> remaining 2
 *
 *  APPROACH 1 · CHECK EVERY PAIR                         Time O(n^2)
 *  APPROACH 2 · SORT (start asc, end desc) + MAX END     Time O(n log n)  (best)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "An interval survives if no other interval covers it."
 *    Sweep: "After sorting by start with ties by longer end first, a later interval is covered
 *            exactly when its end does not exceed the largest end seen so far."
 *
 *  EDGE CASES   equal starts (the tie rule matters); a single interval.
 * ============================================================================
 */

import java.util.*;

public class M02_RemoveCoveredIntervals {

    static int brute(int[][] iv) {
        int keep = 0;
        for (int i = 0; i < iv.length; i++) {
            boolean covered = false;
            for (int j = 0; j < iv.length && !covered; j++) if (i != j && iv[j][0] <= iv[i][0] && iv[i][1] <= iv[j][1]) covered = true;
            if (!covered) keep++;
        }
        return keep;
    }

    static int removeCoveredIntervals(int[][] intervals) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(b[1], a[1]));
        int keep = 0, maxEnd = Integer.MIN_VALUE;
        for (int[] x : iv) if (x[1] > maxEnd) { keep++; maxEnd = x[1]; }
        return keep;
    }

    public static void main(String[] args) {
        check("example 1", 2, removeCoveredIntervals(new int[][]{{1, 4}, {3, 6}, {2, 8}}));
        check("example 2", 1, removeCoveredIntervals(new int[][]{{1, 4}, {2, 3}}));
        check("equal starts", 1, removeCoveredIntervals(new int[][]{{1, 2}, {1, 4}, {3, 4}}));
        Random r = new Random(173);
        for (int t = 0; t < 300; t++) {
            Set<List<Integer>> s = new HashSet<>();
            int n = 1 + r.nextInt(10);
            while (s.size() < n) { int a = r.nextInt(15); s.add(List.of(a, a + 1 + r.nextInt(6))); }
            int[][] iv = new int[n][]; int i = 0; for (List<Integer> x : s) iv[i++] = new int[]{x.get(0), x.get(1)};
            same("random", brute(iv), removeCoveredIntervals(iv));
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
