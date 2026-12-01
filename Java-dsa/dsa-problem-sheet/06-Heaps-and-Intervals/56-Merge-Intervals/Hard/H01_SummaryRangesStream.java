/*
 * ============================================================================
 *  HARD 01 : DATA STREAM AS DISJOINT INTERVALS                LeetCode #352
 *  https://leetcode.com/problems/data-stream-as-disjoint-intervals/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java H01_SummaryRangesStream.java
 * ============================================================================
 *
 *  PROBLEM
 *    addNum(value) adds a non-negative integer; getIntervals() returns the numbers seen so
 *    far as sorted disjoint intervals.
 *      add 1 -> [[1,1]]; add 3 -> [[1,1],[3,3]]; add 7; add 2 -> [[1,3],[7,7]]; add 6 -> [[1,3],[6,7]]
 *    Follow-up: many merges, few distinct intervals.
 *
 *  HOW TO THINK ABOUT IT
 *    Option A: keep a sorted set of values; getIntervals walks it, grouping consecutive runs
 *    (LC 228). add O(log n), get O(n).
 *    Option B: keep the INTERVALS in a TreeMap start -> end and merge on add:
 *      lo = interval with the largest start <= value, hi = interval starting at value + 1
 *      - value already inside lo           -> nothing
 *      - lo ends at value - 1 and hi exists -> join lo + value + hi
 *      - lo ends at value - 1               -> extend lo
 *      - hi exists                          -> extend hi to start at value
 *      - otherwise                          -> new [value, value]
 *    add O(log k), get O(k) for k intervals.
 *
 *  APPROACH 1 · SORTED SET OF VALUES, GROUP ON QUERY     add O(log n), get O(n)
 *  APPROACH 2 · TREEMAP OF INTERVALS, MERGE ON ADD (best) add O(log k), get O(k)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:  "Store values in a TreeSet and build runs when asked."
 *    Map:  "Store intervals by start. For a new value, look at the interval just before it
 *           (floorEntry) and the one starting at value + 1; merge with either or both, or create a
 *           new one. Queries are just the map's entries."
 *
 *  EDGE CASES   duplicate values; value 0; bridging two intervals.
 * ============================================================================
 */

import java.util.*;

public class H01_SummaryRangesStream {

    static class ValueSet {
        final TreeSet<Integer> vals = new TreeSet<>();
        void addNum(int v) { vals.add(v); }
        int[][] getIntervals() {
            List<int[]> res = new ArrayList<>();
            for (int v : vals) {
                if (!res.isEmpty() && res.get(res.size() - 1)[1] == v - 1) res.get(res.size() - 1)[1] = v;
                else res.add(new int[]{v, v});
            }
            return res.toArray(new int[0][]);
        }
    }

    static class SummaryRanges {
        private final TreeMap<Integer, Integer> map = new TreeMap<>();   // start -> end
        void addNum(int value) {
            Map.Entry<Integer, Integer> lo = map.floorEntry(value);
            Integer hiEnd = map.get(value + 1);
            if (lo != null && lo.getValue() >= value) return;            // already covered
            boolean joinLo = lo != null && lo.getValue() == value - 1;
            if (joinLo && hiEnd != null) { map.put(lo.getKey(), hiEnd); map.remove(value + 1); }
            else if (joinLo) map.put(lo.getKey(), value);
            else if (hiEnd != null) { map.remove(value + 1); map.put(value, hiEnd); }
            else map.put(value, value);
        }
        int[][] getIntervals() {
            int[][] res = new int[map.size()][];
            int i = 0;
            for (Map.Entry<Integer, Integer> e : map.entrySet()) res[i++] = new int[]{e.getKey(), e.getValue()};
            return res;
        }
    }

    public static void main(String[] args) {
        SummaryRanges s = new SummaryRanges();
        List<String> got = new ArrayList<>();
        for (int v : new int[]{1, 3, 7, 2, 6}) { s.addNum(v); got.add(Arrays.deepToString(s.getIntervals())); }
        check("example", List.of("[[1, 1]]", "[[1, 1], [3, 3]]", "[[1, 1], [3, 3], [7, 7]]", "[[1, 3], [7, 7]]", "[[1, 3], [6, 7]]"), got);
        Random r = new Random(176);
        for (int t = 0; t < 100; t++) {
            ValueSet a = new ValueSet(); SummaryRanges b = new SummaryRanges();
            for (int op = 0; op < 40; op++) {
                int v = r.nextInt(30);
                a.addNum(v); b.addNum(v);
                same("intervals", Arrays.deepToString(a.getIntervals()), Arrays.deepToString(b.getIntervals()));
            }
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
