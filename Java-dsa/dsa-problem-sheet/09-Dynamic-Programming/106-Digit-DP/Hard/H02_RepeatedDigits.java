/*
 * ============================================================================
 *  HARD 02 : NUMBERS WITH REPEATED DIGITS                     LeetCode #1012
 *  https://leetcode.com/problems/numbers-with-repeated-digits/
 *  Stage 9 · Pattern 106 · Digit DP
 *  Run:  java H02_RepeatedDigits.java
 * ============================================================================
 *
 *  PROBLEM
 *    Count integers in [1, n] (n <= 10^9) that have AT LEAST ONE repeated digit.
 *      20 -> 1 (11)      100 -> 10      1000 -> 262
 *
 *  HOW TO THINK ABOUT IT
 *    Complement: repeated = n − (numbers with all distinct digits) — and "all distinct" is LC 2376.
 *    Here the combinatorial version of that count:
 *      shorter lengths k < L: 9 · P(9, k−1)   (first digit 1–9, then falling choices)
 *      length L, walk N tightly: at position i, digits d < N[i] that are unused (and d != 0 at i = 0)
 *      each free the rest: P(10 − i − 1, L − i − 1) arrangements; stop if N[i] was already used.
 *      +1 if N itself has distinct digits.
 *
 *  APPROACH 1 · CHECK EVERY NUMBER                       Time O(n · digits)
 *  APPROACH 2 · n − DISTINCT COUNT (permutation counting) (best)   Time O(digits · 10)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Counting 'at least one repeat' directly is messy; the complement 'all digits distinct' is a clean
 *     digit count with falling factorials. Answer = n minus that."
 *
 *  EDGE CASES   n < 11 -> 0; n itself with repeated digits.
 * ============================================================================
 */

import java.util.*;

public class H02_RepeatedDigits {

    static int brute(int n) { int c = 0; for (int x = 1; x <= n; x++) { int m = 0; boolean rep = false; for (int y = x; y > 0; y /= 10) { int d = y % 10; if ((m >> d & 1) == 1) { rep = true; break; } m |= 1 << d; } if (rep) c++; } return c; }

    static int perm(int m, int k) { int r = 1; for (int i = 0; i < k; i++) r *= m - i; return r; }   // P(m, k)

    static int numDupDigitsAtMostN(int n) {
        String N = String.valueOf(n); int L = N.length(), distinct = 0;
        for (int k = 1; k < L; k++) distinct += 9 * perm(9, k - 1);
        boolean[] used = new boolean[10];
        int i;
        for (i = 0; i < L; i++) {
            int cur = N.charAt(i) - '0';
            for (int d = (i == 0 ? 1 : 0); d < cur; d++) if (!used[d]) distinct += perm(10 - i - 1, L - i - 1);
            if (used[cur]) break;
            used[cur] = true;
        }
        if (i == L) distinct++;                                         // n itself has distinct digits
        return n - distinct;
    }

    public static void main(String[] args) {
        check("example 1", 1, numDupDigitsAtMostN(20));
        check("example 2", 10, numDupDigitsAtMostN(100));
        check("example 3", 262, numDupDigitsAtMostN(1000));
        Random r = new Random(534);
        for (int t = 0; t < 300; t++) { int n = 1 + r.nextInt(30000); same("random", brute(n), numDupDigitsAtMostN(n)); }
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
