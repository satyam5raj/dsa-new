/*
 * ============================================================================
 *  MEDIUM 03 : DICE PROBABILITY                               CSES 1725
 *  https://cses.fi/problemset/task/1725
 *  Stage 9 · Pattern 107 · Probability DP
 *  Run:  java M03_DiceProbability.java
 * ============================================================================
 *
 *  PROBLEM (in my words)
 *    Throw a fair six-sided die n times (n <= 100). Probability that the sum is in [a, b] (1 <= a <= b <= 6n),
 *    printed with 6 decimals (rounded half-even).
 *      n 2, a 9, b 10 -> 0.194444   (7 of 36 outcomes)
 *
 *  HOW TO THINK ABOUT IT
 *    Forward distribution of the sum: P[t][s] = probability the first t throws sum to s.
 *        P[t+1][s + face] += P[t][s] / 6
 *    Sum P[n][a..b]. 100 · 600 · 6 operations.
 *
 *  APPROACH 1 · ENUMERATE ALL 6^n SEQUENCES              Time O(6^n)
 *  APPROACH 2 · DISTRIBUTION OF SUMS (best)              Time O(n · 6n · 6)  Space O(6n)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "I build the probability distribution of the running sum one throw at a time; each throw spreads every
 *     sum's probability evenly over the next six sums. Then I add up the range."
 *
 *  EDGE CASES   a = n (all ones) or b = 6n (all sixes); tiny probabilities (doubles are fine).
 * ============================================================================
 */

import java.util.*;

public class M03_DiceProbability {

    static double enumerate(int n, int a, int b) { long good = 0, total = (long) Math.pow(6, n); for (long code = 0; code < total; code++) { long x = code; int s = 0; for (int i = 0; i < n; i++) { s += (int) (x % 6) + 1; x /= 6; } if (s >= a && s <= b) good++; } return (double) good / total; }

    static double probability(int n, int a, int b) {
        double[] P = new double[6 * n + 1]; P[0] = 1;
        for (int t = 0; t < n; t++) {
            double[] Q = new double[6 * n + 1];
            for (int s = 0; s <= 6 * t; s++) if (P[s] > 0) for (int f = 1; f <= 6; f++) Q[s + f] += P[s] / 6;
            P = Q;
        }
        double res = 0; for (int s = a; s <= b; s++) res += P[s]; return res;
    }

    static String format(double p) { return new java.math.BigDecimal(p).setScale(6, java.math.RoundingMode.HALF_EVEN).toPlainString(); }

    public static void main(String[] args) {
        check("CSES sample", "0.194444", format(probability(2, 9, 10)));
        Random r = new Random(539);
        for (int t = 0; t < 200; t++) { int n = 1 + r.nextInt(6), a = n + r.nextInt(5 * n + 1), b = a + r.nextInt(6 * n - a + 1); same("random", true, Math.abs(enumerate(n, a, b) - probability(n, a, b)) < 1e-12); }
        check("n = 100 sums to 1", true, Math.abs(probability(100, 100, 600) - 1) < 1e-9);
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
