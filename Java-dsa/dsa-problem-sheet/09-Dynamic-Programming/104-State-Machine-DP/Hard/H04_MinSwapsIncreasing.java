/*
 * ============================================================================
 *  HARD 04 : MINIMUM SWAPS TO MAKE SEQUENCES INCREASING       LeetCode #801
 *  https://leetcode.com/problems/minimum-swaps-to-make-sequences-increasing/
 *  Stage 9 · Pattern 104 · State Machine DP
 *  Run:  java H04_MinSwapsIncreasing.java
 * ============================================================================
 *
 *  PROBLEM
 *    Two equal-length arrays; an operation swaps nums1[i] and nums2[i] (same index). Minimum operations
 *    to make BOTH strictly increasing (always possible for the given input).
 *      [1,3,5,4],[1,2,3,7] -> 1 (swap index 3)        [0,3,5,8,9],[2,1,4,6,9] -> 1
 *
 *  HOW TO THINK ABOUT IT
 *    Two states per index: keep[i] = min swaps for prefix 0..i with i NOT swapped; swap[i] = with i swapped.
 *      If a[i−1] < a[i] && b[i−1] < b[i]  (order already fine):
 *          keep[i] <- keep[i−1]           swap[i] <- swap[i−1] + 1      (same choice at i−1 and i)
 *      If a[i−1] < b[i] && b[i−1] < a[i]  (crossed order fine):
 *          keep[i] <- swap[i−1]           swap[i] <- keep[i−1] + 1      (opposite choices)
 *    Both conditions can hold — take the min over all that apply.
 *
 *  APPROACH 1 · TRY ALL 2^n SWAP SETS                    Time O(2^n · n)
 *  APPROACH 2 · keep/swap STATE MACHINE (best)           Time O(n)  Space O(1)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Whether index i is swapped only interacts with whether i−1 was swapped. So I carry two numbers —
 *     the cost with i kept and with i swapped — and allow the transitions whose orderings are valid."
 *
 *  EDGE CASES   n = 1 -> 0.
 * ============================================================================
 */

import java.util.*;

public class H04_MinSwapsIncreasing {

    static int brute(int[] a, int[] b) {
        int n = a.length, best = Integer.MAX_VALUE;
        for (int m = 0; m < 1 << n; m++) {
            boolean ok = true;
            for (int i = 1; i < n && ok; i++) {
                int x0 = (m >> (i - 1) & 1) == 1 ? b[i - 1] : a[i - 1], y0 = (m >> (i - 1) & 1) == 1 ? a[i - 1] : b[i - 1];
                int x1 = (m >> i & 1) == 1 ? b[i] : a[i], y1 = (m >> i & 1) == 1 ? a[i] : b[i];
                if (x0 >= x1 || y0 >= y1) ok = false;
            }
            if (ok) best = Math.min(best, Integer.bitCount(m));
        }
        return best;
    }

    static int minSwap(int[] nums1, int[] nums2) {
        int keep = 0, swap = 1;
        for (int i = 1; i < nums1.length; i++) {
            int nk = Integer.MAX_VALUE, ns = Integer.MAX_VALUE;
            if (nums1[i - 1] < nums1[i] && nums2[i - 1] < nums2[i]) { nk = Math.min(nk, keep); ns = Math.min(ns, swap + 1); }
            if (nums1[i - 1] < nums2[i] && nums2[i - 1] < nums1[i]) { nk = Math.min(nk, swap); ns = Math.min(ns, keep + 1); }
            keep = nk; swap = ns;
        }
        return Math.min(keep, swap);
    }

    public static void main(String[] args) {
        check("example 1", 1, minSwap(new int[]{1, 3, 5, 4}, new int[]{1, 2, 3, 7}));
        check("example 2", 1, minSwap(new int[]{0, 3, 5, 8, 9}, new int[]{2, 1, 4, 6, 9}));
        Random r = new Random(522);
        for (int t = 0; t < 400; t++) {
            int n = 1 + r.nextInt(10); int[] a = new int[n], b = new int[n]; int x = 0, y = 0;
            for (int i = 0; i < n; i++) { x += 1 + r.nextInt(3); y += 1 + r.nextInt(3); a[i] = x; b[i] = y; if (r.nextBoolean()) { int tmp = a[i]; a[i] = b[i]; b[i] = tmp; } }
            same("random", brute(a, b), minSwap(a, b));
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
