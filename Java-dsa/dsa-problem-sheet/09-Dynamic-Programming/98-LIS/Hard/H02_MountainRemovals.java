/*
 * ============================================================================
 *  HARD 02 : MINIMUM NUMBER OF REMOVALS TO MAKE MOUNTAIN ARRAY   LeetCode #1671
 *  https://leetcode.com/problems/minimum-number-of-removals-to-make-mountain-array/
 *  Stage 9 · Pattern 98 · LIS
 *  Run:  java H02_MountainRemovals.java
 * ============================================================================
 *
 *  PROBLEM
 *    A mountain: length >= 3, strictly increasing up to a peak (not at either end), then strictly
 *    decreasing. Minimum removals to make nums a mountain (it is guaranteed possible). n <= 1000.
 *      [1,3,1] -> 0        [2,1,1,5,6,2,3,1] -> 3   (e.g. keep [1,5,6,3,1])
 *
 *  HOW TO THINK ABOUT IT
 *    Keep as many as possible = longest BITONIC subsequence. For each peak i:
 *        up[i]   = LIS ending at i (from the left)
 *        down[i] = LIS ending at i from the RIGHT (= longest decreasing starting at i)
 *        kept    = up[i] + down[i] − 1, valid only if up[i] >= 2 AND down[i] >= 2 (peak not at an end)
 *    Answer = n − max kept. Both arrays via patience sorting in O(n log n): the insertion position + 1
 *    is the LIS length ending at that element.
 *
 *  APPROACH 1 · FOR EACH PEAK, TWO O(n^2) LIS RUNS       Time O(n^3)
 *  APPROACH 2 · up[] AND down[] WITH O(n^2) DP           Time O(n^2)
 *  APPROACH 3 · up[] AND down[] WITH PATIENCE (best)     Time O(n log n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "A mountain is an increasing run into the peak plus a decreasing run out of it. For every index I
 *     know the longest increasing subsequence ending there from the left and from the right; the best
 *     mountain maximises their sum minus one, as long as both sides have at least one other element."
 *
 *  EDGE CASES   peaks at the ends are invalid (that's the >= 2 check); equal values can't be in a mountain twice in a row.
 * ============================================================================
 */

import java.util.*;

public class H02_MountainRemovals {

    static int cubic(int[] a) {
        int n = a.length, best = 0;
        for (int p = 1; p < n - 1; p++) {
            int[] up = new int[n]; int u = 0; for (int i = 0; i <= p; i++) { up[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) up[i] = Math.max(up[i], up[j] + 1); }
            u = up[p];
            int[] dn = new int[n]; for (int i = n - 1; i >= p; i--) { dn[i] = 1; for (int j = n - 1; j > i; j--) if (a[j] < a[i]) dn[i] = Math.max(dn[i], dn[j] + 1); }
            if (u >= 2 && dn[p] >= 2) best = Math.max(best, u + dn[p] - 1);
        }
        return n - best;
    }

    static int quadratic(int[] a) {
        int n = a.length; int[] up = new int[n], dn = new int[n];
        for (int i = 0; i < n; i++) { up[i] = 1; for (int j = 0; j < i; j++) if (a[j] < a[i]) up[i] = Math.max(up[i], up[j] + 1); }
        for (int i = n - 1; i >= 0; i--) { dn[i] = 1; for (int j = n - 1; j > i; j--) if (a[j] < a[i]) dn[i] = Math.max(dn[i], dn[j] + 1); }
        int best = 0; for (int i = 1; i < n - 1; i++) if (up[i] >= 2 && dn[i] >= 2) best = Math.max(best, up[i] + dn[i] - 1);
        return n - best;
    }

    static int minimumMountainRemovals(int[] nums) {
        int n = nums.length;
        int[] up = lisEnding(nums);
        int[] rev = new int[n]; for (int i = 0; i < n; i++) rev[i] = nums[n - 1 - i];
        int[] dnRev = lisEnding(rev);
        int best = 0;
        for (int i = 1; i < n - 1; i++) {
            int dn = dnRev[n - 1 - i];
            if (up[i] >= 2 && dn >= 2) best = Math.max(best, up[i] + dn - 1);
        }
        return n - best;
    }
    private static int[] lisEnding(int[] a) {                // out[i] = LIS length ending exactly at i
        int[] tails = new int[a.length], out = new int[a.length]; int len = 0;
        for (int i = 0; i < a.length; i++) {
            int lo = 0, hi = len; while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] < a[i]) lo = mid + 1; else hi = mid; }
            tails[lo] = a[i]; if (lo == len) len++;
            out[i] = lo + 1;
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", 0, minimumMountainRemovals(new int[]{1, 3, 1}));
        check("example 2", 3, minimumMountainRemovals(new int[]{2, 1, 1, 5, 6, 2, 3, 1}));
        Random r = new Random(476);
        for (int t = 0; t < 300; t++) {
            int n = 3 + r.nextInt(10); int[] a = randArray(r, n, 1, 8);
            a[0] = 0; a[n - 1] = 0; a[1 + r.nextInt(n - 2)] = 9;                 // guarantee a mountain exists
            int want = cubic(a);
            same("n^2", want, quadratic(a)); same("patience", want, minimumMountainRemovals(a));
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
