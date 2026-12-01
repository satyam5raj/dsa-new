/*
 * ============================================================================
 *  MEDIUM 02 : MAXIMUM LENGTH OF REPEATED SUBARRAY            LeetCode #718
 *  https://leetcode.com/problems/maximum-length-of-repeated-subarray/
 *  Stage 10 · Pattern 114 · Rabin-Karp
 *  Run:  java M02_MaxRepeatedSubarray.java
 * ============================================================================
 *
 *  PROBLEM
 *    Longest subarray (contiguous) appearing in both nums1 and nums2. Lengths <= 1000, values <= 100.
 *      [1,2,3,2,1],[3,2,1,4,7] -> 3 ([3,2,1])        [0,0,0,0,0],[0,0,0,0,0] -> 5
 *
 *  HOW TO THINK ABOUT IT
 *    DP: L[i][j] = length of the common run ENDING at nums1[i−1], nums2[j−1] = L[i−1][j−1] + 1 if equal, else 0.
 *    Rolling hash: if a common subarray of length L exists, one of length L − 1 does too (monotone) ->
 *    binary search L; for a given L put every window hash of nums1 in a set and look up nums2's windows.
 *    Use two moduli to make collisions negligible.
 *
 *  APPROACH 1 · COMPARE ALL PAIRS OF STARTS              Time O(n · m · min)
 *  APPROACH 2 · DP ON COMMON RUN ENDING AT (i, j)        Time O(n · m)  Space O(m)
 *  APPROACH 3 · BINARY SEARCH + ROLLING HASH (best asymptotically)   Time O((n + m) log min)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "The DP is like LCS but resets to 0 on a mismatch, because subarrays must be contiguous. For larger
 *     inputs: the answer length is monotone, so binary-search it and test a length by hashing all windows
 *     of one array into a set and probing with the other."
 *
 *  EDGE CASES   no common value -> 0.
 * ============================================================================
 */

import java.util.*;

public class M02_MaxRepeatedSubarray {

    static int brute(int[] a, int[] b) { int best = 0; for (int i = 0; i < a.length; i++) for (int j = 0; j < b.length; j++) { int k = 0; while (i + k < a.length && j + k < b.length && a[i + k] == b[j + k]) k++; best = Math.max(best, k); } return best; }

    static int dp(int[] a, int[] b) {
        int m = b.length, best = 0; int[] L = new int[m + 1];
        for (int i = 1; i <= a.length; i++) for (int j = m; j >= 1; j--) { L[j] = a[i - 1] == b[j - 1] ? L[j - 1] + 1 : 0; best = Math.max(best, L[j]); }
        return best;
    }

    static final long M1 = 1_000_000_007L, M2 = 998_244_353L, B = 113;

    static int findLength(int[] nums1, int[] nums2) {
        int lo = 0, hi = Math.min(nums1.length, nums2.length);
        while (lo < hi) { int mid = (lo + hi + 1) / 2; if (common(nums1, nums2, mid)) lo = mid; else hi = mid - 1; }
        return lo;
    }
    private static boolean common(int[] a, int[] b, int L) {
        Set<Long> seen = new HashSet<>(windows(a, L)); for (long h : windows(b, L)) if (seen.contains(h)) return true; return false;
    }
    private static List<Long> windows(int[] a, int L) {
        List<Long> out = new ArrayList<>(); long h1 = 0, h2 = 0, p1 = 1, p2 = 1;
        for (int i = 0; i < L; i++) { p1 = p1 * B % M1; p2 = p2 * B % M2; }                 // B^L
        for (int i = 0; i < a.length; i++) {
            h1 = (h1 * B + a[i] + 1) % M1; h2 = (h2 * B + a[i] + 1) % M2;
            if (i >= L) { h1 = ((h1 - (a[i - L] + 1) * p1) % M1 + M1) % M1; h2 = ((h2 - (a[i - L] + 1) * p2) % M2 + M2) % M2; }
            if (i >= L - 1) out.add(h1 * M2 + h2);
        }
        return out;
    }

    public static void main(String[] args) {
        check("example 1", 3, findLength(new int[]{1, 2, 3, 2, 1}, new int[]{3, 2, 1, 4, 7}));
        check("example 2", 5, findLength(new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}));
        Random r = new Random(599);
        for (int t = 0; t < 300; t++) { int[] a = randArray(r, 1 + r.nextInt(12), 0, 2), b = randArray(r, 1 + r.nextInt(12), 0, 2); int want = brute(a, b); same("dp", want, dp(a, b)); same("hash", want, findLength(a, b)); }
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
