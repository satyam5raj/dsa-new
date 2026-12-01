/*
 * ============================================================================
 *  MEDIUM 04 : MINIMUM TIME DIFFERENCE                        LeetCode #539
 *  https://leetcode.com/problems/minimum-time-difference/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java M04_MinimumTimeDifference.java
 * ============================================================================
 *
 *  PROBLEM
 *    Times "HH:MM" on a 24-hour clock. Return the minimum difference in minutes
 *    between any two times (the clock wraps around midnight).
 *      ["23:59","00:00"] -> 1      ["00:00","23:59","00:00"] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Convert to minutes 0..1439. The closest pair is ADJACENT in sorted order, plus
 *    the wrap-around pair (first + 1440 - last).
 *    There are only 1440 possible minutes -> a boolean bucket per minute replaces
 *    sorting. Pigeonhole: more than 1440 times means a duplicate -> 0 immediately.
 *
 *      23:59 -> 1439, 00:00 -> 0
 *      buckets: 0 ✓ ... 1439 ✓     adjacent gap 1439, wrap gap 0 + 1440 - 1439 = 1  -> 1
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all pairs with min(d, 1440 - d) -> O(n^2).
 *    2. Sort minutes, check neighbours + the wrap pair -> O(n log n).
 *    3. 1440 buckets -> O(n + 1440); early exit if n > 1440.
 *
 *  APPROACH 1 · BRUTE FORCE — all pairs                   Time O(n^2)        Space O(n)
 *  APPROACH 2 · SORT MINUTES                              Time O(n log n)    Space O(n)
 *  APPROACH 3 · 1440 BUCKETS (best)                       Time O(n + 1440)   Space O(1440)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The domain is tiny and fixed, so bucket "sorting" is linear and the pigeonhole
 *    argument even caps n.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Compare every pair, using the shorter way around the clock."
 *    Sort:  "Sort the minute values; the answer is the smallest neighbour gap or the gap that
 *            wraps from the last time to the first."
 *    Bucket:"Only 1440 minutes exist: mark them in a boolean array (a repeat means 0), then
 *            scan the marks once tracking the previous marked minute, plus the wrap gap."
 *
 *  EDGE CASES   duplicates -> 0; exactly two times across midnight.
 * ============================================================================
 */

import java.util.*;

public class M04_MinimumTimeDifference {

    static int mins(String t) { return Integer.parseInt(t.substring(0, 2)) * 60 + Integer.parseInt(t.substring(3)); }

    static int findMinBrute(List<String> tp) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < tp.size(); i++)
            for (int j = i + 1; j < tp.size(); j++) {
                int d = Math.abs(mins(tp.get(i)) - mins(tp.get(j)));
                best = Math.min(best, Math.min(d, 1440 - d));
            }
        return best;
    }

    static int findMinSort(List<String> tp) {
        int[] m = tp.stream().mapToInt(M04_MinimumTimeDifference::mins).sorted().toArray();
        int best = m[0] + 1440 - m[m.length - 1];             // wrap-around pair
        for (int i = 1; i < m.length; i++) best = Math.min(best, m[i] - m[i - 1]);
        return best;
    }

    static int findMinDifference(List<String> tp) {
        if (tp.size() > 1440) return 0;                       // pigeonhole: a duplicate exists
        boolean[] seen = new boolean[1440];
        for (String t : tp) { int m = mins(t); if (seen[m]) return 0; seen[m] = true; }
        int first = -1, prev = -1, best = Integer.MAX_VALUE;
        for (int m = 0; m < 1440; m++) {
            if (!seen[m]) continue;
            if (first < 0) first = m; else best = Math.min(best, m - prev);
            prev = m;
        }
        return Math.min(best, first + 1440 - prev);
    }

    public static void main(String[] args) {
        check("23:59, 00:00", 1, findMinDifference(List.of("23:59", "00:00")));
        check("00:00, 23:59, 00:00", 0, findMinDifference(List.of("00:00", "23:59", "00:00")));
        Random r = new Random(5);
        for (int t = 0; t < 400; t++) {
            List<String> tp = new ArrayList<>();
            for (int i = 2 + r.nextInt(8); i > 0; i--) tp.add(String.format("%02d:%02d", r.nextInt(24), r.nextInt(60)));
            int want = findMinBrute(tp);
            same("sort", want, findMinSort(tp));
            same("bucket " + tp, want, findMinDifference(tp));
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
