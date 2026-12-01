/*
 * ============================================================================
 *  HARD 01 : EXPONENTIATION II                                CSES 1712
 *  https://cses.fi/problemset/task/1712
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java H01_ExponentiationII.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n queries: compute a^(b^c) mod p, p = 1e9+7 (prime), 0 <= a, b, c <= 10^9.
 *      (3,7,1) -> 2187      (15,2,2) -> 50625      (3,4,5) -> 763327764
 *
 *  HOW TO THINK ABOUT IT
 *    b^c is astronomically large. Fermat's little theorem: for a not divisible by p, a^(p−1) ≡ 1 (mod p),
 *    so the exponent can be reduced mod (p − 1):
 *        e = b^c mod (p − 1);   answer = a^e mod p
 *    Careful corner: if a ≡ 0 (mod p) the answer is 0 whenever the true exponent b^c > 0, even if e = 0;
 *    and 0^0 = 1 (b^c = 0 only when b = 0 and c > 0).
 *
 *  APPROACH 1 · BigInteger EXPONENT, modPow              Time huge (b^c has ~10^10 digits) — only tiny inputs
 *  APPROACH 2 · FERMAT: EXPONENT MOD (p − 1) (best)      Time O(log c + log p)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Powers of a repeat with period dividing p − 1 when p is prime, so I only need b^c mod (p − 1) — a
 *     normal fast power — and then one more fast power mod p."
 *
 *  EDGE CASES   a = 0; b = 0 (exponent 0 if c > 0, 1 if c = 0); a a multiple of p.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class H01_ExponentiationII {

    static final long P = 1_000_000_007L;

    static long pow(long a, long e, long m) { long r = 1 % m; a %= m; for (; e > 0; e >>= 1, a = a * a % m) if ((e & 1) == 1) r = r * a % m; return r; }

    static long big(long a, long b, long c) { BigInteger e = BigInteger.valueOf(b).pow((int) c); return BigInteger.valueOf(a).modPow(e, BigInteger.valueOf(P)).longValue(); }

    static long tower(long a, long b, long c) {
        if (a % P == 0) {                                                     // a ≡ 0: answer 0 unless exponent is 0
            boolean expZero = b == 0 && c > 0;
            return expZero ? 1 : 0;
        }
        long e = pow(b, c, P - 1);
        return pow(a, e, P);
    }

    public static void main(String[] args) {
        check("CSES sample 1", 2187L, tower(3, 7, 1));
        check("CSES sample 2", 50625L, tower(15, 2, 2));
        check("CSES sample 3", 763327764L, tower(3, 4, 5));
        Random r = new Random(581);
        for (int t = 0; t < 300; t++) { long a = r.nextInt(1_000_000_001), b = r.nextInt(1000), c = r.nextInt(4); same("random", big(a, b, c), tower(a, b, c)); }
        check("0^(0^0) = 0^1 = 0", 0L, tower(0, 0, 0));
        check("0^(0^1) = 0^0 = 1", 1L, tower(0, 0, 1));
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
