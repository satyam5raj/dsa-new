/*
 * ============================================================================
 *  MEDIUM 03 : COUNTING DIVISORS                              CSES 1713
 *  https://cses.fi/problemset/task/1713
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java M03_CountingDivisors.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n queries (<= 10^5), each x <= 10^6: report the number of divisors of x.
 *      16 -> 5      17 -> 2      18 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Per query trial division up to sqrt(x) is 10^3 · 10^5 = 10^8 — borderline. Precompute instead:
 *      Divisor sieve: for d = 1..N, for each multiple m of d: cnt[m]++   -> O(N log N), then O(1) per query.
 *      SPF sieve: factorise x = Π p^e via smallest prime factors in O(log x); divisors = Π (e + 1).
 *
 *  APPROACH 1 · TRIAL DIVISION UP TO sqrt(x)             Time O(q · sqrt N)
 *  APPROACH 2 · DIVISOR-COUNT SIEVE                      Time O(N log N) once, O(1) per query
 *  APPROACH 3 · SPF SIEVE + Π (e + 1)                    Time O(N log log N) once, O(log x) per query
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Each d is a divisor of its multiples, so walking every d's multiples counts all divisors at once — the
 *     harmonic sum makes it N log N. Or, using smallest prime factors, the count is the product of
 *     (exponent + 1) over the prime factorisation."
 *
 *  EDGE CASES   x = 1 -> 1; primes -> 2; perfect squares (odd count).
 * ============================================================================
 */

import java.util.*;

public class M03_CountingDivisors {

    static final int N = 1_000_000;
    static int[] CNT = new int[N + 1], SPF = new int[N + 1];
    static {
        for (int d = 1; d <= N; d++) for (int m = d; m <= N; m += d) CNT[m]++;
        for (int i = 2; i <= N; i++) if (SPF[i] == 0) for (int j = i; j <= N; j += i) if (SPF[j] == 0) SPF[j] = i;
    }

    static int trial(int x) { int c = 0; for (int d = 1; (long) d * d <= x; d++) if (x % d == 0) c += (d * d == x) ? 1 : 2; return c; }
    static int sieve(int x) { return CNT[x]; }
    static int viaSpf(int x) { int res = 1; while (x > 1) { int p = SPF[x], e = 0; while (x % p == 0) { x /= p; e++; } res *= e + 1; } return res; }

    public static void main(String[] args) {
        check("CSES sample 16", 5, sieve(16));
        check("CSES sample 17", 2, sieve(17));
        check("CSES sample 18", 6, sieve(18));
        Random r = new Random(586);
        for (int t = 0; t < 500; t++) { int x = 1 + r.nextInt(N); int want = trial(x); same("sieve", want, sieve(x)); same("spf", want, viaSpf(x)); }
        check("720720 has 240 divisors", 240, viaSpf(720720));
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
