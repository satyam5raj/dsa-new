/*
 * ============================================================================
 *  EASY 01 : SORT ARRAY BY INCREASING FREQUENCY  (bucket view)   LeetCode #1636
 *  https://leetcode.com/problems/sort-array-by-increasing-frequency/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java E01_SortByIncreasingFrequency.java
 *  Full write-up: 01-Foundations/12-Sorting-Fundamentals/Hard/H02_SortByIncreasingFrequency.java
 * ============================================================================
 *
 *  WHY IT'S A BUCKET SORT PROBLEM
 *    Primary key = frequency (1..n) -> buckets by frequency, read from LOW to HIGH.
 *    Secondary key = value descending -> fill each bucket by walking values from high
 *    to low (values are in [-100, 100], so that walk is also a counting pass).
 *
 *      [2,3,1,3,2]   freq: 1→1, 2→2, 3→2
 *      bucket 1: [1]        bucket 2: [3, 2]   (values high -> low)
 *      output: 1, 3 3, 2 2
 *
 *  APPROACH 1 · BRUTE FORCE — comparator recounting       Time O(n^2 log n)
 *  APPROACH 2 · FREQUENCY BUCKETS (best)                  Time O(n + 201)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "Count values, then put each value into bucket[frequency], visiting values from 100 down
 *     to −100 so each bucket is already in decreasing order. Read buckets from frequency 1 up,
 *     repeating each value its frequency. Linear."
 * ============================================================================
 */

import java.util.*;

public class E01_SortByIncreasingFrequency {

    static int[] frequencySortBrute(int[] nums) {
        Integer[] a = Arrays.stream(nums).boxed().toArray(Integer[]::new);
        Arrays.sort(a, (x, y) -> {
            int fx = 0, fy = 0;
            for (int v : nums) { if (v == x) fx++; if (v == y) fy++; }
            return fx != fy ? fx - fy : y - x;
        });
        return Arrays.stream(a).mapToInt(Integer::intValue).toArray();
    }

    static int[] frequencySort(int[] nums) {
        int[] freq = new int[201];
        for (int x : nums) freq[x + 100]++;
        List<List<Integer>> bucket = new ArrayList<>();
        for (int f = 0; f <= nums.length; f++) bucket.add(new ArrayList<>());
        for (int v = 100; v >= -100; v--) if (freq[v + 100] > 0) bucket.get(freq[v + 100]).add(v);
        int[] out = new int[nums.length];
        int w = 0;
        for (int f = 1; f <= nums.length; f++) for (int v : bucket.get(f)) for (int c = 0; c < f; c++) out[w++] = v;
        return out;
    }

    public static void main(String[] args) {
        check("[1,1,2,2,2,3]", new int[]{3, 1, 1, 2, 2, 2}, frequencySort(new int[]{1, 1, 2, 2, 2, 3}));
        check("[2,3,1,3,2]", new int[]{1, 3, 3, 2, 2}, frequencySort(new int[]{2, 3, 1, 3, 2}));
        Random r = new Random(1);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -4, 4);
            same(Arrays.toString(a), frequencySortBrute(a), frequencySort(a));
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
