/*
 * ============================================================================
 *  MIXED 10 : COUNT SUBARRAYS WITH SCORE LESS THAN K          LeetCode #2302
 *  https://leetcode.com/problems/count-subarrays-with-score-less-than-k/
 *  Stage 1 · Mixed Test   ->  PATTERN: Variable Sliding Window (counting)
 *  Run:  java X10_CountSubarraysScoreLessThanK.java
 * ============================================================================
 *
 *  PROBLEM
 *    score(subarray) = sum × length. Count non-empty subarrays with score < k.
 *    nums[i] >= 1, k up to 10^15 (long!).
 *      [2,1,4,3,5], k=10 -> 6
 *
 *  SIGNAL YOU SHOULD SPOT
 *    Positive numbers: making a window bigger increases both sum and length, so
 *    the score is monotone -> sliding window. "Count subarrays" -> add R-L+1 for
 *    every R (all windows ending at R that start at L or later are valid).
 *
 *  HOW TO THINK ABOUT IT
 *      2 1 4 3 5   k=10
 *      R=0 [2] 2·1=2  ✓ +1
 *      R=1 [2 1] 3·2=6 ✓ +2
 *      R=2 [2 1 4] 7·3=21 ✗ → [1 4] 5·2=10 ✗ → [4] 4 ✓ +1
 *      R=3 [4 3] 14 ✗ → [3] 3 ✓ +1
 *      R=4 [3 5] 16 ✗ → [5] 5 ✓ +1           total 6
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: all subarrays with running sums -> O(n^2).
 *    2. Shrinking window; count R - L + 1 per R -> O(n). Long arithmetic.
 *
 *  APPROACH 1 · BRUTE FORCE — all subarrays               Time O(n^2)  Space O(1)
 *  APPROACH 2 · SLIDING WINDOW COUNT (best)               Time O(n)    Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute: "Every start, extend while the score is below k (it only grows): O(n^2)."
 *    Best:  "Because values are positive, if a window's score is too big, any bigger
 *            window is too. For each right end I shrink from the left until the score is
 *            below k; then every window [L..R], [L+1..R], …, [R..R] is valid: add R−L+1.
 *            O(n), with long for sum × length."
 *
 *  EDGE CASES   k = 1 -> 0 (every score >= 1); huge k -> n(n+1)/2.
 * ============================================================================
 */

import java.util.*;

public class X10_CountSubarraysScoreLessThanK {

    static long countSubarraysBrute(int[] a, long k) {
        long cnt = 0;
        for (int l = 0; l < a.length; l++) {
            long s = 0;
            for (int r = l; r < a.length; r++) {
                s += a[r];
                if (s * (r - l + 1) < k) cnt++; else break;   // score only grows
            }
        }
        return cnt;
    }

    static long countSubarrays(int[] a, long k) {
        long sum = 0, cnt = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            sum += a[R];
            while (sum * (R - L + 1) >= k) sum -= a[L++];   // shrink until valid (may become empty)
            cnt += R - L + 1;
        }
        return cnt;
    }

    public static void main(String[] args) {
        check("[2,1,4,3,5] k=10", 6L, countSubarrays(new int[]{2, 1, 4, 3, 5}, 10));
        check("[1,1,1] k=5", 5L, countSubarrays(new int[]{1, 1, 1}, 5));
        check("k=1", 0L, countSubarrays(new int[]{1, 2}, 1));
        Random r = new Random(10);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            long k = 1 + r.nextInt(60);
            same(Arrays.toString(a) + " k=" + k, countSubarraysBrute(a, k), countSubarrays(a, k));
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
