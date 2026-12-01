/*
 * ============================================================================
 *  HARD 01 : RANGE MODULE                                     LeetCode #715
 *  https://leetcode.com/problems/range-module/
 *  Stage 6 · Pattern 57 · Insert Intervals
 *  Run:  java H01_RangeModule.java
 * ============================================================================
 *
 *  PROBLEM
 *    Track half-open ranges of real numbers over [1, 10^9):
 *      addRange(l, r), removeRange(l, r), queryRange(l, r) -> is EVERY number in [l, r)
 *      tracked?   Up to 10^4 calls.
 *      add [10,20); remove [14,16); query [10,14) true; [13,15) false; [16,17) true
 *
 *  HOW TO THINK ABOUT IT
 *    Keep the tracked set as disjoint intervals in a TreeMap start -> end.
 *      add(l, r):    absorb every interval overlapping or touching [l, r] (start <= r and
 *                    end >= l): new start = min, new end = max; remove them; put the merged one.
 *      remove(l, r): for every interval overlapping (l, r): delete it and put back its left
 *                    part [start, l) and right part [r, end) if non-empty (LC 1272 locally).
 *      query(l, r):  the interval with the largest start <= l must exist and have end >= r.
 *    Each interval is created once and removed once -> amortised O(log n) per op.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Boolean array over coordinates — impossible for 10^9 (fine for tests with small ranges).
 *    2. Sorted LIST of intervals, rebuilt per operation -> O(n) per op.
 *    3. TreeMap of intervals -> O(log n) amortised. (A segment tree with lazy propagation over
 *       compressed coordinates is the heavy alternative.)
 *
 *  APPROACH 1 · BOOLEAN ARRAY OF POINTS (small coords)   O(r - l) per op
 *  APPROACH 2 · SORTED LIST OF INTERVALS                 O(n) per op
 *  APPROACH 3 · TREEMAP OF INTERVALS (best)              O(log n) amortised per op
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    List: "Insert/remove/query with the linear passes of Insert Interval and Remove Interval."
 *    Tree: "Intervals keyed by start. add: walk from floorKey(l) over every interval starting at or
 *           before r, merging those that reach l. remove: same walk, cutting each into the parts
 *           outside [l, r). query: floorEntry(l) must cover r."
 *
 *  EDGE CASES   touching ranges merge on add; removing from the middle splits one interval.
 * ============================================================================
 */

import java.util.*;

public class H01_RangeModule {

    interface RM { void addRange(int l, int r); boolean queryRange(int l, int r); void removeRange(int l, int r); }

    static class Points implements RM {
        final boolean[] on = new boolean[200];
        public void addRange(int l, int r) { for (int i = l; i < r; i++) on[i] = true; }
        public boolean queryRange(int l, int r) { for (int i = l; i < r; i++) if (!on[i]) return false; return true; }
        public void removeRange(int l, int r) { for (int i = l; i < r; i++) on[i] = false; }
    }

    static class ListRM implements RM {
        List<int[]> iv = new ArrayList<>();
        public void addRange(int l, int r) {
            List<int[]> out = new ArrayList<>(); int i = 0;
            while (i < iv.size() && iv.get(i)[1] < l) out.add(iv.get(i++));
            while (i < iv.size() && iv.get(i)[0] <= r) { l = Math.min(l, iv.get(i)[0]); r = Math.max(r, iv.get(i)[1]); i++; }
            out.add(new int[]{l, r});
            while (i < iv.size()) out.add(iv.get(i++));
            iv = out;
        }
        public boolean queryRange(int l, int r) { for (int[] a : iv) if (a[0] <= l && r <= a[1]) return true; return false; }
        public void removeRange(int l, int r) {
            List<int[]> out = new ArrayList<>();
            for (int[] a : iv) {
                if (a[1] <= l || a[0] >= r) { out.add(a); continue; }
                if (a[0] < l) out.add(new int[]{a[0], l});
                if (a[1] > r) out.add(new int[]{r, a[1]});
            }
            iv = out;
        }
    }

    static class RangeModule implements RM {
        private final TreeMap<Integer, Integer> map = new TreeMap<>();
        public void addRange(int left, int right) {
            Integer k = map.floorKey(left);
            if (k == null || map.get(k) < left) k = map.ceilingKey(left);   // first interval that may touch
            while (k != null && k <= right) {
                int end = map.get(k);
                left = Math.min(left, k); right = Math.max(right, end);
                map.remove(k);
                k = map.ceilingKey(k);
            }
            map.put(left, right);
        }
        public boolean queryRange(int left, int right) {
            Map.Entry<Integer, Integer> e = map.floorEntry(left);
            return e != null && e.getValue() >= right;
        }
        public void removeRange(int left, int right) {
            Integer k = map.floorKey(left);
            if (k == null || map.get(k) <= left) k = map.higherKey(left);
            if (k == null) k = Integer.MAX_VALUE;
            List<int[]> keep = new ArrayList<>();
            while (k != Integer.MAX_VALUE && k < right) {
                int end = map.remove(k);
                if (k < left) keep.add(new int[]{k, left});
                if (end > right) keep.add(new int[]{right, end});
                Integer nk = map.higherKey(k);
                k = nk == null ? Integer.MAX_VALUE : nk;
            }
            for (int[] p : keep) map.put(p[0], p[1]);
        }
    }

    public static void main(String[] args) {
        RangeModule m = new RangeModule();
        m.addRange(10, 20); m.removeRange(14, 16);
        check("example", List.of(true, false, true), List.of(m.queryRange(10, 14), m.queryRange(13, 15), m.queryRange(16, 17)));
        Random r = new Random(181);
        for (int t = 0; t < 100; t++) {
            RM a = new Points(), b = new ListRM(), c = new RangeModule();
            for (int op = 0; op < 60; op++) {
                int l = 1 + r.nextInt(60), rr = l + 1 + r.nextInt(15);
                switch (r.nextInt(3)) {
                    case 0 -> { a.addRange(l, rr); b.addRange(l, rr); c.addRange(l, rr); }
                    case 1 -> { a.removeRange(l, rr); b.removeRange(l, rr); c.removeRange(l, rr); }
                    default -> { boolean w = a.queryRange(l, rr); same("list", w, b.queryRange(l, rr)); same("tree", w, c.queryRange(l, rr)); }
                }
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
