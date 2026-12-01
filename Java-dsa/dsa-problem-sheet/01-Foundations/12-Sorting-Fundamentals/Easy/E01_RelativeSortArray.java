/*
 * ============================================================================
 *  EASY 01 : RELATIVE SORT ARRAY                              LeetCode #1122
 *  https://leetcode.com/problems/relative-sort-array/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java E01_RelativeSortArray.java
 * ============================================================================
 *
 *  PROBLEM
 *    arr2 has distinct values, all present in arr1. Sort arr1 so that its values
 *    follow arr2's order; values not in arr2 go at the end in ascending order.
 *    Values are 0..1000.
 *      arr1 = [2,3,1,3,2,4,6,7,9,2,19], arr2 = [2,1,4,3,9,6]
 *      -> [2,2,2,1,4,3,3,9,6,7,19]
 *
 *  HOW TO THINK ABOUT IT
 *    Give each value a RANK: its position in arr2, or 1000 + value if absent.
 *    Sorting by rank gives the answer. Since values are tiny, skip comparisons:
 *    count every value, then output arr2's values by count, then the rest 0..1000.
 *
 *      counts: 1:1 2:3 3:2 4:1 6:1 7:1 9:1 19:1
 *      walk arr2: 2,2,2, 1, 4, 3,3, 9, 6      then leftovers ascending: 7, 19
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: comparator that calls indexOf in arr2 per comparison -> O(n log n · m).
 *    2. Precompute rank in a map/array -> O(n log n).
 *    3. Counting sort (range 0..1000) -> O(n + m + 1000).
 *
 *  APPROACH 1 · BRUTE FORCE — comparator with indexOf     Time O(n log n · m)  Space O(n)
 *  APPROACH 2 · PRECOMPUTED RANK COMPARATOR               Time O(n log n)      Space O(n)
 *  APPROACH 3 · COUNTING SORT (best)                      Time O(n + 1001)     Space O(1001)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Precomputing the key removes the O(m) lookup from every comparison; counting
 *    removes comparisons entirely because the value range is small.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Sort with a comparator that looks up each value's position in arr2."
 *    Rank:  "Precompute rank[v] = index in arr2, or 1000+v when absent, and sort by rank."
 *    Count: "Values are at most 1000, so I count them, emit arr2's values in order by
 *            count, then the remaining values in increasing order. O(n + 1000)."
 *
 *  EDGE CASES   no leftovers; all leftovers (empty arr2 not allowed, but works).
 * ============================================================================
 */

import java.util.*;

public class E01_RelativeSortArray {

    static int[] relativeSortBrute(int[] arr1, int[] arr2) {
        List<Integer> order = new ArrayList<>();
        for (int x : arr2) order.add(x);
        Integer[] a = Arrays.stream(arr1).boxed().toArray(Integer[]::new);
        Arrays.sort(a, (x, y) -> {
            int ix = order.indexOf(x), iy = order.indexOf(y);           // O(m) per comparison
            if (ix >= 0 && iy >= 0) return Integer.compare(ix, iy);
            if (ix >= 0) return -1;
            if (iy >= 0) return 1;
            return Integer.compare(x, y);
        });
        return Arrays.stream(a).mapToInt(Integer::intValue).toArray();
    }

    static int[] relativeSortRank(int[] arr1, int[] arr2) {
        int[] rank = new int[1001];
        for (int v = 0; v <= 1000; v++) rank[v] = 1000 + v;
        for (int i = 0; i < arr2.length; i++) rank[arr2[i]] = i;
        Integer[] a = Arrays.stream(arr1).boxed().toArray(Integer[]::new);
        Arrays.sort(a, Comparator.comparingInt(x -> rank[x]));
        return Arrays.stream(a).mapToInt(Integer::intValue).toArray();
    }

    static int[] relativeSortArray(int[] arr1, int[] arr2) {
        int[] cnt = new int[1001];
        for (int x : arr1) cnt[x]++;
        int[] out = new int[arr1.length];
        int w = 0;
        for (int x : arr2) while (cnt[x]-- > 0) out[w++] = x;           // arr2 order first
        for (int v = 0; v <= 1000; v++) while (cnt[v]-- > 0) out[w++] = v;  // leftovers ascending
        return out;
    }

    public static void main(String[] args) {
        check("example 1", new int[]{2, 2, 2, 1, 4, 3, 3, 9, 6, 7, 19},
                relativeSortArray(new int[]{2, 3, 1, 3, 2, 4, 6, 7, 9, 2, 19}, new int[]{2, 1, 4, 3, 9, 6}));
        check("example 2", new int[]{22, 28, 8, 6, 17, 44},
                relativeSortArray(new int[]{28, 6, 22, 8, 44, 17}, new int[]{22, 28, 8, 6}));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a1 = randArray(r, 1 + r.nextInt(12), 0, 12);
            int[] distinct = Arrays.stream(a1).distinct().toArray();
            int m = 1 + r.nextInt(distinct.length);
            int[] a2 = Arrays.copyOf(distinct, m);
            int[] want = relativeSortBrute(a1, a2);
            same("rank", want, relativeSortRank(a1, a2));
            same("count " + Arrays.toString(a1), want, relativeSortArray(a1, a2));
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
