/*
 * ============================================================================
 *  MEDIUM 01 : MEET IN THE MIDDLE                             CSES 1628
 *  https://cses.fi/problemset/task/1628
 *  Stage 10 · Pattern 122 · Meet in the Middle
 *  Run:  java M01_MeetInTheMiddle.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n <= 40 numbers (each <= 10^9) and a target x <= 10^9. Count subsets whose sum is exactly x.
 *      n 4, x 5, [1,2,3,2] -> 3   ({2,3}, {3,2}, {1,2,2} — the two 2s are different elements)
 *
 *  HOW TO THINK ABOUT IT
 *    Values are huge, so no DP over sums; n = 40 so 2^40 is too many. Split into halves of 20: list all 2^20
 *    subset sums of each half, sort the right list, and for each left sum a count right sums equal to x − a
 *    (two binary searches, or one two-pointer pass over both sorted lists).
 *
 *  APPROACH 1 · ALL 2^n SUBSETS                          Time O(2^n · n)
 *  APPROACH 2 · HALVES + SORT + COUNT (best)             Time O(2^(n/2) · n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Any subset is a left-half subset plus a right-half subset. With both halves' sums listed and the right
 *     side sorted, the number of partners for a left sum a is the number of right sums equal to x − a."
 *
 *  EDGE CASES   x = 0 counts the empty subset; sums exceed int -> long.
 * ============================================================================
 */

import java.util.*;

public class M01_MeetInTheMiddle {

    static long brute(long[] a, long x) { long c = 0; for (int m = 0; m < 1 << a.length; m++) { long s = 0; for (int i = 0; i < a.length; i++) if ((m >> i & 1) == 1) s += a[i]; if (s == x) c++; } return c; }

    static long[] sums(long[] a, int from, int to) {
        int len = to - from; long[] out = new long[1 << len];
        for (int m = 1; m < 1 << len; m++) { int low = Integer.numberOfTrailingZeros(m); out[m] = out[m & (m - 1)] + a[from + low]; }
        return out;
    }

    static long countSubsets(long[] a, long x) {
        int n = a.length, h = n / 2;
        long[] L = sums(a, 0, h), R = sums(a, h, n);
        Arrays.sort(R);
        long count = 0;
        for (long s : L) count += upper(R, x - s) - lower(R, x - s);
        return count;
    }
    private static int lower(long[] a, long v) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] < v) lo = m + 1; else hi = m; } return lo; }
    private static int upper(long[] a, long v) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] <= v) lo = m + 1; else hi = m; } return lo; }

    public static void main(String[] args) {
        check("CSES sample", 3L, countSubsets(new long[]{1, 2, 3, 2}, 5));       // {2,3}, {3,2'}, {1,2,2'}
        Random r = new Random(655);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(14); long[] a = new long[n]; for (int i = 0; i < n; i++) a[i] = 1 + r.nextInt(10); long x = r.nextInt(40); same("random", brute(a, x), countSubsets(a, x)); }
        long[] big = new long[40]; Random b = new Random(6); for (int i = 0; i < 40; i++) big[i] = 1 + b.nextInt(1_000_000_000);
        check("n = 40 (fast)", true, countSubsets(big, 5_000_000_000L) >= 0);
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
