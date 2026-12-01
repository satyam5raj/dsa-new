/*
 * ============================================================================
 *  HARD 02 : SPLIT ARRAY WITH SAME AVERAGE  (revisited as meet in the middle)   LeetCode #805
 *  https://leetcode.com/problems/split-array-with-same-average/
 *  Stage 10 · Pattern 122 · Meet in the Middle
 *  Run:  java H02_SplitArraySameAverage.java
 *  Full write-up (brute, reachable sums per size): 09-Dynamic-Programming/96-Subset-Sum/Hard/H02_SplitArraySameAverage.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Shift every value: b[i] = n · nums[i] − S. A subset A has the overall average iff Σ_{A} b == 0. So we need
 *    a NON-EMPTY PROPER subset with b-sum 0 — n <= 30 -> meet in the middle:
 *      - a non-empty left subset with sum 0, or a non-empty right subset with sum 0, or
 *      - a non-empty left sum s and a non-empty right sum −s, as long as they are not BOTH the full halves
 *        (that would be the whole array, leaving the other side empty). So for each left sum remember
 *        whether some NON-full left subset achieves it; a full right subset may only pair with such a sum.
 *      [1,2,3,4,5,6,7,8] -> true      [3,1] -> false
 *
 *  APPROACH 1 · ALL SUBSETS                              Time O(2^n · n)
 *  APPROACH 2 · SHIFT BY THE MEAN + ZERO-SUM MITM        Time O(2^(n/2) · n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Subtracting the mean (scaled by n to stay integer) turns 'same average' into 'subset sums to zero'.
 *     That's a classic MITM: store the left half's non-empty sums, look for the negation among the right
 *     half's sums, being careful not to pick the whole array."
 * ============================================================================
 */

import java.util.*;

public class H02_SplitArraySameAverage {

    static boolean brute(int[] a) {
        int n = a.length; long S = 0; for (int x : a) S += x;
        for (int m = 1; m < (1 << n) - 1; m++) { long s = 0; int k = Integer.bitCount(m); for (int i = 0; i < n; i++) if ((m >> i & 1) == 1) s += a[i]; if (s * n == S * k) return true; }
        return false;
    }

    static boolean splitArraySameAverage(int[] nums) {
        int n = nums.length; if (n < 2) return false;
        long S = 0; for (int x : nums) S += x;
        long[] b = new long[n]; for (int i = 0; i < n; i++) b[i] = (long) nums[i] * n - S;
        int h = n / 2;
        // left: all NON-EMPTY subset sums, remembering whether a sum is achievable by a non-full left subset
        Map<Long, Boolean> leftSums = new HashMap<>();                    // sum -> can it come from a PROPER (non-full) left subset?
        int fullL = (1 << h) - 1;
        for (int m = 1; m <= fullL; m++) {
            long s = 0; for (int i = 0; i < h; i++) if ((m >> i & 1) == 1) s += b[i];
            if (s == 0) return true;                                       // a left-only subset already works (proper since right is non-empty)
            leftSums.merge(s, m != fullL, Boolean::logicalOr);
        }
        int rn = n - h, fullR = (1 << rn) - 1;
        for (int m = 1; m <= fullR; m++) {
            long s = 0; for (int i = 0; i < rn; i++) if ((m >> i & 1) == 1) s += b[h + i];
            if (s == 0) return true;                                       // right-only subset: proper, since the left half is non-empty
            Boolean proper = leftSums.get(-s);
            if (proper != null && (m != fullR || proper)) return true;     // combined, but not the entire array
        }
        return false;
    }

    public static void main(String[] args) {
        check("example 1", true, splitArraySameAverage(new int[]{1, 2, 3, 4, 5, 6, 7, 8}));
        check("example 2", false, splitArraySameAverage(new int[]{3, 1}));
        Random r = new Random(658);
        for (int t = 0; t < 500; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 20); same("random", brute(a), splitArraySameAverage(a)); }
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
