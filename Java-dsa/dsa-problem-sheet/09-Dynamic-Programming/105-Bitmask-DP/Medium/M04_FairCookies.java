/*
 * ============================================================================
 *  MEDIUM 04 : FAIR DISTRIBUTION OF COOKIES  (revisited as bitmask DP)   LeetCode #2305
 *  https://leetcode.com/problems/fair-distribution-of-cookies/
 *  Stage 9 · Pattern 105 · Bitmask DP
 *  Run:  java M04_FairCookies.java
 *  Full write-up (backtracking with pruning): 04-Recursion-and-Backtracking/39-Pruning/Medium/M03_FairDistributionOfCookies.java
 * ============================================================================
 *
 *  WHY IT'S IN THIS PATTERN
 *    Give every bag (n <= 8) to one of k children; minimise the maximum total a child gets.
 *    Bitmask DP with SUBMASK enumeration:
 *        sum[mask] = cookies in mask
 *        dp[c][mask] = best "max total" when the first c children share exactly the bags in mask
 *                    = min over submasks s of mask of max(dp[c−1][mask ^ s], sum[s])
 *    Iterating all submasks of all masks costs O(3^n) per child.
 *      [8,15,10,20,8], k 2 -> 31      [6,1,3,2,2,4,1,2], k 3 -> 7
 *
 *  APPROACH 1 · ALL k^n ASSIGNMENTS                      Time O(k^n · n)
 *  APPROACH 2 · dp[child][mask] OVER SUBMASKS            Time O(k · 3^n)
 *
 *  HOW TO EXPLAIN IN THE INTERVIEW
 *    "Child c takes some subset s of the remaining bags; the rest is a smaller instance with c−1 children.
 *     Enumerating submasks with s = (s − 1) & mask visits each (mask, s) pair once — 3^n overall."
 * ============================================================================
 */

import java.util.*;

public class M04_FairCookies {

    static int brute(int[] c, int k, int i, int[] tot) {
        if (i == c.length) { int m = 0; for (int x : tot) m = Math.max(m, x); return m; }
        int best = Integer.MAX_VALUE;
        for (int j = 0; j < k; j++) { tot[j] += c[i]; best = Math.min(best, brute(c, k, i + 1, tot)); tot[j] -= c[i]; }
        return best;
    }

    static int distributeCookies(int[] cookies, int k) {
        int n = cookies.length, full = (1 << n) - 1;
        int[] sum = new int[1 << n];
        for (int m = 1; m <= full; m++) sum[m] = sum[m & (m - 1)] + cookies[Integer.numberOfTrailingZeros(m)];
        int[] dp = sum.clone();                                            // one child takes everything in mask
        for (int c = 2; c <= k; c++) {
            int[] nd = new int[1 << n];
            for (int mask = 0; mask <= full; mask++) {
                int best = dp[mask];                                       // child c takes nothing
                for (int s = mask; s > 0; s = (s - 1) & mask) best = Math.min(best, Math.max(dp[mask ^ s], sum[s]));
                nd[mask] = best;
            }
            dp = nd;
        }
        return dp[full];
    }

    public static void main(String[] args) {
        check("example 1", 31, distributeCookies(new int[]{8, 15, 10, 20, 8}, 2));
        check("example 2", 7, distributeCookies(new int[]{6, 1, 3, 2, 2, 4, 1, 2}, 3));
        Random r = new Random(525);
        for (int t = 0; t < 200; t++) { int[] c = randArray(r, 2 + r.nextInt(6), 1, 20); int k = 2 + r.nextInt(c.length - 1); same("random", brute(c, k, 0, new int[k]), distributeCookies(c, k)); }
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
