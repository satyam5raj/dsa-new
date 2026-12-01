/*
 * ============================================================================
 *  HARD 02 : COMMON DIVISORS                                  CSES 1081
 *  https://cses.fi/problemset/task/1081
 *  Stage 10 · Pattern 112 · Prime Sieve
 *  Run:  java H02_CommonDivisors.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    n numbers (2 <= n <= 2·10^5), each <= 10^6. Maximum gcd over all pairs.
 *      [3,14,15,7,9] -> 7
 *
 *  HOW TO THINK ABOUT IT
 *    gcd(a, b) >= d iff d divides both. So the answer is the LARGEST d that divides at least two of the
 *    numbers. Count occurrences of each value, then for d from max down to 1 count how many numbers are
 *    multiples of d (walk d, 2d, 3d, ...); the first d with >= 2 is the answer. Harmonic sum: O(M log M).
 *
 *  APPROACH 1 · gcd OF EVERY PAIR                        Time O(n^2 log M)
 *  APPROACH 2 · COUNT MULTIPLES OF EACH d, LARGEST FIRST (best)   Time O(M log M)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Instead of pairs, I ask for each candidate divisor how many numbers it divides. Walking multiples
 *     costs M/d per d, so all d together cost M log M. The biggest d dividing two numbers is the answer."
 *
 *  EDGE CASES   duplicates (gcd = the value itself); answer 1 when all coprime.
 * ============================================================================
 */

import java.util.*;

public class H02_CommonDivisors {

    static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }
    static int pairs(int[] a) { int best = 0; for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) best = Math.max(best, gcd(a[i], a[j])); return best; }

    static int maxPairGcd(int[] nums) {
        int M = 0; for (int x : nums) M = Math.max(M, x);
        int[] cnt = new int[M + 1]; for (int x : nums) cnt[x]++;
        for (int d = M; d >= 1; d--) {
            int c = 0;
            for (int m = d; m <= M && c < 2; m += d) c += cnt[m];
            if (c >= 2) return d;
        }
        return 1;
    }

    public static void main(String[] args) {
        check("CSES sample", 7, maxPairGcd(new int[]{3, 14, 15, 7, 9}));
        Random r = new Random(588);
        for (int t = 0; t < 400; t++) { int[] a = randArray(r, 2 + r.nextInt(12), 1, 200); same("random", pairs(a), maxPairGcd(a)); }
        int[] big = randArray(new Random(4), 200000, 1, 1_000_000);
        check("n 2·10^5, values 10^6 (fast)", true, maxPairGcd(big) >= 1);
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
