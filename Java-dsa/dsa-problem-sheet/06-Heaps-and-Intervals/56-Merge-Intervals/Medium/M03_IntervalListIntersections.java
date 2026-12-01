/*
 * ============================================================================
 *  MEDIUM 03 : INTERVAL LIST INTERSECTIONS                    LeetCode #986
 *  https://leetcode.com/problems/interval-list-intersections/
 *  Stage 6 · Pattern 56 · Merge Intervals
 *  Run:  java M03_IntervalListIntersections.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two lists of closed, pairwise-disjoint, sorted intervals. Return their intersection.
 *      A [[0,2],[5,10],[13,23],[24,25]], B [[1,5],[8,12],[15,24],[25,26]]
 *      -> [[1,2],[5,5],[8,10],[15,23],[24,24],[25,25]]
 *
 *  HOW TO THINK ABOUT IT
 *    Two pointers i, j. The overlap of A[i] and B[j] is [max starts, min ends] if non-empty.
 *    Then drop the interval that ENDS FIRST — it can't overlap anything later in the other
 *    list (those start even later).
 *
 *        A[0]=[0,2], B[0]=[1,5] -> [1,2]; A ends first -> i++
 *        A[1]=[5,10], B[0]=[1,5] -> [5,5]; B ends first -> j++ ...
 *
 *  APPROACH 1 · ALL PAIRS                                Time O(n · m)
 *  APPROACH 2 · TWO POINTERS (best)                      Time O(n + m)  Space O(1) extra
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Pairs: "Intersect every A interval with every B interval; keep non-empty results, sorted."
 *    Ptrs:  "Look at the current pair: their intersection is [max start, min end] if valid. Advance
 *            whichever ends earlier, since it has no more partners."
 *
 *  EDGE CASES   one list empty; single-point overlaps ([5,5]).
 * ============================================================================
 */

import java.util.*;

public class M03_IntervalListIntersections {

    static List<List<Integer>> brute(int[][] A, int[][] B) {
        List<List<Integer>> res = new ArrayList<>();
        for (int[] a : A) for (int[] b : B) { int lo = Math.max(a[0], b[0]), hi = Math.min(a[1], b[1]); if (lo <= hi) res.add(List.of(lo, hi)); }
        res.sort(Comparator.comparing((List<Integer> x) -> x.get(0)));
        return res;
    }

    static int[][] intervalIntersection(int[][] A, int[][] B) {
        List<int[]> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < A.length && j < B.length) {
            int lo = Math.max(A[i][0], B[j][0]), hi = Math.min(A[i][1], B[j][1]);
            if (lo <= hi) res.add(new int[]{lo, hi});
            if (A[i][1] < B[j][1]) i++; else j++;                    // the one ending first is done
        }
        return res.toArray(new int[0][]);
    }

    static List<List<Integer>> asList(int[][] a) { List<List<Integer>> l = new ArrayList<>(); for (int[] x : a) l.add(List.of(x[0], x[1])); return l; }
    static int[][] disjoint(Random r) {
        List<int[]> l = new ArrayList<>(); int x = r.nextInt(3);
        for (int k = r.nextInt(6); k > 0; k--) { int a = x, b = a + r.nextInt(4); l.add(new int[]{a, b}); x = b + 1 + r.nextInt(3); }
        return l.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        check("example 1", asList(new int[][]{{1, 2}, {5, 5}, {8, 10}, {15, 23}, {24, 24}, {25, 25}}),
              asList(intervalIntersection(new int[][]{{0, 2}, {5, 10}, {13, 23}, {24, 25}}, new int[][]{{1, 5}, {8, 12}, {15, 24}, {25, 26}})));
        check("example 2", List.of(), asList(intervalIntersection(new int[][]{{1, 3}, {5, 9}}, new int[][]{})));
        Random r = new Random(174);
        for (int t = 0; t < 300; t++) { int[][] a = disjoint(r), b = disjoint(r); same("random", brute(a, b), asList(intervalIntersection(a, b))); }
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
