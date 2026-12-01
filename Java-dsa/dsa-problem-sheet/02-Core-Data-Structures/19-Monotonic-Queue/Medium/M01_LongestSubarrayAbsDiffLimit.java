/*
 * ============================================================================
 *  MEDIUM 01 : LONGEST CONTINUOUS SUBARRAY WITH ABSOLUTE DIFF <= LIMIT   LC #1438
 *  https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/
 *  Stage 2 · Pattern 19 · Monotonic Queue
 *  Run:  java M01_LongestSubarrayAbsDiffLimit.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest subarray where |a - b| <= limit for every pair, i.e. max - min <= limit.
 *      [8,2,4,7], limit 4 -> 2       [10,1,2,4,7,2], limit 5 -> 4  ([2,4,7,2])
 *
 *  HOW TO THINK ABOUT IT
 *    Variable sliding window (pattern 10): validity = max - min <= limit, which is
 *    monotone (shrinking can only help). The missing piece: the window's max AND
 *    min, updated as both ends move -> two monotonic deques:
 *      maxDq: decreasing (front = max)     minDq: increasing (front = min)
 *
 *      [10 1 2 4 7 2], limit 5
 *      R=4 window [1 2 4 7]: max 7, min 1 -> 6 > 5 -> drop 1 (L=2)  [2 4 7] ok
 *      R=5 add 2: [2 4 7 2] max 7 min 2 -> length 4 ✓
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start, extend while tracking max and min -> O(n^2).
 *    2. Sliding window + TreeMap (value -> count) for max/min -> O(n log n).
 *    3. Sliding window + two monotonic deques -> O(n).
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)      Space O(1)
 *  APPROACH 2 · WINDOW + TREEMAP                          Time O(n log n)  Space O(n)
 *  APPROACH 3 · WINDOW + MAX & MIN DEQUES (best)          Time O(n)        Space O(n)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    The TreeMap keeps every value sorted; we only ever need the two extremes, and
 *    the deques maintain exactly those in amortized O(1).
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "From each start extend while max − min stays within the limit: O(n^2)."
 *    TreeMap:"A sliding window whose values sit in a TreeMap; firstKey and lastKey give min
 *             and max. Shrink while the gap is too big. O(n log n)."
 *    Deques: "Same window, but a decreasing deque for the max and an increasing one for the
 *             min. When L passes the front index of a deque, pop it. O(n)."
 *
 *  EDGE CASES   limit 0 (equal runs only); all equal; single element.
 * ============================================================================
 */

import java.util.*;

public class M01_LongestSubarrayAbsDiffLimit {

    static int longestBrute(int[] a, int limit) {
        int best = 0;
        for (int L = 0; L < a.length; L++) {
            int mx = a[L], mn = a[L];
            for (int R = L; R < a.length; R++) {
                mx = Math.max(mx, a[R]); mn = Math.min(mn, a[R]);
                if (mx - mn > limit) break;
                best = Math.max(best, R - L + 1);
            }
        }
        return best;
    }

    static int longestTreeMap(int[] a, int limit) {
        TreeMap<Integer, Integer> w = new TreeMap<>();
        int best = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            w.merge(a[R], 1, Integer::sum);
            while (w.lastKey() - w.firstKey() > limit) if (w.merge(a[L], -1, Integer::sum) == 0) w.remove(a[L++]); else L++;
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    static int longestSubarray(int[] a, int limit) {
        Deque<Integer> maxDq = new ArrayDeque<>(), minDq = new ArrayDeque<>();   // indexes
        int best = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            while (!maxDq.isEmpty() && a[maxDq.peekLast()] <= a[R]) maxDq.pollLast();
            while (!minDq.isEmpty() && a[minDq.peekLast()] >= a[R]) minDq.pollLast();
            maxDq.offerLast(R); minDq.offerLast(R);
            while (a[maxDq.peekFirst()] - a[minDq.peekFirst()] > limit) {   // shrink from the left
                L++;
                if (maxDq.peekFirst() < L) maxDq.pollFirst();
                if (minDq.peekFirst() < L) minDq.pollFirst();
            }
            best = Math.max(best, R - L + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        check("[8,2,4,7] limit 4", 2, longestSubarray(new int[]{8, 2, 4, 7}, 4));
        check("[10,1,2,4,7,2] limit 5", 4, longestSubarray(new int[]{10, 1, 2, 4, 7, 2}, 5));
        check("[4,2,2,2,4,4,2,2] limit 0", 3, longestSubarray(new int[]{4, 2, 2, 2, 4, 4, 2, 2}, 0));
        Random r = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(12), 0, 9);
            int limit = r.nextInt(6);
            int want = longestBrute(a, limit);
            same("treemap", want, longestTreeMap(a, limit));
            same("deques " + Arrays.toString(a) + " limit=" + limit, want, longestSubarray(a, limit));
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
