/*
 * ============================================================================
 *  EASY 02 : MINIMUM SUBSEQUENCE IN NON-INCREASING ORDER      LeetCode #1403
 *  https://leetcode.com/problems/minimum-subsequence-in-non-increasing-order/
 *  Stage 4 · Pattern 34 · Subsequences
 *  Run:  java E02_MinSubsequenceNonIncreasing.java
 * ============================================================================
 *
 *  PROBLEM
 *    Pick a subsequence whose sum is STRICTLY greater than the sum of the rest.
 *    Use the minimum number of elements; among those, the maximum total sum. Return
 *    it sorted non-increasing (the answer is unique). Values 1..100.
 *      [4,3,10,9,8] -> [10,9]      [4,4,7,6,7] -> [7,7,6]
 *
 *  HOW TO THINK ABOUT IT
 *    "Subsequence" here doesn't care about order (the output is re-sorted), so it's
 *    really a subset. To exceed the rest with the FEWEST elements, take the LARGEST
 *    elements first (greedy), until taken > total - taken.
 *
 *      sorted desc 10 9 8 4 3, total 34
 *      take 10 -> 10 vs 24 ✗;  take 9 -> 19 vs 15 ✓  -> [10, 9]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subsets, keep the valid one with the fewest elements, then the
 *       largest sum -> O(2^n · n).
 *    2. Sort descending + greedy -> O(n log n).
 *    3. Values <= 100 -> counting sort -> O(n + 100).
 *
 *  APPROACH 1 · BRUTE FORCE — all subsets                 Time O(2^n · n)
 *  APPROACH 2 · SORT DESC + GREEDY (best to explain)      Time O(n log n)
 *  APPROACH 3 · COUNTING SORT + GREEDY                    Time O(n + 100)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    Exchange argument: replacing any chosen element with a larger unchosen one keeps
 *    the size and only increases the sum, so the k largest elements are optimal.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Check every subset; prefer fewer elements, then a bigger sum."
 *    Greedy:"Sort descending and take elements until the taken sum exceeds the remaining sum;
 *            the largest elements reach the threshold with the fewest picks and the biggest sum."
 *
 *  EDGE CASES   one element; many equal values.
 * ============================================================================
 */

import java.util.*;

public class E02_MinSubsequenceNonIncreasing {

    static List<Integer> minSubsequenceBrute(int[] a) {
        int n = a.length, total = Arrays.stream(a).sum(), bestMask = -1;
        for (int mask = 1; mask < (1 << n); mask++) {
            int s = 0;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) s += a[i];
            if (s * 2 <= total) continue;
            if (bestMask < 0) { bestMask = mask; continue; }
            int bc = Integer.bitCount(mask), bb = Integer.bitCount(bestMask);
            int bs = 0;
            for (int i = 0; i < n; i++) if ((bestMask >> i & 1) == 1) bs += a[i];
            if (bc < bb || (bc == bb && s > bs)) bestMask = mask;
        }
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < n; i++) if ((bestMask >> i & 1) == 1) out.add(a[i]);
        out.sort(Collections.reverseOrder());
        return out;
    }

    static List<Integer> minSubsequence(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int total = Arrays.stream(a).sum(), taken = 0;
        List<Integer> out = new ArrayList<>();
        for (int i = a.length - 1; i >= 0 && taken * 2 <= total; i--) { taken += a[i]; out.add(a[i]); }
        return out;
    }

    static List<Integer> minSubsequenceCount(int[] nums) {
        int[] cnt = new int[101];
        int total = 0;
        for (int x : nums) { cnt[x]++; total += x; }
        List<Integer> out = new ArrayList<>();
        int taken = 0;
        for (int v = 100; v >= 1 && taken * 2 <= total; v--)
            while (cnt[v]-- > 0 && taken * 2 <= total) { taken += v; out.add(v); }
        return out;
    }

    public static void main(String[] args) {
        check("[4,3,10,9,8]", List.of(10, 9), minSubsequence(new int[]{4, 3, 10, 9, 8}));
        check("[4,4,7,6,7]", List.of(7, 7, 6), minSubsequence(new int[]{4, 4, 7, 6, 7}));
        Random r = new Random(2);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 20);
            List<Integer> want = minSubsequenceBrute(a);
            same("greedy " + Arrays.toString(a), want, minSubsequence(a));
            same("counting", want, minSubsequenceCount(a));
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
