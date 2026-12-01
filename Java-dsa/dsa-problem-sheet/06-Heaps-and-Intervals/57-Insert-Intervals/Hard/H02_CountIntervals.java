/*
 * ============================================================================
 *  HARD 02 : COUNT INTEGERS IN INTERVALS                      LeetCode #2276
 *  https://leetcode.com/problems/count-integers-in-intervals/
 *  Stage 6 · Pattern 57 · Insert Intervals
 *  Run:  java H02_CountIntervals.java
 * ============================================================================
 *
 *  PROBLEM
 *    add(left, right) adds the closed interval [left, right]; count() returns how many
 *    distinct integers are covered by at least one interval. Values up to 10^9, 10^5 calls.
 *      add [2,3], add [7,10], count -> 6, add [5,8], count -> 8
 *
 *  HOW TO THINK ABOUT IT
 *    Keep disjoint intervals in a TreeMap and a running total of covered integers.
 *    add(l, r): absorb every interval overlapping [l, r] (start <= r and end >= l):
 *        total -= its length; widen [l, r]; remove it.
 *    then put [l, r] and total += r - l + 1. count() is O(1).
 *    Amortised O(log n): each interval is merged away at most once.
 *
 *  APPROACH 1 · HASHSET OF COVERED INTEGERS              add O(r - l), count O(1)   (small coords only)
 *  APPROACH 2 · MERGE ALL INTERVALS ON EVERY count()     count O(n log n)
 *  APPROACH 3 · TREEMAP MERGE + RUNNING TOTAL (best)     add O(log n) amortised, count O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Set:   "Add every integer to a set — impossible for 10^9 but a good reference."
 *    Merge: "Store raw intervals and merge them when counting."
 *    Tree:  "Keep the union as disjoint intervals in a TreeMap with its total size. A new interval
 *            swallows every overlapping one (subtracting their sizes) and adds its merged size."
 *
 *  EDGE CASES   touching intervals ([1,2] + [3,4] are separate but adjacent — counting is unaffected);
 *               re-adding a covered interval.
 * ============================================================================
 */

import java.util.*;

public class H02_CountIntervals {

    static class SetCount { final Set<Integer> s = new HashSet<>(); void add(int l, int r) { for (int i = l; i <= r; i++) s.add(i); } int count() { return s.size(); } }

    static class MergeOnCount {
        final List<int[]> raw = new ArrayList<>();
        void add(int l, int r) { raw.add(new int[]{l, r}); }
        int count() {
            List<int[]> iv = new ArrayList<>(raw); iv.sort((a, b) -> a[0] - b[0]);
            int total = 0, s = -1, e = -2;
            for (int[] x : iv) { if (x[0] > e) { total += e - s + 1; s = x[0]; e = x[1]; } else e = Math.max(e, x[1]); }
            return total + (e - s + 1);
        }
    }

    static class CountIntervals {
        private final TreeMap<Integer, Integer> map = new TreeMap<>();
        private int total = 0;
        void add(int left, int right) {
            Map.Entry<Integer, Integer> e = map.floorEntry(right);       // last interval starting <= right
            while (e != null && e.getValue() >= left) {                  // overlaps [left, right]
                total -= e.getValue() - e.getKey() + 1;
                left = Math.min(left, e.getKey()); right = Math.max(right, e.getValue());
                map.remove(e.getKey());
                e = map.floorEntry(right);
            }
            map.put(left, right);
            total += right - left + 1;
        }
        int count() { return total; }
    }

    public static void main(String[] args) {
        CountIntervals c = new CountIntervals();
        c.add(2, 3); c.add(7, 10); int first = c.count(); c.add(5, 8);
        check("example", List.of(6, 8), List.of(first, c.count()));
        Random r = new Random(182);
        for (int t = 0; t < 100; t++) {
            SetCount a = new SetCount(); MergeOnCount b = new MergeOnCount(); CountIntervals d = new CountIntervals();
            for (int op = 0; op < 40; op++) {
                int l = r.nextInt(80), rr = l + r.nextInt(10);
                a.add(l, rr); b.add(l, rr); d.add(l, rr);
                same("merge", a.count(), b.count());
                same("tree", a.count(), d.count());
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
