/*
 * ============================================================================
 *  MEDIUM 02 : MINIMUM SIZE SUBARRAY SUM                      LeetCode #209
 *  https://leetcode.com/problems/minimum-size-subarray-sum/
 *  Stage 1 · Pattern 10 · Sliding Window — Variable Size
 *  Run:  java M02_MinSizeSubarraySum.java
 * ============================================================================
 *
 *  PROBLEM
 *    Positive integers. Return the length of the SHORTEST subarray with
 *    sum >= target, or 0 if none.
 *      target 7, [2,3,1,2,4,3] -> 2   ([4,3])
 *
 *  HOW TO THINK ABOUT IT
 *    All numbers are positive, so a bigger window has a bigger sum (monotone).
 *    Expand R until the sum is big enough, then shrink L as long as it STAYS big
 *    enough, recording the length each time:
 *
 *      2 3 1 2 4 3         target 7
 *      [2 3 1 2] = 8 ≥ 7  len 4 → drop 2 → [3 1 2] = 6 < 7
 *      [3 1 2 4] = 10     len 4 → drop 3 → [1 2 4] = 7 len 3 → drop 1 → [2 4] = 6
 *      [2 4 3] = 9        len 3 → drop 2 → [4 3] = 7 len 2 ✓ → drop 4 → [3]
 *
 *  HOW TO APPROACH IT IN AN INTERVIEW
 *    1. Brute: every start, extend until sum >= target -> O(n^2).
 *    2. Prefix sums are increasing (positives) -> for each L binary search the
 *       first R with pre[R] - pre[L] >= target -> O(n log n).
 *    3. Shrinking window -> O(n). Say why it needs positive numbers.
 *
 *  APPROACH 1 · BRUTE FORCE — extend from each start      Time O(n^2)      Space O(1)
 *  APPROACH 2 · PREFIX SUMS + BINARY SEARCH               Time O(n log n)  Space O(n)
 *  APPROACH 3 · SHRINKING SLIDING WINDOW (best)           Time O(n)        Space O(1)
 *
 *  WHY THE OPTIMIZATION IS BETTER
 *    When [L, R] reaches the target, any window [L, R'] with R' > R is longer, so
 *    we never need it: move L forward. Each pointer moves at most n times.
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    Brute:  "From each start extend until the sum reaches target: O(n^2)."
 *    Binary: "Prefix sums are strictly increasing because values are positive, so for
 *             each start I binary search the earliest end: O(n log n)."
 *    Window: "Grow R; while the sum is at least target, record R−L+1 and shrink from the
 *             left. Positivity makes this valid. O(n), O(1)."
 *
 *  EDGE CASES   no valid subarray -> 0; a single element >= target -> 1.
 * ============================================================================
 */

import java.util.*;

public class M02_MinSizeSubarraySum {

    static int minSubArrayLenBrute(int target, int[] a) {
        int best = Integer.MAX_VALUE;
        for (int L = 0; L < a.length; L++) {
            int s = 0;
            for (int R = L; R < a.length; R++)
                if ((s += a[R]) >= target) { best = Math.min(best, R - L + 1); break; }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    static int minSubArrayLenBinary(int target, int[] a) {
        int n = a.length;
        int[] pre = new int[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        int best = Integer.MAX_VALUE;
        for (int L = 0; L < n; L++) {
            int need = pre[L] + target;                 // smallest R with pre[R] >= need
            int lo = L + 1, hi = n, R = -1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                if (pre[mid] >= need) { R = mid; hi = mid - 1; } else lo = mid + 1;
            }
            if (R != -1) best = Math.min(best, R - L);
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    static int minSubArrayLen(int target, int[] a) {
        int best = Integer.MAX_VALUE, sum = 0;
        for (int L = 0, R = 0; R < a.length; R++) {
            sum += a[R];
            while (sum >= target) {                     // shrink while still satisfied
                best = Math.min(best, R - L + 1);
                sum -= a[L++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    public static void main(String[] args) {
        check("7, [2,3,1,2,4,3]", 2, minSubArrayLen(7, new int[]{2, 3, 1, 2, 4, 3}));
        check("4, [1,4,4]", 1, minSubArrayLen(4, new int[]{1, 4, 4}));
        check("11, [1,1,1,1,1,1,1,1]", 0, minSubArrayLen(11, new int[]{1, 1, 1, 1, 1, 1, 1, 1}));
        Random r = new Random(4);
        for (int t = 0; t < 500; t++) {
            int[] a = randArray(r, 1 + r.nextInt(10), 1, 6);
            int target = 1 + r.nextInt(20);
            int want = minSubArrayLenBrute(target, a);
            same("binary", want, minSubArrayLenBinary(target, a));
            same("window " + Arrays.toString(a) + " t=" + target, want, minSubArrayLen(target, a));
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
