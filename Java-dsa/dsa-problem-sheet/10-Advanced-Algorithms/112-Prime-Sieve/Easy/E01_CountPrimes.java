/*
 * ============================================================================
 *  EASY 01 : COUNT PRIMES                                     LeetCode #204
 *  https://leetcode.com/problems/count-primes/
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java E01_CountPrimes.java
 * ============================================================================
 *
 *  PROBLEM
 *    Number of primes strictly less than n (n <= 5·10^6).
 *      10 -> 4 (2,3,5,7)      0 -> 0      1 -> 0
 *
 *  HOW TO THINK ABOUT IT
 *    Eratosthenes: every composite c has a prime factor p <= sqrt(c); for each prime p cross out multiples
 *    starting at p^2 (smaller multiples were crossed by smaller primes). Outer loop up to sqrt(n).
 *    Odd-only: 2 is the only even prime; sieving odd numbers halves memory and time.
 *
 *  APPROACH 1 · TRIAL DIVISION FOR EACH NUMBER           Time O(n sqrt n)
 *  APPROACH 2 · SIEVE OF ERATOSTHENES (best)             Time O(n log log n)  Space O(n)
 *  APPROACH 3 · ODD-ONLY SIEVE                           same, half the work and memory
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Mark multiples of each prime as composite. Starting at p² is enough, and I only need primes up to √n.
 *     What's left unmarked is prime."
 *
 *  EDGE CASES   n <= 2 -> 0; p·p overflow for large n (use long or compare p <= n / p).
 * ============================================================================
 */

import java.util.*;

public class E01_CountPrimes {

    static boolean isPrime(int x) { if (x < 2) return false; for (int d = 2; (long) d * d <= x; d++) if (x % d == 0) return false; return true; }
    static int trial(int n) { int c = 0; for (int x = 2; x < n; x++) if (isPrime(x)) c++; return c; }

    static int countPrimes(int n) {
        if (n < 3) return 0;
        boolean[] composite = new boolean[n];
        for (int p = 2; (long) p * p < n; p++)
            if (!composite[p]) for (int q = p * p; q < n; q += p) composite[q] = true;
        int c = 0; for (int x = 2; x < n; x++) if (!composite[x]) c++;
        return c;
    }

    static int oddSieve(int n) {
        if (n < 3) return 0;
        boolean[] comp = new boolean[n];                                  // only odd indices used
        int c = 1;                                                        // the prime 2
        for (int x = 3; x < n; x += 2) {
            if (comp[x]) continue;
            c++;
            if ((long) x * x < n) for (int q = x * x; q < n; q += 2 * x) comp[q] = true;
        }
        return c;
    }

    public static void main(String[] args) {
        check("example 1", 4, countPrimes(10));
        check("example 2", 0, countPrimes(0));
        check("example 3", 0, countPrimes(1));
        for (int n = 0; n <= 3000; n += 37) { int want = trial(n); same("sieve n=" + n, want, countPrimes(n)); same("odd n=" + n, want, oddSieve(n)); }
        check("n 5·10^6", 348513, countPrimes(5_000_000));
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
