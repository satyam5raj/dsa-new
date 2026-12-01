/*
 * ============================================================================
 *  MEDIUM 01 : CLOSEST PRIME NUMBERS IN RANGE                 LeetCode #2523
 *  https://leetcode.com/problems/closest-prime-numbers-in-range/
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java M01_ClosestPrimes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Primes p < q in [left, right] (right <= 10^6) with the smallest gap q − p (smallest p on ties), or
 *    [-1,-1] if fewer than two primes.
 *      10, 19 -> [11,13]      4, 6 -> [-1,-1]
 *
 *  HOW TO THINK ABOUT IT
 *    The closest pair is always two CONSECUTIVE primes. Sieve up to right, walk the primes in [left, right]
 *    comparing neighbours. Early exit at gap 2 (twin primes; nothing smaller except (2,3) which has gap 1).
 *
 *  APPROACH 1 · TRIAL DIVISION OF EACH NUMBER IN RANGE   Time O(range · sqrt right)
 *  APPROACH 2 · SIEVE + ADJACENT PRIMES (best)           Time O(right log log right)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Any non-adjacent pair has a prime between them that would make a closer pair, so I only compare
 *     neighbouring primes, found with a sieve."
 *
 *  EDGE CASES   left = 1; [2,3] has gap 1.
 * ============================================================================
 */

import java.util.*;

public class M01_ClosestPrimes {

    static boolean isPrime(int x) { if (x < 2) return false; for (int d = 2; (long) d * d <= x; d++) if (x % d == 0) return false; return true; }
    static int[] trial(int l, int r) {
        int[] best = {-1, -1}; int prev = -1;
        for (int x = l; x <= r; x++) if (isPrime(x)) { if (prev > 0 && (best[0] < 0 || x - prev < best[1] - best[0])) best = new int[]{prev, x}; prev = x; }
        return best;
    }

    static int[] closestPrimes(int left, int right) {
        boolean[] comp = new boolean[right + 1]; comp[0] = true; if (right >= 1) comp[1] = true;
        for (int p = 2; (long) p * p <= right; p++) if (!comp[p]) for (int q = p * p; q <= right; q += p) comp[q] = true;
        int[] best = {-1, -1}; int prev = -1;
        for (int x = Math.max(2, left); x <= right; x++) {
            if (comp[x]) continue;
            if (prev > 0 && (best[0] < 0 || x - prev < best[1] - best[0])) { best = new int[]{prev, x}; if (x - prev <= 2) break; }
            prev = x;
        }
        return best;
    }

    public static void main(String[] args) {
        check("example 1", "[11, 13]", Arrays.toString(closestPrimes(10, 19)));
        check("example 2", "[-1, -1]", Arrays.toString(closestPrimes(4, 6)));
        check("[2,3]", "[2, 3]", Arrays.toString(closestPrimes(1, 10)));
        Random r = new Random(584);
        for (int t = 0; t < 300; t++) { int l = 1 + r.nextInt(5000), rr = l + r.nextInt(400); same("random", Arrays.toString(trial(l, rr)), Arrays.toString(closestPrimes(l, rr))); }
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
