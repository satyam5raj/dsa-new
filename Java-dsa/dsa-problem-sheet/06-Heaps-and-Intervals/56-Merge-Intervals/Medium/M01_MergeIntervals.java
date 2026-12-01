/*
 * ============================================================================
 *  MEDIUM 01 : MERGE INTERVALS                                LeetCode #56
 *  https://leetcode.com/problems/merge-intervals/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java M01_MergeIntervals.java
 * ============================================================================
 *
 *  PROBLEM
 *    Merge all overlapping intervals (touching ones like [1,4],[4,5] DO overlap).
 *      [[1,3],[2,6],[8,10],[15,18]] -> [[1,6],[8,10],[15,18]]
 *
 *  HOW TO THINK ABOUT IT
 *    Sort by start. Then an interval either overlaps the LAST merged one (start <= last end
 *    -> extend end = max) or starts a new one. Nothing earlier can overlap it, because the
 *    merged blocks before the last one end before the last one starts.
 *
 *        [1,3] [2,6] -> 2 <= 3 -> [1,6];  [8,10]: 8 > 6 -> new;  [15,18]: new
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: repeatedly find any overlapping pair and merge it until none remain -> O(n^3)
 *       worst (or a graph of overlaps + connected components, O(n^2)).
 *    2. Sort + sweep -> O(n log n).
 *
 *  APPROACH 1 · REPEATED PAIRWISE MERGING                Time O(n^3) worst
 *  APPROACH 2 · SORT BY START + SWEEP (best)             Time O(n log n)  Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Sorting places every interval right after the block it could join, so one comparison
 *    per interval suffices.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Keep merging any two overlapping intervals until a full pass finds no overlap."
 *    Sweep: "Sort by start; compare each interval with the last merged one: overlap → extend its
 *            end with max (the new one may be nested), else append."
 *
 *  EDGE CASES   nested intervals ([1,10],[2,3]); touching endpoints; single interval.
 * ============================================================================
 */

import java.util.*;

public class M01_MergeIntervals {

    static List<List<Integer>> brute(int[][] in) {
        List<int[]> l = new ArrayList<>(); for (int[] x : in) l.add(x.clone());
        boolean changed = true;
        while (changed) {
            changed = false;
            outer:
            for (int i = 0; i < l.size(); i++)
                for (int j = i + 1; j < l.size(); j++) {
                    int[] a = l.get(i), b = l.get(j);
                    if (a[0] <= b[1] && b[0] <= a[1]) { a[0] = Math.min(a[0], b[0]); a[1] = Math.max(a[1], b[1]); l.remove(j); changed = true; break outer; }
                }
        }
        return canon(l.toArray(new int[0][]));
    }

    static int[][] merge(int[][] intervals) {
        int[][] iv = intervals.clone();
        Arrays.sort(iv, (a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> out = new ArrayList<>();
        for (int[] cur : iv) {
            if (out.isEmpty() || out.get(out.size() - 1)[1] < cur[0]) out.add(cur.clone());
            else out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], cur[1]);
        }
        return out.toArray(new int[0][]);
    }

    static List<List<Integer>> canon(int[][] iv) { List<List<Integer>> l = new ArrayList<>(); for (int[] x : iv) l.add(List.of(x[0], x[1])); l.sort(Comparator.comparing((List<Integer> a) -> a.get(0))); return l; }

    public static void main(String[] args) {
        check("example 1", canon(new int[][]{{1, 6}, {8, 10}, {15, 18}}), canon(merge(new int[][]{{1, 3}, {2, 6}, {8, 10}, {15, 18}})));
        check("example 2", canon(new int[][]{{1, 5}}), canon(merge(new int[][]{{1, 4}, {4, 5}})));
        check("nested", canon(new int[][]{{1, 10}}), canon(merge(new int[][]{{1, 10}, {2, 3}, {4, 5}})));
        Random r = new Random(172);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(10);
            int[][] iv = new int[n][];
            for (int i = 0; i < n; i++) { int a = r.nextInt(30); iv[i] = new int[]{a, a + r.nextInt(6)}; }
            same("random", brute(iv), canon(merge(iv)));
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
