/*
 * ============================================================================
 *  HARD 02 : NUMBER OF SUBARRAYS WITH GCD EQUAL TO K  (revisited with a sparse table)   LeetCode #2447
 *  https://leetcode.com/problems/number-of-subarrays-with-gcd-equal-to-k/
 *  Stage 10 · Pattern 119 · Sparse Table
 *  Run:  java H02_SubarraysGcdK.java
 *  Full write-up (O(n^2) early stop, distinct gcds per end): 10-Advanced-Algorithms/110-GCD-LCM-Number-Theory/Medium/M03_SubarraysGcdK.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    gcd is idempotent (gcd(x, x) = x) -> sparse table gives gcd(l..r) in O(1) (well, O(log V) for the gcd
 *    itself). For fixed l, gcd(l..r) is non-increasing in r (each new value divides the previous one), so the
 *    r's with gcd == k form a CONTIGUOUS block:
 *        r1 = first r with gcd(l..r) <= k,   r2 = first r with gcd(l..r) < k
 *    If gcd(l..r1) == k, every r in [r1, r2) has gcd exactly k; otherwise the gcd skipped over k.
 *      [9,3,1,2,6,3], k 3 -> 4      [4], k 7 -> 0
 *
 *  APPROACH 1 · O(n^2) WITH EARLY STOP                   Time O(n^2 log V)
 *  APPROACH 2 · SPARSE gcd TABLE + TWO BINARY SEARCHES PER START   Time O(n log n log V)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "From a fixed start the gcd only decreases, through divisors. So the ends with gcd exactly k are one
 *     contiguous block, which I locate with two binary searches over O(1) sparse-table gcd queries."
 * ============================================================================
 */

import java.util.*;

public class H02_SubarraysGcdK {

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static int brute(int[] a, int k) { int c = 0; for (int i = 0; i < a.length; i++) { int g = 0; for (int j = i; j < a.length; j++) { g = gcd(g, a[j]); if (g == k) c++; } } return c; }

    static int[][] st;
    static int g(int l, int r) { int j = 31 - Integer.numberOfLeadingZeros(r - l + 1); return gcd(st[j][l], st[j][r - (1 << j) + 1]); }
    static int firstAtMost(int l, int n, int bound, boolean strict) {          // first r >= l with gcd(l..r) <= bound (or < bound); n if none
        int lo = l, hi = n;
        while (lo < hi) { int mid = (lo + hi) >>> 1; int v = g(l, mid); if (strict ? v < bound : v <= bound) hi = mid; else lo = mid + 1; }
        return lo;
    }

    static long subarrayGCD(int[] nums, int k) {
        int n = nums.length, K = 32 - Integer.numberOfLeadingZeros(n); st = new int[K][]; st[0] = nums.clone();
        for (int j = 1; j < K; j++) { st[j] = new int[n - (1 << j) + 1]; for (int i = 0; i + (1 << j) <= n; i++) st[j][i] = gcd(st[j - 1][i], st[j - 1][i + (1 << (j - 1))]); }
        long count = 0;
        for (int l = 0; l < n; l++) {
            int r1 = firstAtMost(l, n, k, false);
            if (r1 == n || g(l, r1) != k) continue;                          // gcd jumps past k
            int r2 = firstAtMost(l, n, k, true);
            count += r2 - r1;
        }
        return count;
    }

    public static void main(String[] args) {
        check("example 1", 4L, subarrayGCD(new int[]{9, 3, 1, 2, 6, 3}, 3));
        check("example 2", 0L, subarrayGCD(new int[]{4}, 7));
        Random r = new Random(633);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 1 + r.nextInt(15), 1, 24); int k = 1 + r.nextInt(6); same("random", (long) brute(a, k), subarrayGCD(a, k)); }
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
