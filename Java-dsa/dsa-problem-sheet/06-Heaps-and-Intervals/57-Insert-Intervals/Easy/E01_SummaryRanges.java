/*
 * ============================================================================
 *  EASY 01 : SUMMARY RANGES  (revisited as point-by-point insertion)   LeetCode #228
 *  https://leetcode.com/problems/summary-ranges/
 *  Stage 6 · Pattern 57 · Insert Intervals
 *  Run:  java E01_SummaryRanges.java
 *  Full write-up: 06-Heaps-and-Intervals/56-Merge-Intervals/Easy/E01_SummaryRanges.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Process the numbers left to right, INSERTING each as the interval [x, x] into a list
 *    that is always sorted and disjoint. Because the input is sorted, the new point can only
 *    touch the LAST interval: extend it if x == last.end + 1, otherwise append. That's the
 *    insert-interval pass where "before" is everything and "overlap" is at most the last one.
 *
 *  APPROACH 1 · GENERAL INSERT PASS FOR EACH POINT       Time O(n^2)
 *  APPROACH 2 · ONLY CHECK THE LAST INTERVAL (best)      Time O(n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Each number is a one-point interval inserted into a sorted list. Since numbers arrive in
 *     order, only the last interval can be extended."
 * ============================================================================
 */

import java.util.*;

public class E01_SummaryRanges {

    static List<long[]> insert(List<long[]> iv, long[] nw) {          // general insert (touching merges too)
        List<long[]> out = new ArrayList<>();
        int i = 0;
        while (i < iv.size() && iv.get(i)[1] + 1 < nw[0]) out.add(iv.get(i++));
        while (i < iv.size() && iv.get(i)[0] <= nw[1] + 1) { nw[0] = Math.min(nw[0], iv.get(i)[0]); nw[1] = Math.max(nw[1], iv.get(i)[1]); i++; }
        out.add(nw);
        while (i < iv.size()) out.add(iv.get(i++));
        return out;
    }
    static List<String> viaInsert(int[] nums) {
        List<long[]> iv = new ArrayList<>();
        for (int x : nums) iv = insert(iv, new long[]{x, x});
        List<String> res = new ArrayList<>();
        for (long[] p : iv) res.add(p[0] == p[1] ? "" + p[0] : p[0] + "->" + p[1]);
        return res;
    }

    static List<String> summaryRanges(int[] nums) {
        List<long[]> iv = new ArrayList<>();
        for (int x : nums) {
            if (!iv.isEmpty() && iv.get(iv.size() - 1)[1] + 1 == x) iv.get(iv.size() - 1)[1] = x;   // extend the last
            else iv.add(new long[]{x, x});
        }
        List<String> res = new ArrayList<>();
        for (long[] p : iv) res.add(p[0] == p[1] ? "" + p[0] : p[0] + "->" + p[1]);
        return res;
    }

    public static void main(String[] args) {
        check("example 1", List.of("0->2", "4->5", "7"), summaryRanges(new int[]{0, 1, 2, 4, 5, 7}));
        check("example 2", List.of("0", "2->4", "6", "8->9"), summaryRanges(new int[]{0, 2, 3, 4, 6, 8, 9}));
        Random r = new Random(178);
        for (int t = 0; t < 300; t++) { int[] a = r.ints(r.nextInt(20), -15, 15).distinct().sorted().toArray(); same("random", viaInsert(a), summaryRanges(a)); }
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
