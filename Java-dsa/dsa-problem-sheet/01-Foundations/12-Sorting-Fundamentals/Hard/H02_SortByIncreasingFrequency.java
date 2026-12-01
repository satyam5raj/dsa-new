/*
 * ============================================================================
 *  HARD 02 : SORT ARRAY BY INCREASING FREQUENCY               LeetCode #1636
 *  https://leetcode.com/problems/sort-array-by-increasing-frequency/
 *  Stage 1 · Pattern 12 · Sorting Fundamentals
 *  Run:  java H02_SortByIncreasingFrequency.java
 * ============================================================================
 *
 *  PROBLEM
 *    Sort by frequency ascending; values with equal frequency go in DECREASING
 *    value order. -100 <= nums[i] <= 100.
 *      [1,1,2,2,2,3] -> [3,1,1,2,2,2]      [2,3,1,3,2] -> [1,3,3,2,2]
 *
 *  HOW TO THINK ABOUT IT
 *    Two-level sort key: (frequency ascending, value descending).
 *
 *      counts: 1→2, 2→3, 3→1
 *      key:    3:(1)  1:(2)  2:(3)     -> 3, 1 1, 2 2 2
 *
 *    The common bug: computing the frequency INSIDE the comparator (a scan per
 *    comparison). Count once, then compare by the stored counts.
 *    Better still: values are in [-100, 100] and frequencies <= n, so bucket by
 *    frequency and, inside each bucket, list values from high to low.
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: comparator that counts each value by scanning -> O(n^2 log n).
 *    2. Count once (array offset by 100), sort Integer[] with
 *       comparingInt(freq).thenComparing(reverseOrder()) -> O(n log n).
 *    3. Bucket by frequency -> O(n + 201).
 *
 *  APPROACH 1 · BRUTE FORCE — recount inside comparator    Time O(n^2 log n)  Space O(n)
 *  APPROACH 2 · COUNT ONCE + TWO-KEY COMPARATOR            Time O(n log n)    Space O(n)
 *  APPROACH 3 · BUCKETS BY FREQUENCY (best)                Time O(n + 201)    Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The key is precomputed once instead of n log n times; buckets avoid
 *    comparison sorting because both keys have small ranges.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "A comparator that counts both values every time: correct but O(n² log n)."
 *    Sort:   "Count frequencies once, then sort by (frequency ascending, value descending)
 *             with a chained comparator: O(n log n)."
 *    Bucket: "Values are in [−100, 100]: I group values by frequency, and walk frequencies
 *             from 1 upward, outputting each bucket's values from largest to smallest,
 *             each repeated freq times. Linear."
 *
 *  EDGE CASES   all distinct (ties everywhere -> descending order); negatives.
 * ============================================================================
 */

import java.util.*;

public class H02_SortByIncreasingFrequency {

    static int[] frequencySortBrute(int[] nums) {
        Integer[] a = Arrays.stream(nums).boxed().toArray(Integer[]::new);
        Arrays.sort(a, (x, y) -> {
            int fx = 0, fy = 0;
            for (int v : nums) { if (v == x) fx++; if (v == y) fy++; }     // O(n) per comparison
            return fx != fy ? Integer.compare(fx, fy) : Integer.compare(y, x);
        });
        return Arrays.stream(a).mapToInt(Integer::intValue).toArray();
    }

    static int[] frequencySortComparator(int[] nums) {
        int[] freq = new int[201];
        for (int x : nums) freq[x + 100]++;
        Integer[] a = Arrays.stream(nums).boxed().toArray(Integer[]::new);
        Arrays.sort(a, Comparator.<Integer>comparingInt(x -> freq[x + 100]).thenComparing(Comparator.reverseOrder()));
        return Arrays.stream(a).mapToInt(Integer::intValue).toArray();
    }

    static int[] frequencySort(int[] nums) {
        int[] freq = new int[201];
        for (int x : nums) freq[x + 100]++;
        List<List<Integer>> bucket = new ArrayList<>();
        for (int f = 0; f <= nums.length; f++) bucket.add(new ArrayList<>());
        for (int v = 100; v >= -100; v--) if (freq[v + 100] > 0) bucket.get(freq[v + 100]).add(v);   // high to low
        int[] out = new int[nums.length];
        int w = 0;
        for (int f = 1; f <= nums.length; f++)
            for (int v : bucket.get(f)) for (int c = 0; c < f; c++) out[w++] = v;
        return out;
    }

    public static void main(String[] args) {
        check("[1,1,2,2,2,3]", new int[]{3, 1, 1, 2, 2, 2}, frequencySort(new int[]{1, 1, 2, 2, 2, 3}));
        check("[2,3,1,3,2]", new int[]{1, 3, 3, 2, 2}, frequencySort(new int[]{2, 3, 1, 3, 2}));
        check("[-1,1,-6,4,5,-6,1,4,1]", new int[]{5, -1, 4, 4, -6, -6, 1, 1, 1}, frequencySort(new int[]{-1, 1, -6, 4, 5, -6, 1, 4, 1}));
        Random r = new Random(9);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), -4, 4);
            int[] want = frequencySortBrute(a);
            same("comparator", want, frequencySortComparator(a));
            same("buckets " + Arrays.toString(a), want, frequencySort(a));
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
