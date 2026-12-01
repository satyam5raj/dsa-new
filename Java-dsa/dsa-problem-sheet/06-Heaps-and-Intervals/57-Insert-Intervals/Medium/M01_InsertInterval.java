/*
 * ============================================================================
 *  MEDIUM 01 : INSERT INTERVAL                                LeetCode #57
 *  https://leetcode.com/problems/insert-interval/
 *  Stage 6 · Pattern 57 · Insert Intervals
 *  Run:  java M01_InsertInterval.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sorted, non-overlapping intervals + one new interval. Insert it, merging if needed.
 *      [[1,3],[6,9]], [2,5] -> [[1,5],[6,9]]
 *      [[1,2],[3,5],[6,7],[8,10],[12,16]], [4,8] -> [[1,2],[3,10],[12,16]]
 *
 *  HOW TO THINK ABOUT IT
 *    Three phases in one pass:
 *      before:  intervals with end < new.start          -> copy
 *      overlap: intervals with start <= new.end         -> absorb (min start, max end)
 *      after:   the rest                                -> copy
 *    Binary search can find where the phases begin (O(log n)), but copying the output is
 *    O(n) anyway.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Add the new interval and run Merge Intervals (sort + sweep) -> O(n log n).
 *    2. Three-phase linear pass -> O(n), no sort.
 *
 *  APPROACH 1 · APPEND + SORT + MERGE                    Time O(n log n)
 *  APPROACH 2 · THREE-PHASE PASS (best)                  Time O(n)  Space O(n) output
 *  APPROACH 3 · BINARY SEARCH PHASE BOUNDARIES + COPY    Time O(log n) search + O(n) copy
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Merge: "Reuse Merge Intervals on the list plus the new one — correct but ignores sortedness."
 *    Pass:  "Copy intervals that finish before the new one starts; merge all intervals that start
 *            before the new one ends into it; append it; copy the remainder."
 *    BS:    "The before-phase ends at the first interval with end ≥ new.start, and the overlap phase
 *            ends at the first with start > new.end — both found by binary search."
 *
 *  EDGE CASES   empty list; new interval before all / after all / covering all; touching endpoints.
 * ============================================================================
 */

import java.util.*;

public class M01_InsertInterval {

    static int[][] viaMerge(int[][] iv, int[] nw) {
        int[][] all = Arrays.copyOf(iv, iv.length + 1);
        all[iv.length] = nw;
        Arrays.sort(all, (a, b) -> a[0] - b[0]);
        List<int[]> out = new ArrayList<>();
        for (int[] c : all) {
            if (out.isEmpty() || out.get(out.size() - 1)[1] < c[0]) out.add(c.clone());
            else out.get(out.size() - 1)[1] = Math.max(out.get(out.size() - 1)[1], c[1]);
        }
        return out.toArray(new int[0][]);
    }

    static int[][] insert(int[][] intervals, int[] newInterval) {
        List<int[]> out = new ArrayList<>();
        int i = 0, n = intervals.length;
        int s = newInterval[0], e = newInterval[1];
        while (i < n && intervals[i][1] < s) out.add(intervals[i++]);                    // before
        while (i < n && intervals[i][0] <= e) { s = Math.min(s, intervals[i][0]); e = Math.max(e, intervals[i][1]); i++; }   // overlap
        out.add(new int[]{s, e});
        while (i < n) out.add(intervals[i++]);                                            // after
        return out.toArray(new int[0][]);
    }

    static int[][] viaBinarySearch(int[][] iv, int[] nw) {
        int n = iv.length;
        int a = lower(iv, nw[0], 1), b = lower(iv, nw[1] + 1, 0);   // first end >= start ; first start > end
        int s = nw[0], e = nw[1];
        if (a < b) { s = Math.min(s, iv[a][0]); e = Math.max(e, iv[b - 1][1]); }
        int[][] out = new int[a + 1 + (n - b)][];
        for (int i = 0; i < a; i++) out[i] = iv[i];
        out[a] = new int[]{s, e};
        for (int i = b; i < n; i++) out[a + 1 + i - b] = iv[i];
        return out;
    }
    static int lower(int[][] iv, int target, int field) {               // first index with iv[i][field] >= target
        int lo = 0, hi = iv.length;
        while (lo < hi) { int m = (lo + hi) >>> 1; if (iv[m][field] < target) lo = m + 1; else hi = m; }
        return lo;
    }

    static int[][] disjoint(Random r) {
        List<int[]> l = new ArrayList<>(); int x = r.nextInt(3);
        for (int k = r.nextInt(6); k > 0; k--) { int a = x, b = a + r.nextInt(4); l.add(new int[]{a, b}); x = b + 1 + r.nextInt(3); }
        return l.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        check("example 1", "[[1, 5], [6, 9]]", Arrays.deepToString(insert(new int[][]{{1, 3}, {6, 9}}, new int[]{2, 5})));
        check("example 2", "[[1, 2], [3, 10], [12, 16]]", Arrays.deepToString(insert(new int[][]{{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, new int[]{4, 8})));
        check("empty", "[[5, 7]]", Arrays.deepToString(insert(new int[][]{}, new int[]{5, 7})));
        Random r = new Random(179);
        for (int t = 0; t < 400; t++) {
            int[][] iv = disjoint(r);
            int a = r.nextInt(30); int[] nw = {a, a + r.nextInt(8)};
            String want = Arrays.deepToString(viaMerge(iv, nw));
            same("pass", want, Arrays.deepToString(insert(iv, nw.clone())));
            same("binary search", want, Arrays.deepToString(viaBinarySearch(iv, nw.clone())));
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
