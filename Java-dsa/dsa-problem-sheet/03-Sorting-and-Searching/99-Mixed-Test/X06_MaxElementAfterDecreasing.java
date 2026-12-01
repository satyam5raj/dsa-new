/*
 * ============================================================================
 *  MIXED 06 : MAXIMUM ELEMENT AFTER DECREASING AND REARRANGING   LeetCode #1846
 *  https://leetcode.com/problems/maximum-element-after-decreasing-and-rearranging/
 *  Stage 3 · Mixed Test   ->  PATTERN: Counting sort with capping (+ greedy)
 *  Run:  java X06_MaxElementAfterDecreasing.java
 *  Full write-up: 27-Counting-Sort/Hard/H01_MaxElementAfterDecreasing.java
 * ============================================================================
 *
 *  SIGNAL YOU SHOULD SPOT
 *    "Rearrange freely" = only the multiset matters -> sort. The answer can't exceed n
 *    (we climb by at most 1 per element from 1), so values > n are equivalent to n ->
 *    counting sort over 1..n.
 *
 *      [100, 1, 1000]  capped: [3, 1, 3]  -> staircase 1, 2, 3 -> 3
 *
 *  APPROACH 1 · SORT + GREEDY STAIRCASE                   Time O(n log n)
 *  APPROACH 2 · CAPPED COUNTING + GREEDY (best)           Time O(n)  Space O(n)
 *
 *  HOW TO EXPLAIN IT IN THE INTERVIEW
 *    "After sorting, each element becomes min(itself, previous + 1), starting at 1. Since the
 *     result is at most n, I count values capped at n and replay that greedy over 1..n."
 * ============================================================================
 */

import java.util.*;

public class X06_MaxElementAfterDecreasing {

    static int maxSort(int[] arr) { int[] a = arr.clone(); Arrays.sort(a); int h = 0; for (int x : a) h = Math.min(x, h + 1); return h; }

    static int maximumElementAfterDecrementingAndRearranging(int[] arr) {
        int n = arr.length;
        int[] cnt = new int[n + 1];
        for (int x : arr) cnt[Math.min(x, n)]++;
        int h = 0;
        for (int v = 1; v <= n; v++) h = Math.min(v, h + cnt[v]);
        return h;
    }

    public static void main(String[] args) {
        check("[2,2,1,2,1]", 2, maximumElementAfterDecrementingAndRearranging(new int[]{2, 2, 1, 2, 1}));
        check("[100,1,1000]", 3, maximumElementAfterDecrementingAndRearranging(new int[]{100, 1, 1000}));
        Random r = new Random(6);
        for (int t = 0; t < 300; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 1, 20);
            same(Arrays.toString(a), maxSort(a), maximumElementAfterDecrementingAndRearranging(a));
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
