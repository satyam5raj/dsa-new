/*
 * ============================================================================
 *  EASY 03 : MAXIMIZE SUM OF ARRAY AFTER K NEGATIONS          LeetCode #1005
 *  https://leetcode.com/problems/maximize-sum-of-array-after-k-negations/
 *  Stage 8 · Pattern 82 · Greedy Fundamentals
 *  Run:  java E03_MaxSumAfterKNegations.java
 * ============================================================================
 *
 *  PROBLEM
 *    Exactly k times: pick an index and negate nums[i] (the same index may be picked repeatedly).
 *    Maximum possible sum. Values in [-100, 100].
 *      [4,2,3], k 1 -> 5       [3,-1,0,2], k 3 -> 6       [2,-3,-1,5,-4], k 2 -> 13
 *
 *  HOW TO THINK ABOUT IT
 *    Each negation of a negative number gains 2·|x| — flip the most negative first (sorted order).
 *    After all negatives are flipped (or k runs out): leftover k even -> flip anything twice (no
 *    change); odd -> one flip must hurt, choose the smallest absolute value.
 *    Counting sort works because values are in [-100, 100].
 *
 *  APPROACH 1 · TRY EVERY SEQUENCE OF k INDICES (tiny)   Time O(n^k)
 *  APPROACH 2 · SORT + FLIP NEGATIVES + PARITY (best)    Time O(n log n)
 *  APPROACH 3 · COUNTING ARRAY OVER [-100, 100]          Time O(n + 201)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Flip negatives from the most negative upward; each flip gains the most. If flips remain and their
 *     count is odd, one flip has to cost something, so apply it to the smallest absolute value."
 *
 *  EDGE CASES   zero present (absorbs any odd leftover for free); k larger than n.
 * ============================================================================
 */

import java.util.*;

public class E03_MaxSumAfterKNegations {

    static int brute(int[] a, int k) {
        if (k == 0) { int s = 0; for (int x : a) s += x; return s; }
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++) { a[i] = -a[i]; best = Math.max(best, brute(a, k - 1)); a[i] = -a[i]; }
        return best;
    }

    static int largestSumAfterKNegations(int[] nums, int k) {
        int[] a = nums.clone(); Arrays.sort(a);
        for (int i = 0; i < a.length && k > 0 && a[i] < 0; i++, k--) a[i] = -a[i];
        int sum = 0, minAbs = Integer.MAX_VALUE;
        for (int x : a) { sum += x; minAbs = Math.min(minAbs, Math.abs(x)); }
        return k % 2 == 1 ? sum - 2 * minAbs : sum;
    }

    static int viaCounting(int[] nums, int k) {
        int[] cnt = new int[201];
        for (int x : nums) cnt[x + 100]++;
        for (int v = -100; v < 0 && k > 0; v++)
            while (cnt[v + 100] > 0 && k > 0) { cnt[v + 100]--; cnt[-v + 100]++; k--; }
        int sum = 0, minAbs = Integer.MAX_VALUE;
        for (int v = -100; v <= 100; v++) if (cnt[v + 100] > 0) { sum += v * cnt[v + 100]; minAbs = Math.min(minAbs, Math.abs(v)); }
        return k % 2 == 1 ? sum - 2 * minAbs : sum;
    }

    public static void main(String[] args) {
        check("example 1", 5, largestSumAfterKNegations(new int[]{4, 2, 3}, 1));
        check("example 2", 6, largestSumAfterKNegations(new int[]{3, -1, 0, 2}, 3));
        check("example 3", 13, largestSumAfterKNegations(new int[]{2, -3, -1, 5, -4}, 2));
        Random r = new Random(363);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(5), -10, 10); int k = 1 + r.nextInt(5);
            int want = brute(a.clone(), k);
            same("sort", want, largestSumAfterKNegations(a, k));
            same("counting", want, viaCounting(a, k));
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
