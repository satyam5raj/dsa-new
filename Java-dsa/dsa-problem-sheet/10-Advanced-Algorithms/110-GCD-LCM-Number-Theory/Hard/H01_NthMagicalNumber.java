/*
 * ============================================================================
 *  HARD 01 : NTH MAGICAL NUMBER                               LeetCode #878
 *  https://leetcode.com/problems/nth-magical-number/
 *  Stage 10 · Pattern 110 · GCD, LCM and Number Theory
 *  Run:  java H01_NthMagicalNumber.java
 * ============================================================================
 *
 *  PROBLEM
 *    A positive integer is magical if divisible by a or b. Return the n-th magical number mod 1e9+7.
 *    n <= 10^9, a, b <= 4·10^4.
 *      n 1, a 2, b 3 -> 2        n 4, a 2, b 3 -> 6
 *
 *  HOW TO THINK ABOUT IT
 *    Count magical numbers <= X by inclusion–exclusion: f(X) = X/a + X/b − X/lcm(a, b). f is monotone ->
 *    binary search the smallest X with f(X) >= n. X <= n · min(a, b) (that many multiples of the smaller
 *    one already suffice).
 *
 *  APPROACH 1 · MERGE THE TWO MULTIPLE SEQUENCES n STEPS Time O(n)
 *  APPROACH 2 · BINARY SEARCH + INCLUSION–EXCLUSION (best)   Time O(log(n · min(a, b)))
 *  (Also O(1)-ish: magical numbers repeat with period lcm; but binary search is simplest to get right.)
 *
 *  HOW TO EXPLAIN EACH SOLUTION IN THE INTERVIEW
 *    "Instead of generating them, I count how many magical numbers are at most X — multiples of a plus
 *     multiples of b minus multiples of both — and binary-search the smallest X where the count reaches n."
 *
 *  EDGE CASES   a == b; a divides b; mod only at the very end (search in long).
 * ============================================================================
 */

import java.util.*;

public class H01_NthMagicalNumber {

    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    static long merge(int n, int a, int b) {
        long x = a, y = b, cur = 0;
        for (int i = 0; i < n; i++) { cur = Math.min(x, y); if (x == cur) x += a; if (y == cur) y += b; }
        return cur;
    }

    static long nth(int n, int a, int b) {
        long l = (long) a / gcd(a, b) * b, lo = 1, hi = (long) n * Math.min(a, b);
        while (lo < hi) { long mid = lo + (hi - lo) / 2; if (mid / a + mid / b - mid / l >= n) hi = mid; else lo = mid + 1; }
        return lo;
    }
    static int nthMagicalNumber(int n, int a, int b) { return (int) (nth(n, a, b) % 1_000_000_007L); }

    public static void main(String[] args) {
        check("example 1", 2, nthMagicalNumber(1, 2, 3));
        check("example 2", 6, nthMagicalNumber(4, 2, 3));
        Random r = new Random(574);
        for (int t = 0; t < 400; t++) { int n = 1 + r.nextInt(500), a = 1 + r.nextInt(30), b = 1 + r.nextInt(30); same("random", merge(n, a, b), nth(n, a, b)); }
        check("n 10^9 (fast)", true, nthMagicalNumber(1_000_000_000, 40000, 39999) >= 0);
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
