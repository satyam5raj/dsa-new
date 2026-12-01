/*
 * ============================================================================
 *  MIXED 10 : COUNT SUBARRAYS WITH FIXED BOUNDS               LeetCode #2444
 *  https://leetcode.com/problems/count-subarrays-with-fixed-bounds/
 *  Stage 2 · Mixed Test   ->  PATTERN: Sliding window with last-seen indexes
 *  Run:  java X10_CountSubarraysFixedBounds.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count subarrays whose minimum is exactly minK and maximum is exactly maxK.
 *      [1,3,5,2,7,5], minK 1, maxK 5 -> 2   ([1,3,5] and [1,3,5,2])
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Counting subarrays with a property that depends on min and max. Any value
 *    outside [minK, maxK] breaks every subarray through it, so it splits the array.
 *    For each right end, the valid starts form a contiguous range -> count in O(1).
 *
 *  HOW TO THINK ABOUT IT
 *    For each index j track:
 *      bad    = last index with a value outside [minK, maxK]
 *      lastMin = last index holding minK,   lastMax = last index holding maxK
 *    Subarrays ending at j are valid when they start after `bad` and at or before
 *    BOTH lastMin and lastMax:  count += max(0, min(lastMin, lastMax) - bad).
 *
 *      [1 3 5 2 7 5]   minK 1 maxK 5
 *      j=2: lastMin 0, lastMax 2, bad -1 -> min(0,2) - (-1) = 1
 *      j=3: same indexes -> +1
 *      j=4: 7 is bad -> bad = 4 -> +0;   j=5: lastMin 0 < bad -> +0     total 2
 *
 *  APPROACH 1 · BRUTE FORCE — every start, extend tracking min/max   Time O(n^2)  Space O(1)
 *  APPROACH 2 · ONE PASS WITH THREE LAST INDEXES (best)              Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "For each start, extend while values stay in range, counting when min == minK
 *            and max == maxK: O(n^2)."
 *    Best:  "For each end j, a valid start must be after the last out-of-range index and no
 *            later than the last occurrences of both minK and maxK. So I add
 *            max(0, min(lastMin, lastMax) − bad). One pass, O(1) space, long for the count."
 *
 *  EDGE CASES   minK == maxK; no valid subarray; whole array valid (long count).
 * ============================================================================
 */

import java.util.*;

public class X10_CountSubarraysFixedBounds {

    static long countBrute(int[] a, int minK, int maxK) {
        long cnt = 0;
        for (int i = 0; i < a.length; i++) {
            int mn = Integer.MAX_VALUE, mx = Integer.MIN_VALUE;
            for (int j = i; j < a.length; j++) {
                mn = Math.min(mn, a[j]); mx = Math.max(mx, a[j]);
                if (mn < minK || mx > maxK) break;
                if (mn == minK && mx == maxK) cnt++;
            }
        }
        return cnt;
    }

    static long countSubarrays(int[] a, int minK, int maxK) {
        long cnt = 0;
        int bad = -1, lastMin = -1, lastMax = -1;
        for (int j = 0; j < a.length; j++) {
            if (a[j] < minK || a[j] > maxK) bad = j;
            if (a[j] == minK) lastMin = j;
            if (a[j] == maxK) lastMax = j;
            cnt += Math.max(0, Math.min(lastMin, lastMax) - bad);
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("[1,3,5,2,7,5] 1..5", 2L, countSubarrays(new int[]{1, 3, 5, 2, 7, 5}, 1, 5));
        check("[1,1,1,1] 1..1", 10L, countSubarrays(new int[]{1, 1, 1, 1}, 1, 1));
        Random r = new Random(10);
        for (int t = 0; t < 600; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            int lo = 1 + r.nextInt(4), hi = lo + r.nextInt(3);
            same(Arrays.toString(a) + " " + lo + ".." + hi, countBrute(a, lo, hi), countSubarrays(a, lo, hi));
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
