/*
 * ============================================================================
 *  HARD 02 : MAXIMUM SUBSEQUENCE SCORE                        LeetCode #2542
 *  https://leetcode.com/problems/maximum-subsequence-score/
 *  Stage 6 · Pattern 53 · Top K Elements
 *  Run:  java H02_MaxSubsequenceScore.java
 * ============================================================================
 *
 *  PROBLEM
 *    Pick k indices. score = (sum of nums1 at them) × (min of nums2 at them). Maximise.
 *      nums1 [1,3,3,2], nums2 [2,1,3,4], k 3 -> 12   (indices 0,2,3: (1+3+2) × min(2,3,4) = 12)
 *
 *  HOW TO THINK ABOUT IT
 *    Same shape as Hire K Workers: one attribute is a MIN (nums2), the other a SUM (nums1).
 *    Sort indices by nums2 DESCENDING. At position i, nums2[i] is the smallest so far ->
 *    if index i is in the group, it sets the min. Best partners: the k-1 largest nums1
 *    among earlier indices -> keep the k largest nums1 seen so far in a MIN heap with their
 *    sum.
 *        score candidate = nums2[i] × (sum of the k largest nums1 among the first i+1)
 *    (If i's nums1 gets evicted immediately, the candidate uses a min that's too small —
 *     it's only an underestimate, never wrong.)
 *
 *  APPROACH 1 · ALL k-SUBSETS                            Time O(C(n,k) · k)
 *  APPROACH 2 · SORT BY nums2 DESC + MIN HEAP (best)     Time O(n log n)  Space O(n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Try every k-subset."
 *    Sweep: "Sort by nums2 descending so each new element is the current minimum. Keep the k largest
 *            nums1 values in a min-heap with a running sum; whenever the heap has k values, the
 *            score with this element as the minimum is sum × nums2[i]."
 *
 *  EDGE CASES   k = 1 (max of nums1[i]·nums2[i]); k = n; use long (sum up to 1e10 × 1e5).
 * ============================================================================
 */

import java.util.*;

public class H02_MaxSubsequenceScore {

    static long brute(int[] a, int[] b, int k) {
        int n = a.length; long best = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != k) continue;
            long s = 0; int m = Integer.MAX_VALUE;
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) { s += a[i]; m = Math.min(m, b[i]); }
            best = Math.max(best, s * m);
        }
        return best;
    }

    static long maxScore(int[] nums1, int[] nums2, int k) {
        int n = nums1.length;
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> nums2[y] - nums2[x]);
        PriorityQueue<Integer> minA = new PriorityQueue<>();
        long sum = 0, best = 0;
        for (int i : idx) {
            minA.offer(nums1[i]); sum += nums1[i];
            if (minA.size() > k) sum -= minA.poll();
            if (minA.size() == k) best = Math.max(best, sum * nums2[i]);
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", 12L, maxScore(new int[]{1, 3, 3, 2}, new int[]{2, 1, 3, 4}, 3));
        check("example 2", 30L, maxScore(new int[]{4, 2, 3, 1, 1}, new int[]{7, 5, 10, 9, 6}, 1));
        Random r = new Random(155);
        for (int t = 0; t < 300; t++) {
            int n = 1 + r.nextInt(12), k = 1 + r.nextInt(n);
            int[] a = randArray(r, n, 0, 30), b = randArray(r, n, 0, 30);
            same("random", brute(a, b, k), maxScore(a, b, k));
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
