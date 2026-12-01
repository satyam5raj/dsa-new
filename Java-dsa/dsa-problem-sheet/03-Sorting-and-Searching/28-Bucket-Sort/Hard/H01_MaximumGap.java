/*
 * ============================================================================
 *  HARD 01 : MAXIMUM GAP  (bucket view)                       LeetCode #164
 *  https://leetcode.com/problems/maximum-gap/
 *  Stage 3 · Pattern 28 · Bucket Sort
 *  Run:  java H01_MaximumGap.java
 *  Full write-up (with radix sort): 27-Counting-Sort/Hard/H02_MaximumGap.java
 * ============================================================================
 *
 *  THE BUCKET ARGUMENT IN ONE PICTURE
 *    n values spread over [min, max] have n - 1 gaps averaging (max - min)/(n - 1).
 *    The LARGEST gap is at least that average. Make buckets exactly that wide:
 *
 *      min                                                    max
 *      |----bucket 0----|----bucket 1----|----bucket 2----|
 *        •  •                               •    •    •
 *      inside a bucket: difference < width <= answer   -> never the answer
 *      the answer is (min of a bucket) - (max of the previous NON-EMPTY bucket)
 *
 *    So each bucket only stores its min and max: O(n) time, no sorting.
 *
 *  APPROACH 1 · BRUTE FORCE — sort + scan                 Time O(n log n)
 *  APPROACH 2 · PIGEONHOLE BUCKETS (best)                 Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "The max gap is at least the average gap, so with buckets of the average width no pair
 *     inside a bucket can be the answer. I keep each bucket's min and max and compare each
 *     non-empty bucket's min with the previous non-empty bucket's max."
 * ============================================================================
 */

import java.util.*;

public class H01_MaximumGap {

    static int maximumGapSort(int[] nums) {
        if (nums.length < 2) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 0;
        for (int i = 1; i < a.length; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    static int maximumGap(int[] a) {
        int n = a.length;
        if (n < 2) return 0;
        int min = Arrays.stream(a).min().getAsInt(), max = Arrays.stream(a).max().getAsInt();
        if (min == max) return 0;
        int width = Math.max(1, (int) Math.ceil((double) (max - min) / (n - 1)));
        int buckets = (max - min) / width + 1;
        int[] bMin = new int[buckets], bMax = new int[buckets];
        Arrays.fill(bMin, Integer.MAX_VALUE);
        Arrays.fill(bMax, Integer.MIN_VALUE);
        for (int x : a) { int b = (x - min) / width; bMin[b] = Math.min(bMin[b], x); bMax[b] = Math.max(bMax[b], x); }
        int best = 0, prev = min;
        for (int b = 0; b < buckets; b++) {
            if (bMin[b] == Integer.MAX_VALUE) continue;
            best = Math.max(best, bMin[b] - prev);
            prev = bMax[b];
        }
        return best;
    }

    public static void main(String[] args) {
        check("[3,6,9,1]", 3, maximumGap(new int[]{3, 6, 9, 1}));
        check("[10]", 0, maximumGap(new int[]{10}));
        Random r = new Random(6);
        for (int t = 0; t < 400; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, t % 2 == 0 ? 30 : 1_000_000_000);
            same(Arrays.toString(a), maximumGapSort(a), maximumGap(a));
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
