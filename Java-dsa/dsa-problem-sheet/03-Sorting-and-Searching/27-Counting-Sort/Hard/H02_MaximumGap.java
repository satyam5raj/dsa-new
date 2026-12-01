/*
 * ============================================================================
 *  HARD 02 : MAXIMUM GAP                                      LeetCode #164
 *  https://leetcode.com/problems/maximum-gap/
 *  Stage 3 · Pattern 27 · Counting Sort
 *  Run:  java H02_MaximumGap.java
 * ============================================================================
 *
 *  PROBLEM
 *    Return the maximum difference between successive elements in SORTED order, in
 *    linear time and space. Values up to 10^9 (too big for direct counting).
 *      [3,6,9,1] -> 3      [10] -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Option A — RADIX SORT: counting sort digit by digit (base 10 or 256). Each pass
 *    is a stable counting sort, d passes -> O(n · d), linear for fixed-width ints.
 *
 *    Option B — PIGEONHOLE BUCKETS: with n numbers between min and max, the maximum
 *    gap is at least ceil((max - min) / (n - 1)). Make buckets of that width: two
 *    numbers in the same bucket differ by less than the gap, so the answer is always
 *    BETWEEN buckets: (min of a bucket) - (max of the previous non-empty bucket).
 *
 *      [1, 3, 6, 9]  min 1 max 9 n 4  -> width ceil(8/3) = 3
 *      buckets [1,4) {1,3}  [4,7) {6}  [7,10) {9}
 *      gaps between buckets: 6 - 3 = 3, 9 - 6 = 3   -> 3
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Sort, scan neighbours -> O(n log n).
 *    2. Radix sort (LSD, base 256 -> 4 passes) -> O(n).
 *    3. Buckets with min/max only -> O(n), and explain the pigeonhole argument.
 *
 *  APPROACH 1 · BRUTE FORCE — sort + scan                 Time O(n log n)  Space O(1)*
 *  APPROACH 2 · RADIX SORT                                Time O(n · d)    Space O(n)
 *  APPROACH 3 · PIGEONHOLE BUCKETS (best)                 Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    We don't need the full sorted order: within a bucket the order is irrelevant
 *    because no inner gap can be the maximum.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Sort:  "Sort and take the max adjacent difference."
 *    Radix: "LSD radix sort processes 8 bits at a time with a stable counting sort; 4 passes
 *            sort 32-bit non-negative ints in linear time."
 *    Bucket:"The average gap (max−min)/(n−1) is a lower bound on the answer. With buckets
 *            that wide, the answer never lies inside a bucket, so I keep only each bucket's min
 *            and max and compare consecutive non-empty buckets. O(n)."
 *
 *  EDGE CASES   fewer than 2 elements -> 0; all equal -> 0; duplicates.
 * ============================================================================
 */

import java.util.*;

public class H02_MaximumGap {

    static int maximumGapSort(int[] nums) {
        if (nums.length < 2) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 0;
        for (int i = 1; i < a.length; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    static int maximumGapRadix(int[] nums) {
        if (nums.length < 2) return 0;
        int[] a = nums.clone(), buf = new int[a.length];
        for (int shift = 0; shift < 32; shift += 8) {           // 4 stable counting-sort passes
            int[] cnt = new int[257];
            for (int x : a) cnt[((x >>> shift) & 0xFF) + 1]++;
            for (int i = 1; i <= 256; i++) cnt[i] += cnt[i - 1];  // starting positions
            for (int x : a) buf[cnt[(x >>> shift) & 0xFF]++] = x;
            int[] t = a; a = buf; buf = t;
        }
        int best = 0;
        for (int i = 1; i < a.length; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    static int maximumGap(int[] a) {
        int n = a.length;
        if (n < 2) return 0;
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int x : a) { min = Math.min(min, x); max = Math.max(max, x); }
        if (min == max) return 0;
        int width = Math.max(1, (int) Math.ceil((double) (max - min) / (n - 1)));
        int buckets = (max - min) / width + 1;
        int[] bMin = new int[buckets], bMax = new int[buckets];
        Arrays.fill(bMin, Integer.MAX_VALUE);
        Arrays.fill(bMax, Integer.MIN_VALUE);
        for (int x : a) {
            int b = (x - min) / width;
            bMin[b] = Math.min(bMin[b], x);
            bMax[b] = Math.max(bMax[b], x);
        }
        int best = 0, prevMax = min;
        for (int b = 0; b < buckets; b++) {
            if (bMin[b] == Integer.MAX_VALUE) continue;          // empty bucket
            best = Math.max(best, bMin[b] - prevMax);            // gap across buckets
            prevMax = bMax[b];
        }
        return best;
    }

    public static void main(String[] args) {
        check("[3,6,9,1]", 3, maximumGap(new int[]{3, 6, 9, 1}));
        check("[10]", 0, maximumGap(new int[]{10}));
        check("[1,1,1,1]", 0, maximumGap(new int[]{1, 1, 1, 1}));
        check("[1,10000000]", 9999999, maximumGap(new int[]{1, 10000000}));
        Random r = new Random(8);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, t % 2 == 0 ? 30 : 1_000_000_000);
            int want = maximumGapSort(a);
            same("radix", want, maximumGapRadix(a));
            same("buckets " + Arrays.toString(a), want, maximumGap(a));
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
