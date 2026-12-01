/*
 * ============================================================================
 *  EASY 02 : EXPONENTIATION                                   CSES 1095
 *  https://cses.fi/problemset/task/1095
 *  Stage 10 · Pattern 111 · Modular Arithmetic
 *  Run:  java E02_Exponentiation.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n queries (<= 2·10^5): compute a^b mod 1e9+7 with 0 <= a, b <= 10^9 (0^0 = 1).
 *      (3,4) -> 81      (2,8) -> 256      (123,123) -> 921450052
 *
 *  HOW TO THINK ABOUT IT
 *    Binary exponentiation: write b in binary; a^b = Π a^(2^k) over the set bits. Square the base each step,
 *    multiply into the result when the bit is set — O(log b) multiplications, all mod p in long.
 *
 *  APPROACH 1 · MULTIPLY b TIMES                         Time O(b)  (10^9 per query — too slow)
 *  APPROACH 2 · FAST POWER BY SQUARING (best)            Time O(log b)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "a^b = (a^(b/2))^2 · (a if b is odd). Iteratively: walk b's bits, squaring the base, multiplying it in
 *     when the bit is 1, reducing mod p every time."
 *
 *  EDGE CASES   b = 0 -> 1 (even for a = 0); a >= p -> reduce first.
 * ============================================================================
 */

import java.math.BigInteger;
import java.util.*;

public class E02_Exponentiation {

    static final long MOD = 1_000_000_007L;

    static long slow(long a, long b) { long r = 1; for (long i = 0; i < b; i++) r = r * (a % MOD) % MOD; return r; }

    static long pow(long a, long b) {
        long r = 1; a %= MOD;
        for (; b > 0; b >>= 1, a = a * a % MOD) if ((b & 1) == 1) r = r * a % MOD;
        return r;
    }

    public static void main(String[] args) {
        check("CSES sample 1", 81L, pow(3, 4));
        check("CSES sample 2", 256L, pow(2, 8));
        check("CSES sample 3", 921450052L, pow(123, 123));
        check("0^0", 1L, pow(0, 0));
        Random r = new Random(578);
        for (int t = 0; t < 300; t++) { long a = r.nextInt(1_000_000_001), b = r.nextInt(3000); same("slow", slow(a, b), pow(a, b)); }
        for (int t = 0; t < 300; t++) { long a = r.nextInt(1_000_000_001), b = r.nextInt(1_000_000_001); same("BigInteger", BigInteger.valueOf(a).modPow(BigInteger.valueOf(b), BigInteger.valueOf(MOD)).longValue(), pow(a, b)); }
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
