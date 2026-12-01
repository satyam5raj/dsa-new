/*
 * ============================================================================
 *  EASY 02 : RELATIVE SORT ARRAY  (revisited as counting sort)   LeetCode #1122
 *  https://leetcode.com/problems/relative-sort-array/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java E02_RelativeSortArray.java
 *  Full write-up: 01-Foundations/12-Sorting-Fundamentals/Easy/E01_RelativeSortArray.java
 * ============================================================================
 *
 *  WHY IT'S A COUNTING SORT PROBLEM
 *    Values are 0..1000. Count them once; then the output order is just "walk
 *    arr2's values, then walk 0..1000", emitting each value count times. No
 *    comparisons at all.
 *
 *  APPROACH 1 · BRUTE FORCE — comparator with ranks       Time O(n log n)
 *  APPROACH 2 · COUNTING SORT (best)                      Time O(n + m + 1001)  Space O(1001)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Count every value of arr1. Output arr2's values in order, each as many times as it
 *     appears, zeroing their counts; then output the remaining values in increasing order
 *     by walking the count array."
 * ============================================================================
 */

import java.util.*;

public class E02_RelativeSortArray {

    static int[] relativeSortComparator(int[] arr1, int[] arr2) {
        int[] rank = new int[1001];
        for (int v = 0; v <= 1000; v++) rank[v] = 1000 + v;
        for (int i = 0; i < arr2.length; i++) rank[arr2[i]] = i;
        return Arrays.stream(arr1).boxed().sorted(Comparator.comparingInt(x -> rank[x])).mapToInt(Integer::intValue).toArray();
    }

    static int[] relativeSortArray(int[] arr1, int[] arr2) {
        int[] cnt = new int[1001], out = new int[arr1.length];
        for (int x : arr1) cnt[x]++;
        int w = 0;
        for (int x : arr2) while (cnt[x]-- > 0) out[w++] = x;
        for (int v = 0; v <= 1000; v++) while (cnt[v]-- > 0) out[w++] = v;
        return out;
    }

    public static void main(String[] args) {
        check("example", new int[]{2, 2, 2, 1, 4, 3, 3, 9, 6, 7, 19}, relativeSortArray(new int[]{2, 3, 1, 3, 2, 4, 6, 7, 9, 2, 19}, new int[]{2, 1, 4, 3, 9, 6}));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a1 = randArray(r, 1 + r.nextInt(12), 0, 12);
            int[] d = Arrays.stream(a1).distinct().toArray();
            int[] a2 = Arrays.copyOf(d, 1 + r.nextInt(d.length));
            same(Arrays.toString(a1), relativeSortComparator(a1, a2), relativeSortArray(a1, a2));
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
